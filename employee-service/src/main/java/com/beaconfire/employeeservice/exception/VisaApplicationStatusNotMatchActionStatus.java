package com.beaconfire.employeeservice.exception;

import lombok.Getter;

@Getter
public class VisaApplicationStatusNotMatchActionStatus extends RuntimeException{
    private String visaApplicationStatus;
    private String action;
    public VisaApplicationStatusNotMatchActionStatus(
            String visaApplicationStatus,
            String action,
            String message) {
        super(message + String.format(" (visaApplicationStatus: %s, action: %s)", visaApplicationStatus, action));
        this.visaApplicationStatus = visaApplicationStatus;
        this.action = action;
    }
}
