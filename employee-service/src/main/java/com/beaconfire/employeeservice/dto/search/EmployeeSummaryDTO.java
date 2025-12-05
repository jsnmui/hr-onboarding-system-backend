package com.beaconfire.employeeservice.dto.search;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeSummaryDTO {
    private Integer userId;
    private String firstName;
    private String lastName;
    private String preferredName;
    private String email;
    private String phone;
}
