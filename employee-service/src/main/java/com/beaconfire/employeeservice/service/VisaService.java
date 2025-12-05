package com.beaconfire.employeeservice.service;

import com.beaconfire.employeeservice.dto.message.SimpleEmailMessage;
import com.beaconfire.employeeservice.dto.visa.*;
import com.beaconfire.employeeservice.entity.Employee;
import com.beaconfire.employeeservice.entity.PersonalDocument;
import com.beaconfire.employeeservice.entity.VisaStatus;
import com.beaconfire.employeeservice.exception.TooManyVisaApplicationApproved;
import com.beaconfire.employeeservice.exception.VisaApplicationStatusNotMatchActionStatus;
import com.beaconfire.employeeservice.exception.MongodbEntityNotFoundException;
import com.beaconfire.employeeservice.exception.TooManyVisaApplicationUnderReview;
import com.beaconfire.employeeservice.service.remote.RemoteEmailService;
import com.beaconfire.employeeservice.util.VisaApplicationStatusTransition;
import com.beaconfire.employeeservice.util.VisaApplicationStatusTransition.Action;
import com.beaconfire.employeeservice.util.VisaApplicationStatusTransition.TransitionResult;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class VisaService {

    private final RemoteEmailService remoteEmailService;
    private final RabbitTemplate rabbitTemplate;
    private final MongoTemplate mongoTemplate;

    private final DocService docService;
    private final EmployeeService employeeService;

    public VisaStatus findVisaStatusByUserIdAndVisaStatusId(Integer userId, String visaStatusId) {
        Employee employee = employeeService.getEmployeeByUserId(userId);
        return employee.getVisaStatus().stream()
                .filter(vs -> visaStatusId.equals(vs.getId()))
                .findFirst()
                .orElseThrow(() ->
                        new MongodbEntityNotFoundException(
                                "visaStatus",
                                visaStatusId
                        )
                );
    }

    public List<VisaStatusDetailDto> getAllVisaStatusDetailByUserId(Integer userId) {
        Employee employee = employeeService.getEmployeeByUserId(userId);
        return employee.getVisaStatus().stream()
                .sorted(Comparator.comparing(VisaStatus::getStartDate))
                .map(vs -> {
                    List<String> applicationDocIds = vs.getApplicationDocIds();
                    List<PersonalDocument> applicationDocs = new ArrayList<>();
                    if (applicationDocIds != null && employee.getPersonalDocuments() != null) {
                        employee.getPersonalDocuments().stream()
                                .filter(doc -> applicationDocIds.contains(doc.getId()))
                                .forEach(applicationDocs::add);
                    }
                    return VisaStatusDetailDto.builder()
                            .id(vs.getId())
                            .activeFlag(vs.getActiveFlag())
                            .visaType(vs.getVisaType())
                            .startDate(vs.getStartDate())
                            .endDate(vs.getEndDate())
                            .lastModificationDate(vs.getLastModificationDate())
                            .status(vs.getStatus())
                            .applicationDocs(applicationDocs)
                            .build();
                })
                .collect(Collectors.toList());
    }

    public void updateVisaStatusBasicInfoByUserId(
            VisaStatusPatchBasicDto visaStatusPatchBasicDto,
            Integer userId,
            String visaStatusId) {
        Employee employee = employeeService.getEmployeeByUserId(userId);

        // Check if visa status exists
        boolean visaStatusExists = employee.getVisaStatus().stream()
                .anyMatch(vs -> vs.getId().equals(visaStatusId));
        if (!visaStatusExists) {
            throw new MongodbEntityNotFoundException(
                    "visaStatus",
                    visaStatusId
            );
        }

        Query query = new Query(Criteria.where("userId").is(userId)
                .and("visaStatus.id").is(visaStatusId));

        Update update = new Update().set("visaStatus.$.lastModificationDate", LocalDate.now());
        if (visaStatusPatchBasicDto.getVisaType() != null) {
            update.set("visaStatus.$.visaType", visaStatusPatchBasicDto.getVisaType());
        }
        if (visaStatusPatchBasicDto.getStartDate() != null) {
            update.set("visaStatus.$.startDate", visaStatusPatchBasicDto.getStartDate());
        }
        if (visaStatusPatchBasicDto.getEndDate() != null) {
            update.set("visaStatus.$.endDate", visaStatusPatchBasicDto.getEndDate());
        }

        mongoTemplate.updateFirst(query, update, Employee.class);
    }

    public List<VisaProfileDto> getAllVisaProfiles() {
        List<Employee> employees = employeeService.getAllEmployees();
        List<VisaProfileDto> visaProfileDtos = employees.stream()
                .map(e -> {
                    String fullName = e.getFirstName() + " " + e.getLastName();
                    Integer userId = e.getUserId();
                    return VisaProfileDto.builder()
                            .fullName(fullName)
                            .validWorkAuthDto(getValidWorkAuthByUserId(userId))
                            .applyingWorkAuthDto(getApplyingWorkAuthByUserId(userId))
                            .invalidWorkAuthDtos(getInvalidWorkAuthDtos(userId))
                            .build();
                })
                .collect(Collectors.toList());
        return visaProfileDtos;
    }

    public VisaProfileDto getVisaProfileByUserId(Integer userId) {
        Employee employee = employeeService.getEmployeeByUserId(userId);
        String fullName = employee.getFirstName() + " " + employee.getLastName();
        return VisaProfileDto.builder()
                .fullName(fullName)
                .validWorkAuthDto(getValidWorkAuthByUserId(userId))
                .applyingWorkAuthDto(getApplyingWorkAuthByUserId(userId))
                .invalidWorkAuthDtos(getInvalidWorkAuthDtos(userId))
                .build();
    }

    public boolean checkValidWorkAuth(VisaStatus visaStatus) {
        return visaStatus.getStatus() == VisaStatus.Status.APPROVED;
    }

    public boolean hasValidWorkAuth(Employee employee) {
        return employee.getVisaStatus() != null && employee.getVisaStatus().stream()
                .anyMatch(this::checkValidWorkAuth);
    }

    public boolean checkApplyingWorkAuth(VisaStatus visaStatus) {
        return visaStatus.getStatus() != VisaStatus.Status.APPROVED
                && visaStatus.getStatus() != VisaStatus.Status.REJECTED
                && visaStatus.getStatus() != VisaStatus.Status.EXPIRED;
    }

    public boolean checkInvalidWorkAuthStatus(VisaStatus visaStatus) {
        return !checkValidWorkAuth(visaStatus) && !checkApplyingWorkAuth(visaStatus);
    }

    /**
     * Gets a current valid visa (work auth).
     * A valid work authorization is defined as the approved visa
     *
     * @param userId, user ID
     * @return ValidWorkAuthDto
     */
    public ValidWorkAuthDto getValidWorkAuthByUserId(Integer userId) {
        Employee employee = employeeService.getEmployeeByUserId(userId);
        if (employee.getVisaStatus() == null || employee.getVisaStatus().isEmpty()) {
            return null; // a user can have no valid work authorization
        }

        return employee.getVisaStatus().stream()
                .filter(this::checkValidWorkAuth)
                .max(Comparator.comparing(VisaStatus::getLastModificationDate))
                .map(vs -> ValidWorkAuthDto.builder()
                        .visaType(vs.getVisaType())
                        .expirationDate(vs.getEndDate())
                        .daysLeft((int) ChronoUnit.DAYS.between(LocalDate.now(), vs.getEndDate()))
                        .visaId(vs.getId())
                        .userId(userId)
                        .build())
                .orElse(null);
    }

    /**
     * Gets a list of visa (work auth) the user applying for.
     * A applying work auth is defined as a visa under review.
     *
     * @param userId
     * @return
     */
    public WorkAuthDetailDto getApplyingWorkAuthByUserId(Integer userId) {
        Employee employee = employeeService.getEmployeeByUserId(userId);
        if (employee.getVisaStatus() == null || employee.getVisaStatus().isEmpty()) {
            return null; // a user can have no applying work authorization
        }
        return employee.getVisaStatus().stream()
                .filter(this::checkApplyingWorkAuth)
                .max(Comparator.comparing(VisaStatus::getLastModificationDate))
                .map(vs -> {
                    List<String> applicationDocIds = vs.getApplicationDocIds();
                    List<PersonalDocument> applicationDocs = new ArrayList<>();
                    if (applicationDocIds != null && employee.getPersonalDocuments() != null) {
                        employee.getPersonalDocuments().stream()
                                .filter(doc -> applicationDocIds.contains(doc.getId()))
                                .forEach(applicationDocs::add);
                    }

                    return WorkAuthDetailDto.builder()
                            .visaId(vs.getId())
                            .userId(userId)
                            .visaType(vs.getVisaType())
                            .status(vs.getStatus())
                            .startDate(vs.getStartDate())
                            .endDate(vs.getEndDate())
                            .lastModificationDate(vs.getLastModificationDate())
                            .applicationDocuments(applicationDocs)
                            .build();
                })
                .orElse(null);
    }

    public List<WorkAuthDetailDto> getInvalidWorkAuthDtos(Integer userId) {
        Employee employee = employeeService.getEmployeeByUserId(userId);
        if (employee.getVisaStatus() == null || employee.getVisaStatus().isEmpty()) {
            return new ArrayList<>();
        }
        return employee.getVisaStatus().stream()
                .filter(this::checkInvalidWorkAuthStatus)
                .sorted(Comparator.comparing(VisaStatus::getStartDate))
                .map(vs -> {
                    List<String> applicationDocIds = vs.getApplicationDocIds();
                    List<PersonalDocument> applicationDocs = new ArrayList<>();
                    if (applicationDocIds != null && employee.getPersonalDocuments() != null) {
                        employee.getPersonalDocuments().stream()
                                .filter(doc -> applicationDocIds.contains(doc.getId()))
                                .forEach(applicationDocs::add);
                    }

                    return WorkAuthDetailDto.builder()
                            .visaId(vs.getId())
                            .userId(userId)
                            .visaType(vs.getVisaType())
                            .status(vs.getStatus())
                            .startDate(vs.getStartDate())
                            .endDate(vs.getEndDate())
                            .lastModificationDate(vs.getLastModificationDate())
                            .applicationDocuments(applicationDocs)
                            .build();
                })
                .collect(Collectors.toList());
    }

    public void initVisaApplication(VisaStatusInitDto visaStatusInitDto) {
        if (getApplyingWorkAuthByUserId(visaStatusInitDto.getUserId()) != null) {
            throw new TooManyVisaApplicationUnderReview();
        }

        VisaStatus visaStatus = VisaStatus.builder()
                .id(ObjectId.get().toHexString())
                .visaType(visaStatusInitDto.getVisaType())
                .startDate(visaStatusInitDto.getStartDate())
                .endDate(visaStatusInitDto.getEndDate())
                .activeFlag(false)
                .status(VisaStatus.Status.I20_NEEDED)
                .applicationDocIds(new ArrayList<>())
                .lastModificationDate(LocalDate.from(LocalDateTime.now()))
                .build();

        Query query = new Query(Criteria.where("userId").is(visaStatusInitDto.getUserId()));
        Update update = new Update().push("visaStatus", visaStatus);
        mongoTemplate.updateFirst(query, update, Employee.class);
    }

    public void submitVisaDocument(
            MultipartFile file,
            String visaStatusId,
            Integer userId,
            String docTitle) throws UnsupportedEncodingException {

        VisaStatus.Status currentStatus = getVisaStatusStatusByUserIdVisaStatusId(userId, visaStatusId);
        if (!currentStatus.toString().endsWith("_NEEDED")) {
            throw new VisaApplicationStatusNotMatchActionStatus(
                    currentStatus.toString(),
                    Action.UPLOAD_DOC.toString(),
                    "Cannot submit document for this visa application. Current application progress is not for document submission."
            );
        }

        // upload to S3
        String fileKey;
        String docId = UUID.randomUUID().toString();
        try {
            String filePath = "personalDocuments/" + userId + "/" + docId + "-" + file.getOriginalFilename();
            fileKey = docService.uploadFile(file, filePath);
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload file: " + e.getMessage());
        }

        try {
            // update mongodb data: personalDocument, visaStatus
            PersonalDocument newdoc = PersonalDocument
                    .builder()
                    .title(docTitle)
                    .createDate(LocalDate.now())
                    .path(fileKey)
                    .id(docId)
                    .build();
            addVisaStatusDocumentByUserIdAndVisaStatusId(userId, visaStatusId, newdoc);

            // send email
            sendEmailForVisaStatusStatus(userId, currentStatus, Action.UPLOAD_DOC);

        } catch (Exception e) {
            docService.deleteFile(fileKey);
            throw new RuntimeException("Failed to update personal document: " + e.getMessage());
        }


    }

    public void addVisaStatusDocumentByUserIdAndVisaStatusId(Integer userId, String visaStatusId, PersonalDocument personalDocument) {
        // update visaStatus fields
        // get current and next visa application status
        VisaStatus.Status current = getVisaStatusStatusByUserIdVisaStatusId(userId, visaStatusId);
        TransitionResult transitionResult = VisaApplicationStatusTransition.getTransitionResult(
                current, Action.UPLOAD_DOC
        );
        VisaStatus.Status next = transitionResult.getNextStatus();

        if (next == null) {
            throw new RuntimeException("Invalid transition from " + current);
        }

        Query query = new Query(Criteria.where("userId").is(userId)
                .and("visaStatus.id").is(visaStatusId));
        Update update = new Update()
                .set("visaStatus.$.status", next)
                .set("visaStatus.$.lastModificationDate", LocalDate.now())
                .addToSet("visaStatus.$.applicationDocIds", personalDocument.getId());
        mongoTemplate.updateFirst(query, update, Employee.class);

        // update personalDocument fields
        docService.addPersonalDocumentByUserId(userId, personalDocument);
    }

    public void sendEmailForVisaStatusStatus(Integer userId, VisaStatus.Status notifyStatus, Action action) {
        Employee employee = employeeService.getEmployeeByUserId(userId);

        TransitionResult transitionResult = VisaApplicationStatusTransition.getTransitionResult(
                notifyStatus, action
        );

        String emailSubject = "Next Step for Visa Application";
        String toEmail = employee.getEmail();

        SimpleEmailMessage mailMessage = SimpleEmailMessage
                .builder()
                .to(new String[]{toEmail})
                .body(transitionResult.getEmailMessage())
                .subject(emailSubject)
                .build();

        String jsonMessage = remoteEmailService.getSerializedMessage(mailMessage).getBody();
        if (jsonMessage == null) {
            throw new RuntimeException("Failed to serialize message: " + mailMessage);
        }

        rabbitTemplate.convertAndSend("emailExchange", "email", jsonMessage);
    }

    public VisaStatus.Status getVisaStatusStatusByUserIdVisaStatusId(Integer userId, String visaStatusId) {
        Employee employee = employeeService.getEmployeeByUserId(userId);

        if (employee.getVisaStatus() == null) {
            throw new MongodbEntityNotFoundException(
                    "The employee doesn't have visaStatus",
                    null
            );
        }
        ;

        VisaStatus visaStatus = employee.getVisaStatus().stream()
                .filter(v -> visaStatusId.equals(v.getId()))
                .findFirst()
                .orElseThrow(() -> new MongodbEntityNotFoundException(
                        "visaStatus not found",
                        visaStatusId
                ));
        return visaStatus.getStatus();
    }


    // HR review

    /**
     * rejects a visa application a user is applying for
     *
     * @param reviewVisaStatusRequestDto
     */
    public void rejectVisaApplication(ReviewVisaStatusRequestDto reviewVisaStatusRequestDto) {
        Integer userId = reviewVisaStatusRequestDto.getUserId();
        String visaStatusId = reviewVisaStatusRequestDto.getVisaStatusId();
        String docId = reviewVisaStatusRequestDto.getDocId();
        String comment = reviewVisaStatusRequestDto.getComment();

        VisaStatus visaStatus = findVisaStatusByUserIdAndVisaStatusId(userId, visaStatusId);
        if (!checkApplyingWorkAuth(visaStatus)) {
            throw new VisaApplicationStatusNotMatchActionStatus(
                    visaStatus.getStatus().toString(),
                    Action.REJECT_VISA.toString(),
                    "The Visa application is not under review."
            );
        }

        // update visaStatus status
        Query query = new Query(Criteria.where("userId").is(userId)
                .and("visaStatus.id").is(visaStatusId));
        Update update = new Update()
                .set("visaStatus.$.status", VisaStatus.Status.REJECTED)
                .set("visaStatus.$.lastModificationDate", LocalDate.now());
        mongoTemplate.updateFirst(query, update, Employee.class);

        // update document comment
        if (comment != null && !comment.isEmpty()) {
            Query docQuery = new Query(Criteria.where("userId").is(userId)
                    .and("personalDocuments.id").is(docId));
            Update docUpdate = new Update().set("personalDocuments.$.comment", comment);
            mongoTemplate.updateFirst(docQuery, docUpdate, Employee.class);
        }

        // send notification email
        sendEmailForVisaStatusStatus(userId, null, Action.REJECT_VISA);
    }

    public void rejectVisaDocument(ReviewVisaStatusRequestDto reviewVisaStatusRequestDto) {
        Integer userId = reviewVisaStatusRequestDto.getUserId();
        String visaStatusId = reviewVisaStatusRequestDto.getVisaStatusId();
        String docId = reviewVisaStatusRequestDto.getDocId();
        String comment = reviewVisaStatusRequestDto.getComment();

        VisaStatus.Status currentStatus = getVisaStatusStatusByUserIdVisaStatusId(userId, visaStatusId);
        if (!currentStatus.toString().endsWith("_UNDER_REVIEW")) {
            throw new VisaApplicationStatusNotMatchActionStatus(
                    currentStatus.toString(),
                    Action.REJECT_DOC.toString(),
                    "Cannot reject document for this visa application. Current application progress is not under review.");
        }

        TransitionResult transitionResult = VisaApplicationStatusTransition
                .getTransitionResult(currentStatus, Action.REJECT_DOC);

        Query query = new Query(Criteria.where("userId").is(userId)
                .and("visaStatus.id").is(visaStatusId));
        Update update = new Update()
                .set("visaStatus.$.status", transitionResult.getNextStatus())
                .set("visaStatus.$.lastModificationDate", LocalDate.now());
        mongoTemplate.updateFirst(query, update, Employee.class);

        // update document comment
        if (comment != null && !comment.isEmpty()) {
            Query docQuery = new Query(Criteria.where("userId").is(userId)
                    .and("personalDocuments.id").is(docId));
            Update docUpdate = new Update().set("personalDocuments.$.comment", comment);
            mongoTemplate.updateFirst(docQuery, docUpdate, Employee.class);
        }

        // send notification email
        sendEmailForVisaStatusStatus(userId, currentStatus, Action.REJECT_DOC);

    }

    /**
     * revokes any visa applications in any status including APPROVED
     *
     * @param reviewVisaStatusRequestDto
     */
    public void revokeVisaApplication(ReviewVisaStatusRequestDto reviewVisaStatusRequestDto) {
        Integer userId = reviewVisaStatusRequestDto.getUserId();
        String visaStatusId = reviewVisaStatusRequestDto.getVisaStatusId();

        Query query = new Query(Criteria.where("userId").is(userId)
                .and("visaStatus.id").is(visaStatusId));
        Update update = new Update()
                .set("visaStatus.$.status", VisaStatus.Status.EXPIRED)
                .set("visaStatus.$.activeFlag", false)
                .set("visaStatus.$.lastModificationDate", LocalDate.now());
        mongoTemplate.updateFirst(query, update, Employee.class);

        sendEmailForVisaStatusStatus(userId, null, Action.REVOKE);
    }


    public void approveVisaApplication(ReviewVisaStatusRequestDto reviewVisaStatusRequestDto) {
        Integer userId = reviewVisaStatusRequestDto.getUserId();
        String visaStatusId = reviewVisaStatusRequestDto.getVisaStatusId();

        VisaStatus visaStatus = findVisaStatusByUserIdAndVisaStatusId(userId, visaStatusId);
        if (!checkApplyingWorkAuth(visaStatus)) {
            throw new VisaApplicationStatusNotMatchActionStatus(
                    visaStatus.getStatus().toString(),
                    Action.APPROVE_VISA.toString(),
                    "The Visa application is not under review.");
        }

        Employee employee = employeeService.getEmployeeByUserId(userId);
        if (hasValidWorkAuth(employee)) {
            throw new TooManyVisaApplicationApproved();
        }

        Query query = new Query(Criteria.where("userId").is(userId)
                .and("visaStatus.id").is(visaStatusId));
        Update update = new Update()
                .set("visaStatus.$.status", VisaStatus.Status.APPROVED)
                .set("visaStatus.$.activeFlag", true)
                .set("visaStatus.$.lastModificationDate", LocalDate.now());
        mongoTemplate.updateFirst(query, update, Employee.class);

        sendEmailForVisaStatusStatus(userId, null, Action.APPROVE_VISA);
    }

    public void approveVisaDocument(ReviewVisaStatusRequestDto reviewVisaStatusRequestDto) {
        Integer userId = reviewVisaStatusRequestDto.getUserId();
        String visaStatusId = reviewVisaStatusRequestDto.getVisaStatusId();

        VisaStatus.Status currentStatus = getVisaStatusStatusByUserIdVisaStatusId(userId, visaStatusId);
        if (!currentStatus.toString().endsWith("_UNDER_REVIEW")) {
            throw new VisaApplicationStatusNotMatchActionStatus(
                    currentStatus.toString(),
                    Action.APPROVE_DOC.toString(),
                    "Cannot approve document for this visa application. Current application progress is not under review.");
        }

        if (currentStatus == VisaStatus.Status.EAD_UNDER_REVIEW) {
            approveVisaApplication(reviewVisaStatusRequestDto);
        } else {
            TransitionResult transitionResult = VisaApplicationStatusTransition
                    .getTransitionResult(currentStatus, Action.APPROVE_DOC);

            Query query = new Query(Criteria.where("userId").is(userId)
                    .and("visaStatus.id").is(visaStatusId));
            Update update = new Update()
                    .set("visaStatus.$.status", transitionResult.getNextStatus())
                    .set("visaStatus.$.lastModificationDate", LocalDate.now());
            mongoTemplate.updateFirst(query, update, Employee.class);

            sendEmailForVisaStatusStatus(userId, currentStatus, Action.APPROVE_DOC);
        }
    }

    public String findActiveVisa(List<VisaStatus> visaStatuses) {
        if (visaStatuses == null || visaStatuses.isEmpty()) return "N/A";
        return visaStatuses.stream()
                .filter(VisaStatus::getActiveFlag)
                .map(VisaStatus::getVisaType)
                .findFirst()
                .orElse("N/A");
    }

}