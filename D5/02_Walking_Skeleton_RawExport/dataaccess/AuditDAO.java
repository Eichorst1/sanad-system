package dataaccess;

import domain.AuditRecord;
import java.util.List;
import java.time.LocalDateTime;

public class AuditDAO {

	public void saveAuditRecord(AuditRecord record) {

	}

	public List<AuditRecord> findAuditRecords(String actor, LocalDateTime startDate, LocalDateTime endDate) {
		return null;
	}

}
