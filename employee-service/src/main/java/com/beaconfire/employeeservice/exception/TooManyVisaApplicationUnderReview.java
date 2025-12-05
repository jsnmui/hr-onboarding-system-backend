package com.beaconfire.employeeservice.exception;

import lombok.Getter;

@Getter
public class TooManyVisaApplicationUnderReview extends RuntimeException{

    public TooManyVisaApplicationUnderReview() {
        super(String.format("You have already under review %d visa application(s), cannot under review more", 1));
    }
}
