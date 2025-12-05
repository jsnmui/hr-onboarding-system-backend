package com.beaconfire.applicationservice.controller;

import com.beaconfire.applicationservice.service.S3RemoteClientService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller for accessing S3 operations from other microservices (e.g., employee-service).
 */
@RestController
@RequestMapping("/remote/document")
public class RemoteS3Controller {

    private final S3RemoteClientService s3RemoteClientService;

    public RemoteS3Controller(S3RemoteClientService s3RemoteClientService) {
        this.s3RemoteClientService = s3RemoteClientService;
    }

    /**
     * Get the preview URL of a file stored in S3, returned by employee-service.
     *
     * @param key the S3 file key
     * @return the preview URL string
     */
    @GetMapping("/preview")
    public ResponseEntity<String> getPreviewUrl(@RequestParam("key") String key) {
        String previewUrl = s3RemoteClientService.getPreviewUrl(key);

        if (previewUrl != null) {
            return ResponseEntity.ok(previewUrl);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Download a file from S3 using employee-service.
     *
     * @param key the S3 file key
     * @return the file as byte[] wrapped in ResponseEntity
     */
    @GetMapping("/download")
    public ResponseEntity<byte[]> downloadFile(@RequestParam("key") String key) {
        return s3RemoteClientService.downloadFile(key);
    }

    /**
     * Delete a file from S3 using employee-service.
     *
     * @param key the S3 file key
     * @return message from employee-service
     */
    @DeleteMapping("/delete")
    public ResponseEntity<String> deleteFile(@RequestParam("key") String key) {
        boolean success = s3RemoteClientService.deleteFile(key);

        if (success) {
            return ResponseEntity.ok("File deleted successfully");
        } else {
            return ResponseEntity.status(500).body("Failed to delete file");
        }
    }

}
