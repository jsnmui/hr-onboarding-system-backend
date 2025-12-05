package com.beaconfire.applicationservice.controller;

import com.beaconfire.applicationservice.dto.*;
import com.beaconfire.applicationservice.entity.mongo.Employee;
import com.beaconfire.applicationservice.service.ApplicationWorkflowService;
import com.beaconfire.applicationservice.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import com.beaconfire.applicationservice.security.AuthUtil;

import java.util.List;

@RestController
@RequestMapping("/application")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationWorkflowService applicationWorkflowService;

    @Autowired
    private EmailService emailService; // Inject EmailService
    // Called after login to initialize onboarding flow
    @GetMapping("/status/{userId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApplicationStatusResponse> getApplicationStatus(
            @PathVariable Integer userId,
            Authentication authentication) {

        return ResponseEntity.ok(
                applicationWorkflowService.getApplicationStatusForUser(userId, authentication));
    }

    // Called to load full onboarding form by employeeId
    // Return: { employeeId, status, employee: {...} }
    @GetMapping("/{employeeId}")
    @PreAuthorize("hasAnyAuthority('EMPLOYEE', 'HR')")
    public ResponseEntity<OnboardingFormResponse> getOnboardingForm(
            @PathVariable String employeeId,
            Authentication authentication) {

        AuthUtil.assertOwnsEmployeeId(employeeId, authentication,
                applicationWorkflowService::getUserIdByEmployeeId);

        OnboardingFormResponse response =
                applicationWorkflowService.getOnboardingFormWithStatus(employeeId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{employeeId}")
    @PreAuthorize("hasAuthority('EMPLOYEE')")
    public ResponseEntity<FormUpdateResponse> updateOnboardingForm(
            @PathVariable String employeeId,
            @RequestBody EmployeeSubmitRequest request,
            Authentication authentication) {

        AuthUtil.assertOwnsEmployeeId(employeeId, authentication,
                applicationWorkflowService::getUserIdByEmployeeId);

        Employee employee = new Employee();
        BeanUtils.copyProperties(request, employee);
        employee.setId(employeeId);

        FormUpdateResponse response =
                applicationWorkflowService.updateOnboardingForm(employeeId, employee);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{employeeId}/submit")
    @PreAuthorize("hasAuthority('EMPLOYEE')")
    public ResponseEntity<FormUpdateResponse> submitOnboardingForm(
            @PathVariable String employeeId,
            @RequestBody EmployeeSubmitRequest request,
            Authentication authentication) {

        // Step 1: Ensure employee is only submitting their own form
        AuthUtil.assertOwnsEmployeeId(employeeId, authentication,
                applicationWorkflowService::getUserIdByEmployeeId);

        // Step 2: Convert DTO to entity
        Employee employee = new Employee();
        BeanUtils.copyProperties(request, employee);
        employee.setId(employeeId); // Ensure the ID is preserved

        // Step 3: Submit via service
        FormUpdateResponse response = applicationWorkflowService
                .submitOnboardingApplication(employeeId, employee);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{userId}/digital-documents")
    @PreAuthorize("hasAnyAuthority('EMPLOYEE', 'HR')")
    public ResponseEntity<List<DigitalDocumentDto>> getAllSharedDocuments(
            @PathVariable Integer userId,
            Authentication authentication) {

        AuthUtil.assertEmployeeSelfAccess(userId.toString(), authentication);

        List<DigitalDocumentDto> result = applicationWorkflowService.getAllDigitalDocuments();
        return ResponseEntity.ok(result);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('HR')")
    public ResponseEntity<List<ApplicationSummaryResponse>> getApplicationsByStatus(
            @RequestParam("status") String status,
            Authentication authentication) {

        // Optional: log who requested
        // String hrName = authentication.getName();

        List<ApplicationSummaryResponse> response =
                applicationWorkflowService.getApplicationsByStatus(status);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/status/{employeeId}")
    @PreAuthorize("hasAuthority('HR')")
    public ResponseEntity<ReviewDecisionResponse> reviewApplicationStatus(
            @PathVariable String employeeId,
            @RequestBody ReviewDecisionRequest request,
            Authentication authentication) {

        // Optional: audit who reviewed the form
        // String hrReviewer = authentication.getName();

        ReviewDecisionResponse response =
                applicationWorkflowService.reviewApplication(employeeId, request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/status/email/{employeeId}")
    @PreAuthorize("hasAuthority('HR')")
    public ResponseEntity<String> sendApplicationStatusEmail(
            @PathVariable String employeeId,
            @RequestBody EmailRequest emailRequest) {

        String subject = "Application Status Update";
        String body = String.format("Dear Employee,\n\nYour application status is updated to: %s.\n\nComment: %s\n\nRegards,\nHR Team",
                emailRequest.getStatus(),
                emailRequest.getComment());

        emailService.sendEmail(emailRequest.getEmail(), subject, body);

        return ResponseEntity.ok("Email sent successfully to " + emailRequest.getEmail());
    }


}
