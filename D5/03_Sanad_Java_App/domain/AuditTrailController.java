package domain;

import java.time.LocalDateTime;
import java.util.List;
import dataaccess.AuditDAO;

public class AuditTrailController {
    private AuditDAO auditDAO;

    public List<AuditRecord> getAuditTrail(String actor, LocalDateTime startDate, LocalDateTime endDate) {
        return null;
    }
}
