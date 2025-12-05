package com.beaconfire.employeeservice.dto.visa;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ValidWorkAuthDto {
    private Integer userId;
    private String visaId;
    private String visaType;
    private LocalDate expirationDate;
    private Integer daysLeft;
}
