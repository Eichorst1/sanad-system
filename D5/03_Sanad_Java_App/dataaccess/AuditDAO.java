package dataaccess;

import java.time.LocalDateTime;
import java.util.List;
import domain.AuditRecord;

public class AuditDAO {
    public void saveAuditRecord(AuditRecord record) {
    }

    public List<AuditRecord> findAuditRecords(String actor, LocalDateTime startDate, LocalDateTime endDate) {
        return null;
    }
}
