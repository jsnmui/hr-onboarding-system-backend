package com.beaconfire.applicationservice.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UploadDocumentRequest {
    private MultipartFile file;
    private String employeeId;
    private String title;
    private String description;
    private String type;
}
