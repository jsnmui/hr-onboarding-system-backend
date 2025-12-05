package com.beaconfire.housingservice.dto;

import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HouseDetailDto {
  private String address;
  private List<EmployeeInfo> employees;

  @Data
  public static class EmployeeInfo {
    private String name;
    private String phone;
  }
}
