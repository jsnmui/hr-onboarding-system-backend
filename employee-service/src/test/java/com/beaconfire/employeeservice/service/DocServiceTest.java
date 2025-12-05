package com.beaconfire.employeeservice.service;

import com.beaconfire.employeeservice.dto.document.AddPersonalDocumentDto;
import com.beaconfire.employeeservice.dto.document.CommentPersonalDocumentDto;
import com.beaconfire.employeeservice.entity.Employee;
import com.beaconfire.employeeservice.entity.PersonalDocument;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DocServiceTest {

    @Mock
    private EmployeeService employeeService;

    @Mock
    private S3Client s3Client;

    @Mock
    private S3Presigner s3Presigner;

    @Mock
    private MongoTemplate mongoTemplate;

    @InjectMocks
    private DocService docService;

    private Employee testEmployee;
    private PersonalDocument testDocument;
    private final Integer TEST_USER_ID = 1;

    @BeforeEach
    void setUp() {
        testDocument = PersonalDocument.builder()
                .id("test-doc-id")
                .path("test/path")
                .title("Test Document")
                .createDate(LocalDate.now())
                .build();

        testEmployee = Employee.builder()
                .userId(TEST_USER_ID)
                .personalDocuments(Arrays.asList(testDocument))
                .build();
    }

    @Test
    void getAllPersonalDocumentsByUserId_Success() {
        when(employeeService.getEmployeeByUserId(TEST_USER_ID)).thenReturn(testEmployee);

        List<PersonalDocument> result = docService.getAllPersonalDocumentsByUserId(TEST_USER_ID);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testDocument.getId(), result.get(0).getId());
        verify(employeeService).getEmployeeByUserId(TEST_USER_ID);
    }

    @Test
    void addPersonalDocumentByUserId_Success() {
        when(employeeService.getEmployeeByUserId(TEST_USER_ID)).thenReturn(testEmployee);
        when(mongoTemplate.updateFirst(any(Query.class), any(Update.class), eq(Employee.class)))
                .thenReturn(null);

        PersonalDocument newDoc = PersonalDocument.builder()
                .id("new-doc")
                .title("New Document")
                .build();

        docService.addPersonalDocumentByUserId(TEST_USER_ID, newDoc);

        verify(mongoTemplate).updateFirst(any(Query.class), any(Update.class), eq(Employee.class));
    }

    @Test
    void addAndUploadPersonalDocumentByUserId_Success() throws IOException {
        MultipartFile file = new MockMultipartFile(
                "test-file",
                "test.txt",
                "text/plain",
                "test content".getBytes()
        );

        AddPersonalDocumentDto dto = AddPersonalDocumentDto.builder()
                .title("Test Upload")
                .build();

        when(s3Client.putObject(any(PutObjectRequest.class), (RequestBody) any())).thenReturn(null);

        docService.addAndUploadPersonalDocumentByUserId(TEST_USER_ID, file, dto);

        verify(s3Client).putObject(any(PutObjectRequest.class),(RequestBody) any());
        verify(mongoTemplate).updateFirst(any(Query.class), any(Update.class), eq(Employee.class));
    }

    @Test
    void commentPersonalDocument_Success() {
        CommentPersonalDocumentDto dto = CommentPersonalDocumentDto.builder()
                .userId(TEST_USER_ID)
                .docId("test-doc-id")
                .comment("Test comment")
                .build();

        when(mongoTemplate.updateFirst(any(Query.class), any(Update.class), eq(Employee.class)))
                .thenReturn(null);

        docService.commentPersonalDocumentByUserIdDocId(dto);

        verify(mongoTemplate).updateFirst(any(Query.class), any(Update.class), eq(Employee.class));
    }

    @Test
    void uploadFile_Success() throws IOException {
        MultipartFile file = new MockMultipartFile(
                "test-file",
                "test.txt",
                "text/plain",
                "test content".getBytes()
        );

        when(s3Client.putObject(any(PutObjectRequest.class), (RequestBody) any())).thenReturn(null);

        String result = docService.uploadFile(file, "test/path.txt");

        assertNotNull(result);
        verify(s3Client).putObject(any(PutObjectRequest.class), (RequestBody)  any());
    }

    @Test
    void downloadFile_Success() throws IOException {
        // Instead of mocking ResponseInputStream, we verify the correct request is made
        when(s3Client.getObject(any(GetObjectRequest.class))).thenAnswer(invocation -> {
            GetObjectRequest request = invocation.getArgument(0);
            assertEquals("test/path.txt", request.key());
            // Return null since we can't mock ResponseInputStream
            return null;
        });

        try {
            docService.downloadFile("test/path.txt");
        } catch (NullPointerException e) {
            // Expected since we return null from the mock
        }

        verify(s3Client).getObject(any(GetObjectRequest.class));
    }

    @Test
    void generatePresignedUrl_Success() throws IOException {
        PresignedGetObjectRequest presignedRequest = mock(PresignedGetObjectRequest.class);
        when(presignedRequest.url()).thenReturn(new URL("https://test-url.com"));
        when(s3Presigner.presignGetObject(any(GetObjectPresignRequest.class))).thenReturn(presignedRequest);

        String result = docService.generatePresignedUrl("test/path.txt");

        assertNotNull(result);
        verify(s3Presigner).presignGetObject(any(GetObjectPresignRequest.class));
    }

    @Test
    void deleteFile_Success() throws IOException {
        when(s3Client.deleteObject(any(DeleteObjectRequest.class))).thenReturn(null);

        docService.deleteFile("test/path.txt");

        verify(s3Client).deleteObject(any(DeleteObjectRequest.class));
    }
}