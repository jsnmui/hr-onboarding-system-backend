package com.beaconfire.applicationservice.exception;
import lombok.NoArgsConstructor;

@NoArgsConstructor
public class UserNotLoggedInException extends RuntimeException {
    public UserNotLoggedInException(String message) {
        super(message);
    }
}
