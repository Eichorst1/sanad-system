package domain;

import java.time.LocalDateTime;

public class EmergencyDispatch {
    private String dispatchID;
    private LocalDateTime dispatchTime;
    private int serviceNumber;
    private String dispatchStatus;
    private String outcome;

    public void recordOutcome(String status, String outcome) {
        this.dispatchStatus = status;
        this.outcome = outcome;
    }
}
