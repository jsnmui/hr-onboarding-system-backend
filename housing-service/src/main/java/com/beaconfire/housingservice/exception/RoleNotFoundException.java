package com.beaconfire.housingservice.exception;

import lombok.NoArgsConstructor;

@NoArgsConstructor
public class RoleNotFoundException extends RuntimeException {
  public RoleNotFoundException(String message) {
    super(message);
  }
}
