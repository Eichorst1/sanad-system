package domain;

import java.time.LocalDateTime;

public class AuditRecord {
    private String auditID;
    private String actor;
    private String action;
    private LocalDateTime timestamp;
    private String details;

    public String getAuditID() {
        return auditID;
    }

    public String getActor() {
        return actor;
    }

    public String getAction() {
        return action;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}
