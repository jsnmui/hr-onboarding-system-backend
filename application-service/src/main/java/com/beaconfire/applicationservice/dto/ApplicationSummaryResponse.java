package com.beaconfire.applicationservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ApplicationSummaryResponse {
    private Integer applicationId;
    private String employeeId;
    private String applicationType;
    private String status;
    private String createDate;
    private String lastModificationDate;
}
