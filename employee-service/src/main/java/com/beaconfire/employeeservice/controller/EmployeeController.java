package com.beaconfire.employeeservice.controller;

import com.beaconfire.employeeservice.dto.search.SearchResponseDTO;
import com.beaconfire.employeeservice.dto.summary.EmployeeHrSummaryDTO;
import com.beaconfire.employeeservice.dto.summary.EmployeePageResponseDTO;
import com.beaconfire.employeeservice.dto.summary.EmployeeSummaryPageDTO;
import com.beaconfire.employeeservice.entity.Employee;
import com.beaconfire.employeeservice.mapper.EmployeeDtoMapper;
import com.beaconfire.employeeservice.repository.EmployeeRepository;
import com.beaconfire.employeeservice.service.EmployeeService;
import com.beaconfire.employeeservice.service.VisaService;
import org.apache.maven.wagon.authorization.AuthorizationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("employee")
public class EmployeeController {
    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private EmployeeDtoMapper mapper;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private VisaService visaService;

    @GetMapping("/{userId}")
    @PreAuthorize("hasAnyAuthority('EMPLOYEE', 'HR')")
    public ResponseEntity<?> getEmployee(
            @PathVariable Integer userId,
            Authentication authentication) throws AuthorizationException {

        Employee emp = employeeService.getEmployeeByUserId(userId);

        boolean isHr = authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("HR"));

        if (isHr) {
            return ResponseEntity.ok(mapper.toHrDto(emp));
        } else {
            if (Integer.parseInt(authentication.getName()) != userId) {
              return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            return ResponseEntity.ok(mapper.toEmployeeDto(emp));
        }
    }


    @PatchMapping("/{userId}")
    @PreAuthorize("hasAnyAuthority('EMPLOYEE', 'HR')")
    public ResponseEntity<Map<String, Object>> patchEmployee(
            @PathVariable Integer userId,
            @RequestBody Map<String, Object> updates) {

        Employee updatedEmployee = employeeService.patchEmployee(userId, updates);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Employee updated successfully");
        response.put("employee", updatedEmployee);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    @PreAuthorize("hasAuthority('HR')")
    public ResponseEntity<SearchResponseDTO> searchEmployees(
            @RequestParam("query") String query) {

        List<Employee> matches = employeeService.searchEmployeesByName(query);

        int count = matches.size();

        String message;
        if (count == 0) {
            message = "No employee found for query: " + query;
        } else if (count == 1) {
            message = "One employee found";
        } else {
            message = count + " employees found";
        }

    List<EmployeeHrSummaryDTO> dtos =
        matches.stream()
            .map(
                e ->
                    new EmployeeHrSummaryDTO(
                            e.getUserId(),
                            e.getFirstName() + " " + e.getLastName(),
                            e.getSsn(),
                            e.getStartDate() != null ? e.getStartDate().toString() : null,
                            visaService.findActiveVisa(e.getVisaStatus())
                        ))
            .collect(Collectors.toList());

        SearchResponseDTO response = new SearchResponseDTO(count, message, dtos);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/housing")
    @PreAuthorize("hasAnyAuthority('HR')")
    public ResponseEntity<EmployeePageResponseDTO> getEmployees(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("userId").ascending());
        Page<Employee> employeePage = employeeRepository.findAll(pageable);

        List<EmployeeSummaryPageDTO> dtos = employeePage.getContent()
                .stream()
                .map(e -> new EmployeeSummaryPageDTO(
                        e.getUserId(),
                        (e.getPreferredName() != null && !e.getPreferredName().isEmpty())
                                ? e.getPreferredName() : e.getFirstName(),
                        e.getLastName(),
                        e.getEmail(),
                        e.getCellPhone()
                ))
                .collect(Collectors.toList());

        EmployeePageResponseDTO response = new EmployeePageResponseDTO(
                dtos,
                employeePage.getNumber() + 1, // human-readable index
                employeePage.getTotalPages(),
                employeePage.getTotalElements()
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/all")
    @PreAuthorize("hasAuthority('HR')")
    public ResponseEntity<EmployeePageResponseDTO<EmployeeHrSummaryDTO>> getEmployeesForHr(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("userId").ascending());
        Page<Employee> employeePage = employeeRepository.findAll(pageable);

        List<EmployeeHrSummaryDTO> dtos = employeePage.getContent()
                .stream()
                .map(e -> new EmployeeHrSummaryDTO(
                        e.getUserId(),
                        e.getFirstName() + " " + e.getLastName(),
                        e.getSsn(),
                        e.getStartDate() != null ? e.getStartDate().toString() : null,
                        visaService.findActiveVisa(e.getVisaStatus())
                ))
                .collect(Collectors.toList());

        EmployeePageResponseDTO<EmployeeHrSummaryDTO> response = new EmployeePageResponseDTO<>(
                dtos,
                employeePage.getNumber() + 1,
                employeePage.getTotalPages(),
                employeePage.getTotalElements()
        );

        return ResponseEntity.ok(response);
    }


}
