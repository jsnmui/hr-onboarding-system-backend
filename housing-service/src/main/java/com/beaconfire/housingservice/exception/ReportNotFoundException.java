package com.beaconfire.housingservice.exception;

public class ReportNotFoundException extends RuntimeException {
  public ReportNotFoundException(Integer id) {
    super("Could not find report with id " + id);
  }
}
