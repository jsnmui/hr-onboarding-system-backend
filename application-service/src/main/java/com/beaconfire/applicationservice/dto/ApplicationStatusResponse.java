package com.beaconfire.applicationservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationStatusResponse {
    private String employeeId;
    private String status;   // OPEN, PENDING, COMPLETED, REJECTED
    private String redirect; // e.g. "HR_HOME", "EMPLOYEE_HOME", or null
}
