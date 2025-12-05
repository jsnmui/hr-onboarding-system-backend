package com.beaconfire.housingservice.dto;

import lombok.*;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FacilityReportHrDto {
  private Integer id;
  private String title;
  private Date createdDate;
  private String status;
}
