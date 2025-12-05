package com.beaconfire.employeeservice.exception;

import lombok.Getter;

@Getter
public class TooManyVisaApplicationApproved extends RuntimeException{
    public TooManyVisaApplicationApproved() {
        super(String.format("You have already approved %d visa application(s), cannot approve more", 1));
    }
}
