package com.beaconfire.housingservice.request;

import lombok.*;

import javax.validation.constraints.NotBlank;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommentRequest {
  @NotBlank(message = "Comment must not be blank")
  private String comment;
}
