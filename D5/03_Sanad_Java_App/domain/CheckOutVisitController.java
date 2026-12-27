package domain;

import java.time.LocalDateTime;
import java.util.List;
import dataaccess.CaregiverDAO;
import dataaccess.VisitDAO;

public class CheckOutVisitController {
    private final VisitDAO visitDAO = new VisitDAO();
    private final CaregiverDAO caregiverDAO = new CaregiverDAO();

    public List<Visit> getAssignedVisits(String caregiverID) {
        return visitDAO.findAssignedVisits(caregiverID);
    }

    public Visit getVisitDetails(String visitID) {
        return visitDAO.findVisit(visitID);
    }

    public boolean submitCheckOutCode(String caregiverID, String visitID, String code) {
        Visit visit = visitDAO.findVisit(visitID);
        if (visit == null) return false;

        Caregiver cg = caregiverDAO.findCaregiverByVisitID(visitID);
        if (cg == null) return false;
        visit.setAssignedCaregiver(cg);

        if (!visit.canCheckOut(caregiverID, code)) {
            return false;
        }

        double hours = visit.completeCheckOut(LocalDateTime.now());
        cg.addVerifiedHours(hours);
        visitDAO.updateCheckOut(visit);
        caregiverDAO.updateDailyHours(cg);
        return true;
    }
}