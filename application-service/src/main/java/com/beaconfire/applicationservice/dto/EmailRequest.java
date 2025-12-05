package com.beaconfire.applicationservice.dto;
import lombok.Data;

@Data
public class EmailRequest {
    private String email;
    private String comment;
    private String status;
}
