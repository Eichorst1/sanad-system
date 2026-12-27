package domain;

import dataaccess.VisitDAO;
import dataaccess.CaregiverDAO;
import dataaccess.MemberDAO;
import java.util.List;

public class VisitAssignmentController {

	private VisitDAO visitDAO;

	private CaregiverDAO caregiverDAO;

	private MemberDAO memberDAO;

	public List<Visit> getVisitsAwaitingAssignment() {
		return null;
	}

	public List<Caregiver> findEligibleCaregivers(String visitID) {
		return null;
	}

	public boolean assignCaregiver(String visitID, String caregiverID) {
		return false;
	}

}
