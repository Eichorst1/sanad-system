package view;

import java.time.LocalDateTime;
import java.util.List;
import domain.AuditRecord;
import domain.AuditTrailController;

public class AuditTrailUI {
    private AuditTrailController controller;

    public void requestAuditTrail(String actor, LocalDateTime startDate, LocalDateTime endDate) {
    }

    public void displayAuditTrail(List<AuditRecord> records) {
    }
}
