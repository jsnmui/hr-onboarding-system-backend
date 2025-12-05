package com.beaconfire.housingservice.exception;

public class CommentNotFoundException extends RuntimeException {
  public CommentNotFoundException(Integer id) {
    super("Could not find comment with id " + id);
  }
}
