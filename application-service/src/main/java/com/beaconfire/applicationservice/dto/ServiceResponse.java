package com.beaconfire.applicationservice.dto;

import lombok.*;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ServiceResponse {
    private boolean success;
    private String message;
}
