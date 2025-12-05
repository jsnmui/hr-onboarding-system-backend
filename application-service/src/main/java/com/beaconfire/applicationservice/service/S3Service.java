package com.beaconfire.applicationservice.service;

import com.beaconfire.applicationservice.dto.PersonalDocumentDto;
import com.beaconfire.applicationservice.dto.PersonalDocumentUploadResponse;
import com.beaconfire.applicationservice.entity.DigitalDocument;
import com.beaconfire.applicationservice.entity.mongo.Employee;
import com.beaconfire.applicationservice.entity.mongo.PersonalDocument;
import com.beaconfire.applicationservice.exception.EmployeeNotFoundException;
import com.beaconfire.applicationservice.repository.DigitalDocumentRepository;
import com.beaconfire.applicationservice.repository.mongo.EmployeeRepository;
import com.beaconfire.applicationservice.request.UploadDocumentRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class S3Service {

    @Value("${aws.s3.accessKey}")
    private String accessKey;

    @Value("${aws.s3.secretKey}")
    private String secretKey;

    @Value("${aws.s3.region}")
    private String region;

    @Value("${aws.s3.bucket}")
    private String bucketName;

    private S3Client s3Client;

    private final DigitalDocumentRepository digitalDocumentRepository;
    private final EmployeeRepository employeeRepository;

    @PostConstruct
    public void init() {
        s3Client = S3Client.builder()
                .region(Region.of(region))
                .credentialsProvider(
                        StaticCredentialsProvider.create(
                                AwsBasicCredentials.create(accessKey, secretKey)
                        )
                )
                .build();
    }

    /**
     * Upload a file to AWS S3 and return the file URL.
     */
    public String uploadFile(MultipartFile file, String userId) throws IOException {
        String fileName = "personalDocuments/" + userId + "/" +
                UUID.randomUUID() + "-" + file.getOriginalFilename();

        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(fileName)
                .build();

        s3Client.putObject(request, RequestBody.fromBytes(file.getBytes()));

        return "https://" + bucketName + ".s3." + region + ".amazonaws.com/" + fileName;
    }

    public String uploadFile(MultipartFile file) throws IOException {
        String fileName = "onboarding-docs/shared/" +
                UUID.randomUUID() + "-" + file.getOriginalFilename();

        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(fileName)
                .build();

        s3Client.putObject(request, RequestBody.fromBytes(file.getBytes()));

        return "https://" + bucketName + ".s3." + region + ".amazonaws.com/" + fileName;
    }

    /**
     * Upload file to S3 and attach metadata to a specific employee's personalDocuments array.
     */
    public PersonalDocumentUploadResponse uploadPersonalDocumentToEmployee(
            String employeeId,
            MultipartFile file,
            String title,
            String comment
    ) throws IOException {
        // Step 1: Find employee
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new EmployeeNotFoundException(employeeId));

        // Step 2: Extract userId
        Integer userId = employee.getUserId();
        if (userId == null) {
            throw new IllegalStateException("Employee missing userId");
        }

        // Step 3: Upload to S3
        String fileUrl = uploadFile(file, userId.toString());

        // Step 4: Create and populate Mongo entity object
        PersonalDocument personalDoc = new PersonalDocument();
        personalDoc.setTitle(title);
        personalDoc.setComment(comment);
        personalDoc.setPath(fileUrl);
        personalDoc.setCreateDate(new Date());

        // Step 5: Append to personalDocuments list
        if (employee.getPersonalDocuments() == null) {
            employee.setPersonalDocuments(new ArrayList<>());
        }

        employee.getPersonalDocuments().add(personalDoc);
        employeeRepository.save(employee);

        // Step 4: Create response DTO
        PersonalDocumentDto responseDto = new PersonalDocumentDto();
        responseDto.setTitle(title);
        responseDto.setComment(comment);
        responseDto.setPath(fileUrl);
        responseDto.setCreateDate(personalDoc.getCreateDate());

        return new PersonalDocumentUploadResponse(
                "Document uploaded successfully",
                employeeId,
                responseDto
        );
    }

    /**
     * Upload file to S3 and store metadata in the DigitalDocument table.
     * This is used for shared documents, not personal employee docs.
     */
    public DigitalDocument uploadAndSaveDocument(UploadDocumentRequest request) throws IOException {
        String fileUrl = uploadFile(request.getFile());

        DigitalDocument doc = new DigitalDocument();
        doc.setTitle(request.getTitle());
        doc.setDescription(request.getDescription());
        doc.setType(request.getType());
        doc.setPath(fileUrl);
        doc.setIsRequired(false); // User-uploaded, not admin-required

        return digitalDocumentRepository.save(doc);
    }
}
