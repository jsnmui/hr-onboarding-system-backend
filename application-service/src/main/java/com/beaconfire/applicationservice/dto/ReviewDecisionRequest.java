package com.beaconfire.applicationservice.dto;

import lombok.Data;

@Data
public class ReviewDecisionRequest {
    private String status;
    private String comment;
}
