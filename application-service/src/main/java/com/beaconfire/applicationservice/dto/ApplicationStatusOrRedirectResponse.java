package com.beaconfire.applicationservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationStatusOrRedirectResponse {
    // Used when HR logs in — frontend should redirect based on this
    private String redirect; // e.g. "HR_HOME"

    // For EMPLOYEE or USER
    private String employeeId;
    private String status; // e.g. OPEN, PENDING, COMPLETED
}