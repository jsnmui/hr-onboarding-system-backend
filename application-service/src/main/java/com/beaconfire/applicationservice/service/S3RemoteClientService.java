package com.beaconfire.applicationservice.service;

import com.beaconfire.applicationservice.client.S3Client;
import com.beaconfire.applicationservice.dto.external.ExternalDataResponse;
import org.springframework.stereotype.Service;
import org.springframework.http.ResponseEntity;

import java.util.Map;

/**
 * This service wraps the Feign client calls to employee-service's S3 endpoints.
 * It should be used only for cross-service communication.
 */
@Service
public class S3RemoteClientService {

    private final S3Client s3Client;

    public S3RemoteClientService(S3Client s3Client) {
        this.s3Client = s3Client;
    }

    /**
     * Get preview URL of a document from employee-service using Feign client.
     *
     * @param key the S3 file key
     * @return preview URL as string, or null if unavailable
     */
    public String getPreviewUrl(String key) {
        ExternalDataResponse response = s3Client.getPreviewUrl(key);

        if (response != null && response.getData() != null) {
            return response.getData().toString();
        } else {
            return null;
        }
    }

    /**
     * Download file content as byte stream from S3.
     *
     * @param key S3 object key
     * @return file content
     */
    public ResponseEntity<byte[]> downloadFile(String key) {
        return s3Client.downloadFile(key);
    }

    /**
     * Delete a file from S3 by key, and return success status.
     *
     * @param key S3 object key
     * @return true if deletion was successful, false otherwise
     */
    public boolean deleteFile(String key) {
        Map<String, Object> response = s3Client.deleteFile(key);
        return response != null && "Deleted".equalsIgnoreCase(String.valueOf(response.get("data")));
    }
}
