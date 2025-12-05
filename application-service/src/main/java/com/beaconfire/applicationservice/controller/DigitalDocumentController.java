package com.beaconfire.applicationservice.controller;

import com.beaconfire.applicationservice.entity.DigitalDocument;
import com.beaconfire.applicationservice.repository.DigitalDocumentRepository;
import com.beaconfire.applicationservice.request.UploadDocumentRequest;
import com.beaconfire.applicationservice.service.S3Service;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/application/digital-documents")
@RequiredArgsConstructor
public class DigitalDocumentController {

    private final DigitalDocumentRepository digitalDocumentRepository;
    private final S3Service s3Service;

    /**
     * GET all digital documents (for HR/admin to manage templates).
     */
    @GetMapping
    @PreAuthorize("hasAnyAuthority('EMPLOYEE', 'HR')")
    public List<DigitalDocument> getAllDocuments() {
        return digitalDocumentRepository.findAll();
    }

    /**
     * POST upload a new digital document (used for global templates, not linked to individual employees).
     */
    @PostMapping("/upload")
    @PreAuthorize("hasAuthority('HR')")
    public ResponseEntity<?> uploadDigitalDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "type", required = false) String type
    ) {
        try {
            // Step 1: Wrap parameters into a request object
            UploadDocumentRequest request = new UploadDocumentRequest();
            request.setFile(file);
            request.setTitle(title);
            request.setDescription(description);
            request.setType(type);

            // Step 2: Upload and save metadata
            DigitalDocument savedDoc = s3Service.uploadAndSaveDocument(request);
            return ResponseEntity.ok(savedDoc);

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Upload failed: " + e.getMessage());
        }
    }
}
