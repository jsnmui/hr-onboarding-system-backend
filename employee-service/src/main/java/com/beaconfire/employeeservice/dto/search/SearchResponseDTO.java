package com.beaconfire.employeeservice.dto.search;

import com.beaconfire.employeeservice.dto.summary.EmployeeHrSummaryDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SearchResponseDTO {
    private int count;
    private String message;
    private List<EmployeeHrSummaryDTO> employees;
}