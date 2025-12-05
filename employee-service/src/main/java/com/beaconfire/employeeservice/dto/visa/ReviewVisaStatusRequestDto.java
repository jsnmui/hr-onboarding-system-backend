package com.beaconfire.employeeservice.dto.visa;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReviewVisaStatusRequestDto {
    @NotNull(message = "User ID cannot be null")
    private Integer userId;
    @NotNull(message = "Visa Status ID cannot be null")
    private String visaStatusId;
    @NotNull(message = "Document ID cannot be null")
    private String docId;

    private String comment;
}
