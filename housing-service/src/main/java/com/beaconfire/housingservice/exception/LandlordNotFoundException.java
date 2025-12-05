package com.beaconfire.housingservice.exception;

public class LandlordNotFoundException extends RuntimeException {
  public LandlordNotFoundException(Integer id) {
    super("Could not find landlord with id " + id);
  }
}
