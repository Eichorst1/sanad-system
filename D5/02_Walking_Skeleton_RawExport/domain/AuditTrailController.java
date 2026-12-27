package domain;

import dataaccess.AuditDAO;
import java.util.List;
import java.time.LocalDateTime;

public class AuditTrailController {

	private AuditDAO auditDAO;

	public List<AuditRecord> getAuditTrail(String actor, LocalDateTime startDate, LocalDateTime endDate) {
		return null;
	}

}
