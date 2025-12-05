package com.beaconfire.employeeservice.dto.visa;

import lombok.Builder;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
@Builder
public class VisaStatusInitDto {
    @NotNull(message = "User ID cannot be null")
    private Integer userId;
    @NotEmpty(message = "Visa Type cannot be empty")
    private String visaType;
    @NotNull(message = "Start Date cannot be null")
    private LocalDate startDate;
    @NotNull(message = "End Date cannot be null")
    private LocalDate endDate;
}
