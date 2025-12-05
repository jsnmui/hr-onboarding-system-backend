package com.beaconfire.employeeservice.dto.visa;

import lombok.Builder;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
@Builder
public class VisaStatusPatchBasicDto {
    private String visaType;
    private LocalDate startDate;
    private LocalDate endDate;
}
