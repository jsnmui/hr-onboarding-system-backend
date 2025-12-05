package com.beaconfire.employeeservice.dto.summary;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeHrSummaryDTO {
    private Integer userId;
    private String fullName;      // First + Last
    private String ssn;           // Full SSN
    private String startDate;     // Format if needed
    private String visaStatus;    // Current visa type or status
}
