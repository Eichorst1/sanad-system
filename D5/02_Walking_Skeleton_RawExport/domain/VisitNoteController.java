package domain;

import dataaccess.CaregiverDAO;
import dataaccess.VisitDAO;

public class VisitNoteController {

	private CaregiverDAO caregiverDAO;

	private VisitDAO visitDAO;

	public boolean submitVisitNote(String caregiverID, String visitID, String noteText) {
		return false;
	}

}
