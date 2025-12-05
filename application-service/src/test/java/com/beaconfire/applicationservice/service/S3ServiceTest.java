package com.beaconfire.applicationservice.service;

import com.beaconfire.applicationservice.dto.PersonalDocumentUploadResponse;
import com.beaconfire.applicationservice.entity.DigitalDocument;
import com.beaconfire.applicationservice.entity.mongo.Employee;
import com.beaconfire.applicationservice.exception.EmployeeNotFoundException;
import com.beaconfire.applicationservice.repository.DigitalDocumentRepository;
import com.beaconfire.applicationservice.repository.mongo.EmployeeRepository;
import com.beaconfire.applicationservice.request.UploadDocumentRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class S3ServiceTest {

  @Mock private EmployeeRepository employeeRepository;

  @Mock private DigitalDocumentRepository digitalDocumentRepository;

  @Mock private MultipartFile multipartFile;

  @InjectMocks private S3Service s3Service;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);

    // mock values for S3 fields (skip actual AWS init)
    s3Service = spy(s3Service);
  }

  @Test
  void testUploadPersonalDocumentToEmployee_Success() throws IOException {
    String employeeId = "emp123";
    String fileUrl = "https://s3.fakebucket.amazonaws.com/onboarding-docs/emp123/sample.pdf";

    // Mock uploadFile to avoid real S3 call
    doReturn(fileUrl).when(s3Service).uploadFile(any(MultipartFile.class), eq(employeeId));

    Employee employee = new Employee();
    employee.setId(employeeId);
    employee.setPersonalDocuments(new ArrayList<>());

    when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));

    PersonalDocumentUploadResponse response =
        s3Service.uploadPersonalDocumentToEmployee(
            employeeId, multipartFile, "Test Title", "Test Comment");

    assertEquals("Document uploaded successfully", response.getMessage());
    assertEquals(employeeId, response.getEmployeeId());
    assertEquals("Test Title", response.getDocument().getTitle());
    assertEquals("Test Comment", response.getDocument().getComment());
    assertEquals(fileUrl, response.getDocument().getPath());

    verify(employeeRepository)
        .save(
            argThat(
                emp ->
                    emp.getPersonalDocuments().size() == 1
                        && emp.getPersonalDocuments().get(0).getTitle().equals("Test Title")));
  }

  @Test
  void testUploadAndSaveDocument_Success() throws IOException {
    UploadDocumentRequest request = mock(UploadDocumentRequest.class);
    MultipartFile file = mock(MultipartFile.class);

    when(request.getFile()).thenReturn(file);
    when(request.getTitle()).thenReturn("Policy PDF");
    when(request.getDescription()).thenReturn("Company Policy");
    when(request.getType()).thenReturn("PDF");

    String fakeUrl = "https://s3.fakebucket.amazonaws.com/onboarding-docs/shared/sample.pdf";

    doReturn(fakeUrl).when(s3Service).uploadFile(any(MultipartFile.class));

    when(digitalDocumentRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

    DigitalDocument saved = s3Service.uploadAndSaveDocument(request);

    assertEquals("Policy PDF", saved.getTitle());
    assertEquals("Company Policy", saved.getDescription());
    assertEquals("PDF", saved.getType());
    assertEquals(fakeUrl, saved.getPath());
    assertFalse(saved.getIsRequired());
  }
}
