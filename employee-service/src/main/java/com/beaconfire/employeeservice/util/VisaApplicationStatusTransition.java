package com.beaconfire.employeeservice.util;

import com.beaconfire.employeeservice.entity.VisaStatus;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;


public class VisaApplicationStatusTransition {

    public enum Action{
        APPROVE_DOC,
        REJECT_DOC,
        UPLOAD_DOC,
        APPROVE_VISA,
        REJECT_VISA,
        REVOKE,
        None
    }

    @Getter
    public static class TransitionKey {
        private final VisaStatus.Status current;
        private final Action action;

        public TransitionKey(VisaStatus.Status current, Action action) {
            this.current = current;
            this.action = action;
        }

        // equals & hashCode

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof TransitionKey)) return false;
            TransitionKey that = (TransitionKey) o;
            return Objects.equals(current, that.current) && action == that.action;
        }

        @Override
        public int hashCode() {
            return Objects.hash(current, action);
        }
    }

    @Getter
    public static class TransitionResult {
        private final VisaStatus.Status nextStatus;
        private final String emailMessage;

        public TransitionResult(VisaStatus.Status nextStatus, String emailMessage) {
            this.nextStatus = nextStatus;
            this.emailMessage = emailMessage;
        }
    }

    private static final Map<TransitionKey, TransitionResult> transitions = new HashMap<>();

    static {
        // for admins
        transitions.put(
                new TransitionKey(VisaStatus.Status.I20_UNDER_REVIEW, Action.APPROVE_DOC),
                new TransitionResult(VisaStatus.Status.RECEIPT_NEEDED, "Your I-20 has been approved. Please upload your OPT Receipt.")
        );

        transitions.put(
                new TransitionKey(VisaStatus.Status.I20_UNDER_REVIEW, Action.REJECT_DOC),
                new TransitionResult(VisaStatus.Status.I20_NEEDED, "Your I-20 has been rejected. Please upload a new I-20.")

        );

        transitions.put(
                new TransitionKey(VisaStatus.Status.RECEIPT_UNDER_REVIEW, Action.APPROVE_DOC),
                new TransitionResult(VisaStatus.Status.EAD_NEEDED, "Your OPT Receipt has been approved. Please upload your EAD.")

        );

        transitions.put(
                new TransitionKey(VisaStatus.Status.RECEIPT_UNDER_REVIEW, Action.REJECT_DOC),
                new TransitionResult(VisaStatus.Status.RECEIPT_NEEDED, "Your OPT Receipt has been rejected. Please upload a new OPT Receipt.")

        );

        transitions.put(
                new TransitionKey(VisaStatus.Status.EAD_UNDER_REVIEW, Action.APPROVE_DOC),
                new TransitionResult(VisaStatus.Status.APPROVED, "Congratulations! Your visa has been approved.")
        );

        transitions.put(
                new TransitionKey(VisaStatus.Status.EAD_UNDER_REVIEW, Action.REJECT_DOC),
                new TransitionResult(VisaStatus.Status.EAD_NEEDED, "Your EAD has been rejected. Please upload a new EAD.")
        );

        transitions.put(
                new TransitionKey(null, Action.APPROVE_VISA),
                new TransitionResult(VisaStatus.Status.APPROVED, "Congratulations! Your visa has been approved.")
        );

        transitions.put(
                new TransitionKey(null, Action.REJECT_VISA),
                new TransitionResult(VisaStatus.Status.REJECTED, "Your visa has been rejected. Please contact the HR team.")
        );
        transitions.put(
                new TransitionKey(null, Action.REVOKE),
                new TransitionResult(VisaStatus.Status.EXPIRED, "Your visa has expired or been revoked. Please contact the HR team.")
        );


        // for users
        transitions.put(
                new TransitionKey(VisaStatus.Status.I20_NEEDED, Action.UPLOAD_DOC),
                new TransitionResult(VisaStatus.Status.I20_UNDER_REVIEW, "You have uploaded your I-20. Please wait while HR reviews your material.")
        );

        transitions.put(
                new TransitionKey(VisaStatus.Status.RECEIPT_NEEDED, Action.UPLOAD_DOC),
                new TransitionResult(VisaStatus.Status.RECEIPT_UNDER_REVIEW, "Your OPT Receipt is under review by HR. We'll notify you once it's approved.")
        );

        transitions.put(
                new TransitionKey(VisaStatus.Status.EAD_NEEDED, Action.UPLOAD_DOC),
                new TransitionResult(VisaStatus.Status.EAD_UNDER_REVIEW, "Your EAD card is being reviewed. We'll get back to you shortly.")
        );
        
        transitions.put(
                new TransitionKey(VisaStatus.Status.I20_NEEDED, Action.None),
                new TransitionResult(VisaStatus.Status.I20_NEEDED, "Please upload your I-20 to proceed.")
        );
        transitions.put(
                new TransitionKey(VisaStatus.Status.RECEIPT_NEEDED, Action.None),
                new TransitionResult(VisaStatus.Status.RECEIPT_NEEDED, "Please upload your OPT Receipt to proceed.")
        );
        transitions.put(
                new TransitionKey(VisaStatus.Status.EAD_NEEDED, Action.None),
                new TransitionResult(VisaStatus.Status.EAD_NEEDED, "Please upload your EAD card to proceed.")
        );
        
    }


    public static TransitionResult getTransitionResult(VisaStatus.Status current, Action action) {
        TransitionKey key = new TransitionKey(current, action);
        TransitionResult result = transitions.get(key);
        if (result == null) {
            throw new IllegalArgumentException("Invalid transition key: " + key);
        }
        return result;
    }
        


}
