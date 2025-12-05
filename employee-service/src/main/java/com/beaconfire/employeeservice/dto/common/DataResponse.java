package com.beaconfire.employeeservice.dto.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class DataResponse {
    private String message;
    private Object data;
}
