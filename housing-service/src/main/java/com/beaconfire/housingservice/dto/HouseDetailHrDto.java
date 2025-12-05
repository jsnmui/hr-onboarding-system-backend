package com.beaconfire.housingservice.dto;

import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HouseDetailHrDto {
  private Integer id;
  private String address;
  private Integer numberOfEmployees;
  private LandlordDto landlord;
  private List<EmployeeHrInfo> employees;

  @Data
  public static class LandlordDto {
    private String name;
    private String phone;
    private String email;
  }

  @Data
  @AllArgsConstructor
  public static class EmployeeHrInfo {
    private Integer id;
    private String name;
    private String phone;
    private String email;
  }
}
