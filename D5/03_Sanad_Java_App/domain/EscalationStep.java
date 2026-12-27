package domain;

import java.time.LocalDateTime;

public class EscalationStep {
    private int stepNo;
    private int stepLevel;
    private LocalDateTime stepTime;
    private String action;
    private String result;
    private String note;

    public void setResult(String result) {
        this.result = result;
    }

    public FamilyContact getContactAfter(int callOrder) {
        return null;
    }
}
