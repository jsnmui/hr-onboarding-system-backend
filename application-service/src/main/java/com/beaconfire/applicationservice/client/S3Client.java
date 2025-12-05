package com.beaconfire.applicationservice.client;

import com.beaconfire.applicationservice.config.FeignAuthInterceptor;
import com.beaconfire.applicationservice.dto.external.ExternalDataResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.http.ResponseEntity;
import java.util.Map;

/**
 * Feign client to communicate with the employee-service's S3 endpoints.
 */
@FeignClient(
        name = "employee-service",
        configuration = FeignAuthInterceptor.class
)
public interface S3Client {

    /**
     * Get the preview URL of a file stored in S3.
     */
    @GetMapping("/employee-service/document/preview")
    ExternalDataResponse getPreviewUrl(@RequestParam("key") String key);

    /**
     * Download a file from S3 using the provided key.
     */
    @GetMapping("/employee-service/document/download")
    ResponseEntity<byte[]> downloadFile(@RequestParam("key") String key);

    /**
     * Delete a file from S3 using the provided key.
     * This method might not be used
     */
    @DeleteMapping("/employee-service/document/delete")
    Map<String, Object> deleteFile(@RequestParam("key") String key);
}
