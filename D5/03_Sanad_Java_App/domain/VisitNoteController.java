package domain;

import dataaccess.CaregiverDAO;
import dataaccess.VisitDAO;

public class VisitNoteController {
    private VisitDAO visitDAO;
    private CaregiverDAO caregiverDAO;

    public boolean submitVisitNote(String caregiverID, String visitID, String noteText) {
        return false;
    }
}
