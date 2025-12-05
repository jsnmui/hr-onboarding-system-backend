package com.beaconfire.applicationservice.dto;

import com.beaconfire.applicationservice.entity.mongo.Employee;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OnboardingFormResponse {
    private String employeeId;
    private String status;
    private Employee employee;
}
