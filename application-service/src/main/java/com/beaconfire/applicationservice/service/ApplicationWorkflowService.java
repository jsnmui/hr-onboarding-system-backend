package com.beaconfire.applicationservice.service;

import com.beaconfire.applicationservice.dto.*;
import com.beaconfire.applicationservice.entity.ApplicationWorkflow;
import com.beaconfire.applicationservice.entity.DigitalDocument;
import com.beaconfire.applicationservice.entity.User;
import com.beaconfire.applicationservice.entity.mongo.Employee;
import com.beaconfire.applicationservice.entity.mongo.VisaStatus;
import com.beaconfire.applicationservice.exception.EmployeeNotFoundException;
import com.beaconfire.applicationservice.exception.ResourceNotFoundException;
import com.beaconfire.applicationservice.exception.WorkflowAlreadySubmittedException;
import com.beaconfire.applicationservice.exception.WorkflowNotFoundException;
import com.beaconfire.applicationservice.repository.ApplicationWorkflowRepository;
import com.beaconfire.applicationservice.repository.DigitalDocumentRepository;
import com.beaconfire.applicationservice.repository.UserRepository;
import com.beaconfire.applicationservice.repository.mongo.EmployeeRepository;
import com.beaconfire.applicationservice.security.AuthUtil;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;
import org.springframework.security.core.Authentication;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApplicationWorkflowService {

    private final ApplicationWorkflowRepository workflowRepository;
    private final EmployeeRepository employeeRepository;
    private final DigitalDocumentRepository digitalDocumentRepository;
    private final UserRepository userRepository;

    public ApplicationStatusResponse getApplicationStatusForUser(Integer userId, Authentication auth) {
        // Step 1: If user is HR, do not initialize onboarding. Redirect to HR dashboard.
        if (AuthUtil.isHR(auth)) {
            return ApplicationStatusResponse.builder()
                    .redirect("HR_HOME")
                    .build();
        }

        // Step 2: Validate user is accessing their own record (EMPLOYEE / USER)
        AuthUtil.assertEmployeeSelfAccess(userId.toString(), auth);

        // Step 3: Try to get Employee from MongoDB using userId
        Optional<Employee> optionalEmployee = employeeRepository.findByUserId(userId);
        Employee employee;

        if (optionalEmployee.isPresent()) {
            employee = optionalEmployee.get();
        } else {
            // Step 4: If not exists, create new Employee in MongoDB
            employee = new Employee();
            employee.setUserId(userId);
      // save the email from user table
      Optional<User> userOptional =
          userRepository.findById(userId.longValue());
            if (userOptional.isPresent()) {
                employee.setEmail(userOptional.get().getEmail());
            }
            employee = employeeRepository.save(employee);

            // TODO: Replace this with FeignClient call to employee-service in future
        }

        String employeeId = employee.getId();

        // Step 5: Try to find existing application workflow
        ApplicationWorkflow existingWorkflow = workflowRepository.findByEmployeeId(employeeId);
        if (existingWorkflow != null) {
            String status = existingWorkflow.getStatus();

            return ApplicationStatusResponse.builder()
                    .employeeId(employeeId)
                    .status(status)
                    .redirect("COMPLETED".equalsIgnoreCase(status) ? "EMPLOYEE_HOME" : null)
                    .build();
        }

        // Step 6: If not found, create new application workflow
        Date now = Date.from(LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant());

        ApplicationWorkflow newWorkflow = new ApplicationWorkflow();
        newWorkflow.setEmployeeId(employeeId);
        newWorkflow.setStatus("OPEN");
        newWorkflow.setCreateDate(now);
        newWorkflow.setLastModificationDate(now);
        workflowRepository.save(newWorkflow);

        return ApplicationStatusResponse.builder()
                .employeeId(employeeId)
                .status("OPEN")
                .build();
    }

    public OnboardingFormResponse getOnboardingFormWithStatus(String employeeId) {
        // Step 1: Get Employee from MongoDB
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId));

        // Step 2: Get status from workflow table
        ApplicationWorkflow workflow = workflowRepository.findByEmployeeId(employeeId);
        String status = (workflow != null) ? workflow.getStatus() : "UNKNOWN";

        // Step 3: Wrap everything in a DTO
        return new OnboardingFormResponse(employeeId, status, employee);
    }

    public FormUpdateResponse updateOnboardingForm(String employeeId, Employee updatedEmployee) {
        // Step 1: Load workflow by employeeId
        ApplicationWorkflow workflow = workflowRepository.findByEmployeeId(employeeId);
        if (workflow == null) {
            throw new WorkflowNotFoundException("No workflow found for employeeId: " + employeeId);
        }

        // Step 2: Prevent update if status is PENDING or COMPLETED
        String status = workflow.getStatus();
        if ("PENDING".equalsIgnoreCase(status) || "COMPLETED".equalsIgnoreCase(status)) {
            throw new WorkflowAlreadySubmittedException(workflow.getId(), status);
        }

        // Step 3: Load the original employee from MongoDB
        Employee existing = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found: " + employeeId));

        // Step 4: Copy all fields from updatedEmployee to existing (including list fields)
        existing.setFirstName(updatedEmployee.getFirstName());
        existing.setLastName(updatedEmployee.getLastName());
        existing.setMiddleName(updatedEmployee.getMiddleName());
        existing.setPreferredName(updatedEmployee.getPreferredName());
        existing.setEmail(updatedEmployee.getEmail());
        existing.setCellPhone(updatedEmployee.getCellPhone());
        existing.setAlternatePhone(updatedEmployee.getAlternatePhone());
        existing.setGender(updatedEmployee.getGender());
        existing.setSsn(updatedEmployee.getSsn());
        existing.setDob(updatedEmployee.getDob());
        existing.setStartDate(updatedEmployee.getStartDate());
        existing.setEndDate(updatedEmployee.getEndDate());
        existing.setDriverLicense(updatedEmployee.getDriverLicense());
        existing.setDriverLicenseExpiration(updatedEmployee.getDriverLicenseExpiration());
        existing.setHouseId(updatedEmployee.getHouseId());

        existing.setWorkAuth(updatedEmployee.getWorkAuth());
        existing.setWorkAuthStartDate(updatedEmployee.getWorkAuthStartDate());
        existing.setWorkAuthEndDate(updatedEmployee.getWorkAuthEndDate());

        // Step 5: Copy nested list fields explicitly
        existing.setContacts(updatedEmployee.getContacts());
        existing.setAddresses(updatedEmployee.getAddresses());
        existing.setVisaStatus(updatedEmployee.getVisaStatus());
        existing.setPersonalDocuments(updatedEmployee.getPersonalDocuments());

        // Step 6: Save the updated employee to MongoDB
        employeeRepository.save(existing);

        // Step 7: Update the last modification date of the workflow
        Date now = new Date();
        workflow.setLastModificationDate(now);
        workflowRepository.save(workflow);

        String formatted = LocalDateTime.ofInstant(now.toInstant(), ZoneId.systemDefault())
                .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        return new FormUpdateResponse(
                true,
                "Application form updated successfully.",
                status,
                formatted
        );
    }

    public FormUpdateResponse submitOnboardingApplication(String employeeId, Employee newData) {
        // Step 1: Load workflow for this employee
        ApplicationWorkflow workflow = workflowRepository.findByEmployeeId(employeeId);
        if (workflow == null) {
            throw new WorkflowNotFoundException("No workflow found for employeeId: " + employeeId);
        }

        String status = workflow.getStatus();

        // Step 2: Prevent re-submission
        if ("PENDING".equalsIgnoreCase(status) || "COMPLETED".equalsIgnoreCase(status)) {
            throw new WorkflowAlreadySubmittedException(workflow.getId(), status);
        }

        // Step 3: Load the original employee
        Employee existing = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found: " + employeeId));

        // Step 4: Update all fields manually
        existing.setFirstName(newData.getFirstName());
        existing.setLastName(newData.getLastName());
        existing.setMiddleName(newData.getMiddleName());
        existing.setPreferredName(newData.getPreferredName());
        existing.setEmail(newData.getEmail());
        existing.setCellPhone(newData.getCellPhone());
        existing.setAlternatePhone(newData.getAlternatePhone());
        existing.setGender(newData.getGender());
        existing.setSsn(newData.getSsn());
        existing.setDob(newData.getDob());
        existing.setStartDate(newData.getStartDate());
        existing.setEndDate(newData.getEndDate());
        existing.setDriverLicense(newData.getDriverLicense());
        existing.setDriverLicenseExpiration(newData.getDriverLicenseExpiration());
        existing.setHouseId(newData.getHouseId());

        existing.setWorkAuth(newData.getWorkAuth());
        existing.setWorkAuthStartDate(newData.getWorkAuthStartDate());
        existing.setWorkAuthEndDate(newData.getWorkAuthEndDate());

        // Step 5: Update nested list fields
        existing.setContacts(newData.getContacts());
        existing.setAddresses(newData.getAddresses());
        existing.setVisaStatus(newData.getVisaStatus());
        existing.setPersonalDocuments(newData.getPersonalDocuments());

        // Step 6: Save updated employee
        employeeRepository.save(existing);

        // Step 7: Update workflow status and timestamp
        Date now = new Date();
        workflow.setStatus("PENDING");
        workflow.setLastModificationDate(now);
        workflowRepository.save(workflow);

        String formatted = LocalDateTime.ofInstant(now.toInstant(), ZoneId.systemDefault())
                .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        return new FormUpdateResponse(true,
                "Application submitted successfully.",
                "PENDING",
                formatted);
    }


    public List<ApplicationSummaryResponse> getApplicationsByStatus(String status) {
        List<ApplicationWorkflow> workflows = workflowRepository.findByStatus(status);
        List<ApplicationSummaryResponse> result = new ArrayList<>();

        for (ApplicationWorkflow wf : workflows) {
            result.add(new ApplicationSummaryResponse(
                    wf.getId(),
                    wf.getEmployeeId(),
                    wf.getApplicationType(),  // make sure it's not null
                    wf.getStatus(),
                    toDateString(wf.getCreateDate()),
                    toDateString(wf.getLastModificationDate())
            ));
        }

        return result;
    }

    private String toDateString(Date date) {
        return date.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime()
                .toString();
    }

    public ReviewDecisionResponse reviewApplication(String employeeId, ReviewDecisionRequest request) {
        // Step 1: Get the workflow using employeeId
        ApplicationWorkflow workflow = workflowRepository.findByEmployeeId(employeeId);
        if (workflow == null) {
            throw new WorkflowNotFoundException(employeeId);
        }

        // Step 2: Only allow status update if current status is SUBMITTED
        if (!"PENDING".equalsIgnoreCase(workflow.getStatus())) {
            throw new WorkflowAlreadySubmittedException(workflow.getId(), workflow.getStatus());
        }

        // Step 3: Update status and comment
        workflow.setStatus(request.getStatus());
        workflow.setComment(request.getComment());
        workflow.setLastModificationDate(new Date());
        workflowRepository.save(workflow);

        Employee employee = employeeRepository.findById(employeeId).orElseThrow(() -> new RuntimeException("Employee not found: " + employeeId));
        if (employee.getVisaStatus() != null) {
            employee.getVisaStatus().get(0).setStatus(request.getStatus().equals("COMPLETED") ? VisaStatus.Status.APPROVED : VisaStatus.Status.REJECTED);
            employee.getVisaStatus().get(0).setId(ObjectId.get().toHexString());
            employeeRepository.save(employee);
        }

        // Step 4: Return ReviewDecisionResponse DTO
        return new ReviewDecisionResponse(
                "Application status updated successfully",
                workflow.getId(),
                workflow.getStatus(),
                toDateString(workflow.getLastModificationDate())
        );
    }

    public List<DigitalDocumentDto> getAllDigitalDocuments() {
        List<DigitalDocument> docs = digitalDocumentRepository.findAll();

        return docs.stream()
                .map(doc -> new DigitalDocumentDto(
                        doc.getId(),
                        doc.getTitle(),
                        doc.getDescription(),
                        doc.getType(),
                        doc.getPath(),
                        doc.getIsRequired()
                ))
                .collect(Collectors.toList());
    }

    public Integer getUserIdByEmployeeId(String employeeId) {
        return employeeRepository.findById(employeeId)
                .map(Employee::getUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found for this employee"));
    }
}
