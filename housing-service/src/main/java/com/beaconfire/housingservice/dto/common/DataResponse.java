package com.beaconfire.housingservice.dto.common;

import com.beaconfire.housingservice.response.ServiceResponse;
import lombok.*;

@Data
@Builder
public class DataResponse {
  private Integer statusCode;
  private ServiceResponse serviceStatus;
}
