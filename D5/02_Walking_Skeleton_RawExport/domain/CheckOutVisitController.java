package domain;

import dataaccess.CaregiverDAO;
import dataaccess.VisitDAO;
import java.util.List;

public class CheckOutVisitController {

	private CaregiverDAO caregiverDAO;

	private VisitDAO visitDAO;

	public List<Visit> getAssignedVisits(String caregiverID) {
		return null;
	}

	public boolean submitCheckOutCode(String caregiverID, String visitID, String code) {
		return false;
	}

}
