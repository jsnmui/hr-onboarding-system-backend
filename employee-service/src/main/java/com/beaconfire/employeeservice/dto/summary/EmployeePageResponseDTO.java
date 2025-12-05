package com.beaconfire.employeeservice.dto.summary;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmployeePageResponseDTO<T> {
    private List<T> employees;
    private int currentPage;
    private int totalPages;
    private long totalEmployees;
}
