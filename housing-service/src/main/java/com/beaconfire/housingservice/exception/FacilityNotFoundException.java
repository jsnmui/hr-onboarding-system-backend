package com.beaconfire.housingservice.exception;

public class FacilityNotFoundException extends RuntimeException {
  public FacilityNotFoundException(Integer id) {
    super("Could not find facility with report id " + id);
  }
}
