package com.beaconfire.applicationservice.exception;

public class WorkflowAlreadySubmittedException extends RuntimeException {
    public WorkflowAlreadySubmittedException(Integer applicationId, String currentStatus) {
        super("Application [" + applicationId + "] is already " + currentStatus + ". You cannot resubmit.");
    }
}
