package com.beaconfire.housingservice.dto;

import java.util.List;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HouseHrDto {
  private Integer id;
  private String address;
  private Integer numberOfEmployees;
  private LandlordDto landlord;

  @Data
  public static class LandlordDto {
    private String name;
    private String phone;
    private String email;
  }
}
