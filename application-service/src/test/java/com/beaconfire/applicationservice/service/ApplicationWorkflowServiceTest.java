package com.beaconfire.applicationservice.service;

import com.beaconfire.applicationservice.dto.*;
import com.beaconfire.applicationservice.entity.ApplicationWorkflow;
import com.beaconfire.applicationservice.entity.mongo.Employee;
import com.beaconfire.applicationservice.exception.EmployeeNotFoundException;
import com.beaconfire.applicationservice.exception.WorkflowAlreadySubmittedException;
import com.beaconfire.applicationservice.exception.WorkflowNotFoundException;
import com.beaconfire.applicationservice.repository.ApplicationWorkflowRepository;
import com.beaconfire.applicationservice.repository.DigitalDocumentRepository;
import com.beaconfire.applicationservice.repository.mongo.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.core.Authentication;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ApplicationWorkflowServiceTest {

  @Mock private ApplicationWorkflowRepository workflowRepository;

  @Mock private EmployeeRepository employeeRepository;

  @Mock private DigitalDocumentRepository digitalDocumentRepository;

  @Mock private Authentication authentication;

  @InjectMocks private ApplicationWorkflowService service;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
  }

  @Test
  void testGetApplicationStatusForUser_NewWorkflow() {
    Integer userId = 1;
    Employee employee = new Employee();
    employee.setUserId(userId);
    employee.setId("e123");

    when(employeeRepository.findByUserId(userId)).thenReturn(Optional.empty());
    when(employeeRepository.save(any())).thenReturn(employee);
    when(workflowRepository.findByEmployeeId("e123")).thenReturn(null);

    ApplicationStatusResponse response =
        service.getApplicationStatusForUser(userId, authentication);

    assertEquals("e123", response.getEmployeeId());
    assertEquals("OPEN", response.getStatus());
    assertNull(response.getRedirect());
  }

  @Test
  void testGetApplicationStatusForUser_ExistingWorkflow() {
    Integer userId = 1;
    Employee employee = new Employee();
    employee.setUserId(userId);
    employee.setId("e123");

    ApplicationWorkflow workflow = new ApplicationWorkflow();
    workflow.setEmployeeId("e123");
    workflow.setStatus("COMPLETED");

    when(employeeRepository.findByUserId(userId)).thenReturn(Optional.of(employee));
    when(workflowRepository.findByEmployeeId("e123")).thenReturn(workflow);

    ApplicationStatusResponse response =
        service.getApplicationStatusForUser(userId, authentication);

    assertEquals("COMPLETED", response.getStatus());
    assertEquals("EMPLOYEE_HOME", response.getRedirect());
  }

  @Test
  void testGetOnboardingFormWithStatus_Success() {
    String employeeId = "e123";
    Employee employee = new Employee();
    employee.setId(employeeId);

    ApplicationWorkflow workflow = new ApplicationWorkflow();
    workflow.setEmployeeId(employeeId);
    workflow.setStatus("OPEN");

    when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));
    when(workflowRepository.findByEmployeeId(employeeId)).thenReturn(workflow);

    OnboardingFormResponse response = service.getOnboardingFormWithStatus(employeeId);

    assertEquals("OPEN", response.getStatus());
    assertEquals(employeeId, response.getEmployeeId());
    assertEquals(employee, response.getEmployee());
  }

  @Test
  void testGetOnboardingFormWithStatus_EmployeeNotFound() {
    when(employeeRepository.findById("e404")).thenReturn(Optional.empty());

    assertThrows(
        EmployeeNotFoundException.class,
        () -> {
          service.getOnboardingFormWithStatus("e404");
        });
  }

  @Test
  void testSubmitOnboardingApplication_Success() {
    String employeeId = "e123";

    Employee original = new Employee();
    original.setId(employeeId);
    original.setUserId(42);

    Employee updated = new Employee();
    updated.setUserId(999); // Should be overwritten by service

    ApplicationWorkflow workflow = new ApplicationWorkflow();
    workflow.setEmployeeId(employeeId);
    workflow.setStatus("OPEN");

    when(workflowRepository.findByEmployeeId(employeeId)).thenReturn(workflow);
    when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(original));

    FormUpdateResponse response = service.submitOnboardingApplication(employeeId, updated);

    assertTrue(response.isSuccess());
    assertEquals("PENDING", response.getStatus());
    assertEquals("Application submitted successfully.", response.getMessage());

    // Ensure userId is not overwritten by client input
    verify(employeeRepository)
        .save(argThat(emp -> emp.getUserId().equals(42) && emp.getId().equals(employeeId)));

    verify(workflowRepository).save(argThat(wf -> "PENDING".equals(wf.getStatus())));
  }

  @Test
  void testSubmitOnboardingApplication_AlreadySubmitted_ThrowsException() {
    String employeeId = "e123";
    Employee updated = new Employee();

    ApplicationWorkflow workflow = new ApplicationWorkflow();
    workflow.setEmployeeId(employeeId);
    workflow.setStatus("PENDING");

    when(workflowRepository.findByEmployeeId(employeeId)).thenReturn(workflow);

    WorkflowAlreadySubmittedException ex =
        assertThrows(
            WorkflowAlreadySubmittedException.class,
            () -> service.submitOnboardingApplication(employeeId, updated));

    assertTrue(ex.getMessage().contains("PENDING"));
  }

  @Test
  void testUpdateOnboardingForm_Success() {
    String employeeId = "e123";
    Integer userId = 42;

    Employee original = new Employee();
    original.setId(employeeId);
    original.setUserId(userId);

    Employee updated = new Employee();
    updated.setUserId(999); // should be ignored
    updated.setFirstName("John");

    ApplicationWorkflow workflow = new ApplicationWorkflow();
    workflow.setId(1);
    workflow.setEmployeeId(employeeId);
    workflow.setStatus("OPEN");

    when(workflowRepository.findByEmployeeId(employeeId)).thenReturn(workflow);
    when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(original));

    FormUpdateResponse response = service.updateOnboardingForm(employeeId, updated);

    assertTrue(response.isSuccess());
    assertEquals("Application form updated successfully.", response.getMessage());
    assertEquals("OPEN", response.getStatus());
    assertNotNull(response.getLastModificationDate());

    verify(employeeRepository)
        .save(argThat(emp -> emp.getUserId().equals(userId) && emp.getFirstName().equals("John")));
    verify(workflowRepository).save(any(ApplicationWorkflow.class));
  }

  @Test
  void testUpdateOnboardingForm_WorkflowNotFound() {
    String employeeId = "e123";
    Employee updated = new Employee();

    when(workflowRepository.findByEmployeeId(employeeId)).thenReturn(null);

    assertThrows(
        WorkflowNotFoundException.class, () -> service.updateOnboardingForm(employeeId, updated));
  }

  @Test
  void testUpdateOnboardingForm_AlreadySubmitted() {
    String employeeId = "e123";
    Employee updated = new Employee();

    ApplicationWorkflow workflow = new ApplicationWorkflow();
    workflow.setId(1);
    workflow.setEmployeeId(employeeId);
    workflow.setStatus("PENDING");

    when(workflowRepository.findByEmployeeId(employeeId)).thenReturn(workflow);

    WorkflowAlreadySubmittedException ex =
        assertThrows(
            WorkflowAlreadySubmittedException.class,
            () -> service.updateOnboardingForm(employeeId, updated));

    assertTrue(ex.getMessage().contains("PENDING"));
    assertTrue(ex.getMessage().contains("1"));
  }

  @Test
  void testUpdateOnboardingForm_EmployeeNotFound() {
    String employeeId = "e123";
    Employee updated = new Employee();

    ApplicationWorkflow workflow = new ApplicationWorkflow();
    workflow.setId(1);
    workflow.setEmployeeId(employeeId);
    workflow.setStatus("OPEN");

    when(workflowRepository.findByEmployeeId(employeeId)).thenReturn(workflow);
    when(employeeRepository.findById(employeeId)).thenReturn(Optional.empty());

    RuntimeException ex =
        assertThrows(
            RuntimeException.class, () -> service.updateOnboardingForm(employeeId, updated));

    assertTrue(ex.getMessage().contains("Employee not found"));
  }
}
