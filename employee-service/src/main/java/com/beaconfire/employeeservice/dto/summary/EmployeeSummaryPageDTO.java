package com.beaconfire.employeeservice.dto.summary;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeSummaryPageDTO {
    private Integer userId;
    private String name;       // PreferredName if available, else FirstName
    private String lastName;
    private String email;
    private String phone;
}
