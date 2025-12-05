package com.beaconfire.housingservice.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LandlordDto {
  private Integer id;
  private String name;
  private String phone;
  private String email;
}
