package com.beaconfire.applicationservice.exception;

public class WorkflowNotFoundException extends RuntimeException {
    public WorkflowNotFoundException(String employeeId) {
        super("No application workflow found for employeeId: " + employeeId);
    }
}
