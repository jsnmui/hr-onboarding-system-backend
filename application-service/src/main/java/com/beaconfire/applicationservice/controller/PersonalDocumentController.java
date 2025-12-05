package com.beaconfire.applicationservice.controller;

import com.beaconfire.applicationservice.dto.PersonalDocumentUploadResponse;
import com.beaconfire.applicationservice.security.AuthUtil;
import com.beaconfire.applicationservice.service.ApplicationWorkflowService;
import com.beaconfire.applicationservice.service.S3Service;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/application/{employeeId}/documents")
@RequiredArgsConstructor
public class PersonalDocumentController {

    private final S3Service s3Service;
    private final ApplicationWorkflowService applicationWorkflowService;

    @PostMapping("/upload")
    @PreAuthorize("hasAuthority('EMPLOYEE')")
    public ResponseEntity<PersonalDocumentUploadResponse> uploadPersonalDocument(
            @PathVariable String employeeId,
            @RequestParam("file") MultipartFile file,
            @RequestParam("title") String title,
            @RequestParam(value = "comment", required = false) String comment,
            Authentication authentication) {

        // Step 1: Ensure employee
        AuthUtil.assertOwnsEmployeeId(employeeId, authentication,
                applicationWorkflowService::getUserIdByEmployeeId);

        // Step 2: upload
        try {
            PersonalDocumentUploadResponse response = s3Service.uploadPersonalDocumentToEmployee(
                    employeeId, file, title, comment);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new PersonalDocumentUploadResponse("Upload failed: " + e.getMessage(), employeeId, null));
        }
    }
}
