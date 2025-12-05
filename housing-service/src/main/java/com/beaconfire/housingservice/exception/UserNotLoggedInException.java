package com.beaconfire.housingservice.exception;

import lombok.NoArgsConstructor;

@NoArgsConstructor
public class UserNotLoggedInException extends RuntimeException {
  public UserNotLoggedInException(String message) {
    super(message);
  }
}
