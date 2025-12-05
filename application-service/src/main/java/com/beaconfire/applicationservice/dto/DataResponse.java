package com.beaconfire.applicationservice.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DataResponse {
    private Integer statusCode;
    private ServiceResponse serviceStatus;
}
