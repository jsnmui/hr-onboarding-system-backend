package com.beaconfire.housingservice.dto;

import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FacilityDto {
  private List<Facility> facilities;

  @Data
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Facility {
    private Integer id;
    private String type;
    private Integer quantity;
  }
}
