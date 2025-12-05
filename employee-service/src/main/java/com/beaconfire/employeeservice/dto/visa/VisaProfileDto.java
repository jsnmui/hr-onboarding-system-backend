package com.beaconfire.employeeservice.dto.visa;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class VisaProfileDto {
    private String fullName;
    private ValidWorkAuthDto validWorkAuthDto;
    private WorkAuthDetailDto applyingWorkAuthDto;
    private List<WorkAuthDetailDto> invalidWorkAuthDtos;
}
