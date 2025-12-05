package com.beaconfire.housingservice.request;

import lombok.*;

import javax.validation.constraints.NotBlank;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReportRequest {
  @NotBlank(message = "Title must not be blank")
  private String title;

  @NotBlank(message = "Description must not be blank")
  private String description;
}
