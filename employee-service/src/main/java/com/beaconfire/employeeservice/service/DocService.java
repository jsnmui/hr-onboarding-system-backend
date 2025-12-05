package com.beaconfire.employeeservice.service;

import com.beaconfire.employeeservice.dto.document.AddPersonalDocumentDto;
import com.beaconfire.employeeservice.dto.document.CommentPersonalDocumentDto;
import com.beaconfire.employeeservice.entity.Employee;
import com.beaconfire.employeeservice.entity.PersonalDocument;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;

import java.util.*;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DocService {

    private final EmployeeService employeeService;

    private final S3Client s3Client;
    private final S3Presigner s3Presigner;
    private final MongoTemplate mongoTemplate;

    @Value("${aws.s3.bucket}")
    private String bucketName;


    // Personal Document CRUD

    @Transactional
    public List<PersonalDocument> getAllPersonalDocumentsByUserId(Integer userId) {
        Employee employee = employeeService.getEmployeeByUserId(userId);
        return employee.getPersonalDocuments().stream()
                .sorted(Comparator.comparing(PersonalDocument::getCreateDate).reversed())
                .collect(Collectors.toList());
    }

    public void addPersonalDocumentByUserId(Integer userId, PersonalDocument newDoc) {
        employeeService.getEmployeeByUserId(userId);
        Query query = new Query(Criteria.where("userId").is(userId));
        Update update = new Update().push("personalDocuments", newDoc);
        mongoTemplate.updateFirst(query, update, Employee.class);
    }

    public void addAndUploadPersonalDocumentByUserId(Integer userId, MultipartFile file, AddPersonalDocumentDto addPersonalDocumentDto) {
        String fileKey;
        String docId = UUID.randomUUID().toString();
        try {
            String filePath = "personalDocuments/" + userId + "/" + docId + "-" + file.getOriginalFilename();
            fileKey = uploadFile(file, filePath);
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload file to S3: " + e.getMessage());
        }

        PersonalDocument newDoc = PersonalDocument.builder()
                .title(addPersonalDocumentDto.getTitle())
                .createDate(LocalDate.now())
                .path(fileKey)
                .id(docId)
                .build();
        addPersonalDocumentByUserId(userId, newDoc);
    }

    public void commentPersonalDocumentByUserIdDocId(CommentPersonalDocumentDto commentPersonalDocumentDto) {
        Integer userId = commentPersonalDocumentDto.getUserId();
        String docId = commentPersonalDocumentDto.getDocId();
        String comment = commentPersonalDocumentDto.getComment();
        Query query = new Query(Criteria.where("userId").is(userId)
                .and("personalDocuments.id").is(docId));

        Update update = new Update().set("personalDocuments.$.comment", comment);
        mongoTemplate.updateFirst(query, update, Employee.class);
    }


    // S3 file storage
    public String uploadFile(MultipartFile file, String path) throws IOException {
        String key = convertToURLSafeName(path);

        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .contentType(file.getContentType())
                .build();

        s3Client.putObject(putObjectRequest, RequestBody.fromBytes(file.getBytes()));

//        return "https://%s.s3.amazonaws.com/%s".formatted(bucketName, key);
        return key;
    }

    public ResponseInputStream<GetObjectResponse> downloadFile(String key) throws IOException {
        String encodedUrl = convertToURLSafeName(key);
        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(encodedUrl)
                .build();

        ResponseInputStream<GetObjectResponse> s3Object = s3Client.getObject(getObjectRequest);
        return s3Object; // Java 9+ (for Java 8, use ByteArrayOutputStream)
    }


    public String generatePresignedUrl(String key) throws UnsupportedEncodingException {
        key = convertToURLSafeName(key);
        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build();

        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(15))
                .getObjectRequest(getObjectRequest)
                .build();

        return s3Presigner.presignGetObject(presignRequest).url().toString();
    }

    public void deleteFile(String key) throws UnsupportedEncodingException {
        key = convertToURLSafeName(key);
        DeleteObjectRequest deleteObjectRequest = DeleteObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build();
        s3Client.deleteObject(deleteObjectRequest);
    }

    public String convertToURLSafeName(String name) throws UnsupportedEncodingException {
        String[] parts = name.split("/");
        for (int i = 0; i < parts.length; i++) {
            parts[i] = URLEncoder.encode(parts[i], StandardCharsets.UTF_8.toString());
        }
        return String.join("/", parts);
    }
}
