package com.beaconfire.housingservice.request;

import lombok.*;

import javax.validation.constraints.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HouseRequest {
  @NotNull(message = "Landlord ID is required")
  private Integer landlordId;

  @NotBlank(message = "Address must not be blank")
  private String address;

  @NotNull(message = "Maximum occupant is required")
  @Min(value = 1, message = "Maximum occupant must be at least 1")
  private Integer maxOccupant;
}
