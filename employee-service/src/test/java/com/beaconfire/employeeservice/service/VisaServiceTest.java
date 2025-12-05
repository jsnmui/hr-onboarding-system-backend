package com.beaconfire.employeeservice.service;

import com.beaconfire.employeeservice.dto.message.SimpleEmailMessage;
import com.beaconfire.employeeservice.dto.visa.*;
import com.beaconfire.employeeservice.entity.Employee;
import com.beaconfire.employeeservice.entity.PersonalDocument;
import com.beaconfire.employeeservice.entity.VisaStatus;
import com.beaconfire.employeeservice.exception.MongodbEntityNotFoundException;
import com.beaconfire.employeeservice.exception.TooManyVisaApplicationApproved;
import com.beaconfire.employeeservice.exception.TooManyVisaApplicationUnderReview;
import com.beaconfire.employeeservice.exception.VisaApplicationStatusNotMatchActionStatus;
import com.beaconfire.employeeservice.service.remote.RemoteEmailService;
import com.beaconfire.employeeservice.util.VisaApplicationStatusTransition.Action;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class VisaServiceTest {

    @Mock
    private RemoteEmailService remoteEmailService;
    @Mock
    private RabbitTemplate rabbitTemplate;
    @Mock
    private MongoTemplate mongoTemplate;
    @Mock
    private DocService docService;
    @Mock
    private EmployeeService employeeService;

    @InjectMocks
    private VisaService visaService;

    private Employee testEmployee;
    private VisaStatus testVisaStatus;

    @BeforeEach
    void setUp() {
        testVisaStatus = VisaStatus.builder()
                .id("visa123")
                .visaType("H1B")
                .activeFlag(true)
                .status(VisaStatus.Status.APPROVED)
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusYears(3))
                .applicationDocIds(Arrays.asList("doc123"))
                .lastModificationDate(LocalDate.now().minusDays(1))
                .build();

        testEmployee = Employee.builder()
                .userId(1)
                .firstName("John")
                .lastName("Doe")
                .email("john@example.com")
                .visaStatus(new ArrayList<>(Arrays.asList(testVisaStatus)))
                .build();
    }


    @Test
    void findVisaStatusByUserIdAndVisaStatusId_Success() {
        when(employeeService.getEmployeeByUserId(1)).thenReturn(testEmployee);

        VisaStatus result = visaService.findVisaStatusByUserIdAndVisaStatusId(1, "visa123");

        assertEquals(testVisaStatus, result);
        verify(employeeService).getEmployeeByUserId(1);
    }


    @Test
    void findVisaStatusByUserIdAndVisaStatusId_NotFound() {
        when(employeeService.getEmployeeByUserId(1)).thenReturn(testEmployee);

        assertThrows(MongodbEntityNotFoundException.class, 
            () -> visaService.findVisaStatusByUserIdAndVisaStatusId(1, "nonexistent"));
    }

    @Test
    void findVisaStatusByUserIdAndVisaStatusId_UserNotFound() {
        when(employeeService.getEmployeeByUserId(999)).thenThrow(new MongodbEntityNotFoundException("employee", "999"));

        assertThrows(MongodbEntityNotFoundException.class,
                () -> visaService.findVisaStatusByUserIdAndVisaStatusId(999, "visa123"));
        verify(employeeService).getEmployeeByUserId(999);
    }

    @Test
    void findVisaStatusByUserIdAndVisaStatusId_VisaStatusNotFound() {
        when(employeeService.getEmployeeByUserId(1)).thenReturn(testEmployee);

        assertThrows(MongodbEntityNotFoundException.class,
                () -> visaService.findVisaStatusByUserIdAndVisaStatusId(1, "nonexistent"));
        verify(employeeService).getEmployeeByUserId(1);
    }

    @Test
    void getAllVisaStatusDetailByUserId_Success() {
        PersonalDocument doc1 = PersonalDocument.builder()
                .id("doc1")
                .title("I-20")
                .path("path/to/doc1")
                .createDate(LocalDate.now())
                .build();

        VisaStatus visaStatus1 = VisaStatus.builder()
                .id("visa1")
                .visaType("F1")
                .activeFlag(true)
                .status(VisaStatus.Status.APPROVED)
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusYears(1))
                .applicationDocIds(Arrays.asList("doc1"))
                .build();

        Employee employeeWithDocs = Employee.builder()
                .userId(1)
                .firstName("John")
                .lastName("Doe")
                .email("john@example.com")
                .visaStatus(Arrays.asList(visaStatus1))
                .personalDocuments(Arrays.asList(doc1))
                .build();

        when(employeeService.getEmployeeByUserId(1)).thenReturn(employeeWithDocs);

        List<VisaStatusDetailDto> result = visaService.getAllVisaStatusDetailByUserId(1);

        assertNotNull(result);
        assertEquals(1, result.size());
        VisaStatusDetailDto dto = result.get(0);
        assertEquals("visa1", dto.getId());
        assertEquals("F1", dto.getVisaType());
        assertTrue(dto.getActiveFlag());
        assertEquals(VisaStatus.Status.APPROVED, dto.getStatus());
        assertEquals(1, dto.getApplicationDocs().size());
        assertEquals("doc1", dto.getApplicationDocs().get(0).getId());
    }


    @Test
    void updateVisaStatusBasicInfoByUserId_Success() {
        when(employeeService.getEmployeeByUserId(1)).thenReturn(testEmployee);
        when(mongoTemplate.updateFirst(any(Query.class), any(Update.class), eq(Employee.class)))
                .thenReturn(null);

        VisaStatusPatchBasicDto dto = VisaStatusPatchBasicDto.builder()
                .visaType("H1B")
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusYears(3))
                .build();

        assertDoesNotThrow(() ->
                visaService.updateVisaStatusBasicInfoByUserId(dto, 1, "visa123"));

        verify(employeeService).getEmployeeByUserId(1);
        verify(mongoTemplate).updateFirst(any(Query.class), any(Update.class), eq(Employee.class));
    }


    @Test
    void getAllVisaProfiles_Success() {
        Employee employee1 = Employee.builder()
                .userId(1)
                .firstName("John")
                .lastName("Doe")
                .visaStatus(Collections.singletonList(testVisaStatus))
                .build();

        Employee employee2 = Employee.builder()
                .userId(2)
                .firstName("Jane")
                .lastName("Smith")
                .visaStatus(Collections.emptyList())
                .build();

        when(employeeService.getAllEmployees()).thenReturn(Arrays.asList(employee1, employee2));
        when(employeeService.getEmployeeByUserId(1)).thenReturn(employee1);
        when(employeeService.getEmployeeByUserId(2)).thenReturn(employee2);

        List<VisaProfileDto> result = visaService.getAllVisaProfiles();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("John Doe", result.get(0).getFullName());
        assertEquals("Jane Smith", result.get(1).getFullName());
        assertEquals(testVisaStatus.getEndDate(), result.get(0).getValidWorkAuthDto().getExpirationDate());
    }


    @Test
    void getVisaProfileByUserId_Success() {
        when(employeeService.getEmployeeByUserId(1)).thenReturn(testEmployee);

        VisaProfileDto result = visaService.getVisaProfileByUserId(1);

        assertNotNull(result);
        assertEquals("John Doe", result.getFullName());
        assertEquals(testVisaStatus.getEndDate(), result.getValidWorkAuthDto().getExpirationDate());
    }


    @Test
    void initVisaApplication_Success() {
        when(employeeService.getEmployeeByUserId(1)).thenReturn(testEmployee);
        when(mongoTemplate.updateFirst(any(Query.class), any(Update.class), eq(Employee.class)))
            .thenReturn(null);

        VisaStatusInitDto dto = VisaStatusInitDto.builder()
                .userId(1)
                .visaType("F1")
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusYears(1))
                .build();

        assertDoesNotThrow(() -> visaService.initVisaApplication(dto));
        verify(mongoTemplate).updateFirst(any(Query.class), any(Update.class), eq(Employee.class));
    }

    @Test
    void initVisaApplication_ThrowsException_WhenAlreadyHasApplicationUnderReview() {
        VisaStatus underReviewVisa = VisaStatus.builder()
                .id("visa456")
                .status(VisaStatus.Status.I20_UNDER_REVIEW)
                .build();
        testEmployee.setVisaStatus(Collections.singletonList(underReviewVisa));

        when(employeeService.getEmployeeByUserId(1)).thenReturn(testEmployee);

        VisaStatusInitDto dto = VisaStatusInitDto.builder()
                .userId(1)
                .visaType("F1")
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusYears(1))
                .build();

        assertThrows(TooManyVisaApplicationUnderReview.class, 
            () -> visaService.initVisaApplication(dto));
    }

    @Test
    void getValidWorkAuthByUserId_Success() {
        VisaStatus validVisa = VisaStatus.builder()
                .id("visa123")
                .visaType("H1B")
                .status(VisaStatus.Status.APPROVED)
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusYears(3))
                .lastModificationDate(LocalDate.now())
                .build();

        Employee employeeWithValidVisa = Employee.builder()
                .userId(1)
                .visaStatus(Collections.singletonList(validVisa))
                .build();

        when(employeeService.getEmployeeByUserId(1)).thenReturn(employeeWithValidVisa);

        ValidWorkAuthDto result = visaService.getValidWorkAuthByUserId(1);

        assertNotNull(result);
        assertEquals("visa123", result.getVisaId());
        assertEquals("H1B", result.getVisaType());
        assertTrue(result.getDaysLeft() > 0);
    }

    @Test
    void getInvalidWorkAuthDtos_Success() {
        VisaStatus rejectedVisa = VisaStatus.builder()
                .id("visa1")
                .visaType("F1")
                .status(VisaStatus.Status.REJECTED)
                .startDate(LocalDate.now().minusYears(1))
                .build();

        VisaStatus expiredVisa = VisaStatus.builder()
                .id("visa2")
                .visaType("H1B")
                .status(VisaStatus.Status.EXPIRED)
                .startDate(LocalDate.now().minusYears(2))
                .build();

        Employee employeeWithInvalidVisas = Employee.builder()
                .userId(1)
                .visaStatus(Arrays.asList(rejectedVisa, expiredVisa))
                .build();

        when(employeeService.getEmployeeByUserId(1)).thenReturn(employeeWithInvalidVisas);

        List<WorkAuthDetailDto> result = visaService.getInvalidWorkAuthDtos(1);

        assertNotNull(result);
        assertEquals(2, result.size());
        // Verify sorting by start date
        assertEquals("visa2", result.get(0).getVisaId());
        assertEquals("visa1", result.get(1).getVisaId());
    }

    @Test
    void rejectVisaApplication_Success() {
        VisaStatus underReviewVisa = VisaStatus.builder()
                .id("visa123")
                .status(VisaStatus.Status.I20_UNDER_REVIEW)
                .build();

        Employee employeeWithUnderReviewVisa = Employee.builder()
                .userId(1)
                .email("test@test.com")
                .visaStatus(Collections.singletonList(underReviewVisa))
                .build();

        when(employeeService.getEmployeeByUserId(1)).thenReturn(employeeWithUnderReviewVisa);
        when(mongoTemplate.updateFirst(any(), any(), eq(Employee.class))).thenReturn(null);
        when(remoteEmailService.getSerializedMessage(any())).thenReturn(ResponseEntity.ok("mockMessage"));

        ReviewVisaStatusRequestDto dto = ReviewVisaStatusRequestDto.builder()
                .userId(1)
                .visaStatusId("visa123")
                .comment("Rejected")
                .build();

        assertDoesNotThrow(() -> visaService.rejectVisaApplication(dto));

        verify(mongoTemplate, times(2)).updateFirst(any(), any(), eq(Employee.class));
        verify(rabbitTemplate).convertAndSend(eq("emailExchange"), eq("email"), anyString());
    }

    @Test
    void rejectVisaApplication_NotUnderReview_ThrowsException() {
        VisaStatus approvedVisa = VisaStatus.builder()
                .id("visa123")
                .status(VisaStatus.Status.APPROVED)
                .build();

        Employee employee = Employee.builder()
                .userId(1)
                .visaStatus(Collections.singletonList(approvedVisa))
                .build();

        when(employeeService.getEmployeeByUserId(1)).thenReturn(employee);

        ReviewVisaStatusRequestDto dto = ReviewVisaStatusRequestDto.builder()
                .userId(1)
                .visaStatusId("visa123")
                .build();

        assertThrows(VisaApplicationStatusNotMatchActionStatus.class,
                () -> visaService.rejectVisaApplication(dto));
    }


    @Test
    void rejectVisaDocument_Success() {
        VisaStatus underReviewVisa = VisaStatus.builder()
                .id("visa123")
                .status(VisaStatus.Status.I20_UNDER_REVIEW)
                .build();

        Employee employee = Employee.builder()
                .userId(1)
                .email("test@test.com")
                .visaStatus(Collections.singletonList(underReviewVisa))
                .build();

        when(employeeService.getEmployeeByUserId(1)).thenReturn(employee);
        when(mongoTemplate.updateFirst(any(), any(), eq(Employee.class))).thenReturn(null);
        when(remoteEmailService.getSerializedMessage(any())).thenReturn(ResponseEntity.ok("mockMessage"));

        ReviewVisaStatusRequestDto dto = ReviewVisaStatusRequestDto.builder()
                .userId(1)
                .visaStatusId("visa123")
                .docId("doc123")
                .comment("Document rejected")
                .build();

        assertDoesNotThrow(() -> visaService.rejectVisaDocument(dto));

        verify(mongoTemplate, times(2)).updateFirst(any(), any(), eq(Employee.class));
        verify(rabbitTemplate).convertAndSend(eq("emailExchange"), eq("email"), anyString());
    }

    @Test
    void rejectVisaDocument_NotUnderReview_ThrowsException() {
        VisaStatus pendingVisa = VisaStatus.builder()
                .id("visa123")
                .status(VisaStatus.Status.I20_NEEDED)
                .build();

        Employee employee = Employee.builder()
                .userId(1)
                .visaStatus(Collections.singletonList(pendingVisa))
                .build();

        when(employeeService.getEmployeeByUserId(1)).thenReturn(employee);

        ReviewVisaStatusRequestDto dto = ReviewVisaStatusRequestDto.builder()
                .userId(1)
                .visaStatusId("visa123")
                .build();

        assertThrows(VisaApplicationStatusNotMatchActionStatus.class,
                () -> visaService.rejectVisaDocument(dto));
    }


    @Test
    void revokeVisaApplication_Success() {
        when(employeeService.getEmployeeByUserId(1)).thenReturn(testEmployee);
        when(mongoTemplate.updateFirst(any(), any(), eq(Employee.class))).thenReturn(null);
        when(remoteEmailService.getSerializedMessage(any())).thenReturn(ResponseEntity.ok("mockMessage"));

        ReviewVisaStatusRequestDto dto = ReviewVisaStatusRequestDto.builder()
                .userId(1)
                .visaStatusId("visa123")
                .build();

        assertDoesNotThrow(() -> visaService.revokeVisaApplication(dto));

        verify(mongoTemplate).updateFirst(any(), any(), eq(Employee.class));
        verify(rabbitTemplate).convertAndSend(eq("emailExchange"), eq("email"), anyString());
    }

    @Test
    void approveVisaDocument_Success() {
        VisaStatus underReviewVisa = VisaStatus.builder()
                .id("visa123")
                .status(VisaStatus.Status.I20_UNDER_REVIEW)
                .build();

        Employee employee = Employee.builder()
                .userId(1)
                .email("test@test.com")
                .visaStatus(Collections.singletonList(underReviewVisa))
                .build();

        when(employeeService.getEmployeeByUserId(1)).thenReturn(employee);
        when(mongoTemplate.updateFirst(any(), any(), eq(Employee.class))).thenReturn(null);
        when(remoteEmailService.getSerializedMessage(any())).thenReturn(ResponseEntity.ok("mockMessage"));

        ReviewVisaStatusRequestDto dto = ReviewVisaStatusRequestDto.builder()
                .userId(1)
                .visaStatusId("visa123")
                .build();

        assertDoesNotThrow(() -> visaService.approveVisaDocument(dto));

        verify(mongoTemplate).updateFirst(any(), any(), eq(Employee.class));
        verify(rabbitTemplate).convertAndSend(eq("emailExchange"), eq("email"), anyString());
    }

    @Test
    void approveVisaDocument_EadUnderReview_CallsApproveVisaApplication() {
        // Setup
        VisaStatus eadUnderReviewVisa = VisaStatus.builder()
                .id("visa123")
                .status(VisaStatus.Status.EAD_UNDER_REVIEW)
                .build();

        Employee employee = Employee.builder()
                .userId(1)
                .visaStatus(Collections.singletonList(eadUnderReviewVisa))
                .build();

        when(employeeService.getEmployeeByUserId(1)).thenReturn(employee);
        when(remoteEmailService.getSerializedMessage(any())).thenReturn(ResponseEntity.ok("mockMessage"));

        ReviewVisaStatusRequestDto dto = ReviewVisaStatusRequestDto.builder()
                .userId(1)
                .visaStatusId("visa123")
                .build();

        // Create spy of visaService to verify method call
        VisaService visaServiceSpy = spy(visaService);

        // Execute
        visaServiceSpy.approveVisaDocument(dto);

        // Verify that approveVisaApplication was called with the same DTO
        verify(visaServiceSpy).approveVisaApplication(dto);
    }



    @Test
    void approveVisaApplication_Success() {
        VisaStatus pendingVisa = VisaStatus.builder()
                .id("visa789")
                .status(VisaStatus.Status.I20_UNDER_REVIEW)
                .build();
        testEmployee.setVisaStatus(Collections.singletonList(pendingVisa));

        when(employeeService.getEmployeeByUserId(1)).thenReturn(testEmployee);
        when(mongoTemplate.updateFirst(any(Query.class), any(Update.class), eq(Employee.class)))
                .thenReturn(null);
        when(remoteEmailService.getSerializedMessage(any())).thenReturn(ResponseEntity.ok("mockJsonMessage"));

        ReviewVisaStatusRequestDto dto = ReviewVisaStatusRequestDto.builder()
                .userId(1)
                .visaStatusId("visa789")
                .build();

        assertDoesNotThrow(() -> visaService.approveVisaApplication(dto));

        // Verify the email was sent
        verify(remoteEmailService).getSerializedMessage(any());
        verify(rabbitTemplate).convertAndSend(eq("emailExchange"), eq("email"), anyString());
        verify(mongoTemplate).updateFirst(any(Query.class), any(Update.class), eq(Employee.class));
    }

    @Test
    void approveVisaApplication_ThrowsException_WhenStatusNotMatch() {
        when(employeeService.getEmployeeByUserId(1)).thenReturn(testEmployee);
        ReviewVisaStatusRequestDto dto = ReviewVisaStatusRequestDto.builder()
                .userId(1)
                .visaStatusId("visa123")
                .build();

        assertThrows(VisaApplicationStatusNotMatchActionStatus.class,
            () -> visaService.approveVisaApplication(dto));
    }

    @Test
    void approveVisaDocument_NotUnderReview_ThrowsException() {
        VisaStatus approvedVisa = VisaStatus.builder()
                .id("visa123")
                .status(VisaStatus.Status.APPROVED)
                .build();

        Employee employee = Employee.builder()
                .userId(1)
                .visaStatus(Collections.singletonList(approvedVisa))
                .build();

        when(employeeService.getEmployeeByUserId(1)).thenReturn(employee);

        ReviewVisaStatusRequestDto dto = ReviewVisaStatusRequestDto.builder()
                .userId(1)
                .visaStatusId("visa123")
                .build();

        assertThrows(VisaApplicationStatusNotMatchActionStatus.class,
                () -> visaService.approveVisaDocument(dto));
    }


    @Test
    void approveVisaApplication_ThrowsException_WhenAlreadyHaveOneApproved() {
        when(employeeService.getEmployeeByUserId(1)).thenReturn(testEmployee);

        // Already approved visa
        VisaStatus approvedVisa = VisaStatus.builder()
                .id("visa123")
                .status(VisaStatus.Status.APPROVED)
                .activeFlag(true)
                .build();

        // Visa being approved now
        VisaStatus underReviewVisa = VisaStatus.builder()
                .id("visa456")
                .status(VisaStatus.Status.I20_UNDER_REVIEW)
                .activeFlag(false)
                .build();

        testEmployee.setVisaStatus(Arrays.asList(approvedVisa, underReviewVisa));
        ReviewVisaStatusRequestDto dto = ReviewVisaStatusRequestDto.builder()
                .userId(1)
                .visaStatusId("visa456")
                .build();

        assertThrows(TooManyVisaApplicationApproved.class,
                () -> visaService.approveVisaApplication(dto));
    }

    @Test
    void submitVisaDocument_Success() throws Exception {
        testVisaStatus.setStatus(VisaStatus.Status.I20_NEEDED);
        when(employeeService.getEmployeeByUserId(1)).thenReturn(testEmployee);
        when(docService.uploadFile(any(), any())).thenReturn("fileKey");
        doNothing().when(docService).addPersonalDocumentByUserId(anyInt(), any(PersonalDocument.class));
        when(mongoTemplate.updateFirst(any(Query.class), any(Update.class), eq(Employee.class)))
            .thenReturn(null);
        when(remoteEmailService.getSerializedMessage(any())).thenReturn(ResponseEntity.ok("mockJsonMessage"));

        MockMultipartFile file = new MockMultipartFile(
            "file", "test.pdf", "application/pdf", "test content".getBytes());

        assertDoesNotThrow(() -> visaService.submitVisaDocument(file, "visa123", 1, "Test Doc"));
        verify(docService).uploadFile(any(), any());
        verify(mongoTemplate, times(1)).updateFirst(any(Query.class), any(Update.class), eq(Employee.class));
    }



    @Test
    void findActiveVisa_WithNullList_ReturnsNA() {
        assertEquals("N/A", visaService.findActiveVisa(null));
    }

    @Test
    void findActiveVisa_WithEmptyList_ReturnsNA() {
        assertEquals("N/A", visaService.findActiveVisa(Collections.emptyList()));
    }

    @Test
    void findActiveVisa_WithActiveVisa_ReturnsVisaType() {
        List<VisaStatus> visaStatuses = Collections.singletonList(testVisaStatus);
        assertEquals("H1B", visaService.findActiveVisa(visaStatuses));
    }

    @Test
    void findActiveVisa_WithNoActiveVisa_ReturnsNA() {
        testVisaStatus.setActiveFlag(false);
        List<VisaStatus> visaStatuses = Collections.singletonList(testVisaStatus);
        assertEquals("N/A", visaService.findActiveVisa(visaStatuses));
    }
}