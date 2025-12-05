package com.beaconfire.housingservice.dto;

import lombok.*;

import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FacilityReportDetailDto {
  private String title;
  private String description;
  private String status;
  private String createdBy;
  private Date reportDate;
  private List<CommentDto> comments;

  @Data
  public static class CommentDto {
    private Integer id;
    private String description;
    private String createdBy;
    private Date commentDate;
  }
}
