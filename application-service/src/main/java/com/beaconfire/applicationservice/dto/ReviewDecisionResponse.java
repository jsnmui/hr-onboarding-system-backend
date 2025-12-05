package com.beaconfire.applicationservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ReviewDecisionResponse {
    private String message;
    private Integer applicationId;
    private String status;
    private String lastModificationDate;
}
