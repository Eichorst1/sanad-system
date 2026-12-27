package dataaccess;

import domain.Visit;
import java.util.List;
import java.time.LocalDate;

public class VisitDAO {

	public Visit findVisit(String visitID) {
		return null;
	}

	public List<Visit> findUnassignedVisits() {
		return null;
	}

	public List<Visit> findAssignedVisits(String caregiverID) {
		return null;
	}

	public List<Visit> findCompletedVisits(LocalDate startDate, LocalDate endDate) {
		return null;
	}

	public void saveVisit(Visit visit) {

	}

}
