package com.beaconfire.housingservice.exception;

public class HouseNotFoundException extends RuntimeException {
  public HouseNotFoundException(Integer id) {
    super("Could not find house with id " + id);
  }
}
