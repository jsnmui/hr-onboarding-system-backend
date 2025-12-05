package com.beaconfire.applicationservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PersonalDocumentUploadResponse {
    private String message;
    private String employeeId;
    private PersonalDocumentDto document;
}
