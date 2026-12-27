package domain;

import java.util.ArrayList;
import java.util.List;
import dataaccess.CaregiverDAO;
import dataaccess.MemberDAO;
import dataaccess.VisitDAO;

public class VisitAssignmentController {
    private final VisitDAO visitDAO = new VisitDAO();
    private final CaregiverDAO caregiverDAO = new CaregiverDAO();
    private final MemberDAO memberDAO = new MemberDAO();

    public List<Visit> getVisitsAwaitingAssignment() {
        List<Visit> visits = visitDAO.findUnassignedVisits();
        for (Visit v : visits) {
            if (v.getMember() == null) {
                v.setMember(memberDAO.findMemberByVisitID(v.getVisitID()));
            }
        }
        return visits;
    }

    public List<Caregiver> findEligibleCaregivers(String visitID) {
        Visit visit = visitDAO.findVisit(visitID);
        if (visit == null) return new ArrayList<>();
        if (visit.getMember() == null) {
            visit.setMember(memberDAO.findMemberByVisitID(visitID));
        }

        List<Caregiver> allCaregivers = caregiverDAO.findAllCaregivers();
        List<Caregiver> eligible = new ArrayList<>();
        for (Caregiver cg : allCaregivers) {
            if (visit.matchesVisit(cg)) {
                List<Visit> assigned = visitDAO.findVisitsByCaregiverAndDate(cg.getCaregiverID(), visit.getVisitDate());
                cg.setAssignedVisits(assigned);
                eligible.add(cg);
            }
        }
        return eligible;
    }

    public boolean assignCaregiver(String visitID, String caregiverID) {
        Visit visit = visitDAO.findVisit(visitID);
        Caregiver cg = caregiverDAO.findCaregiver(caregiverID);
        if (visit == null || cg == null) return false;

        List<Visit> assigned = visitDAO.findVisitsByCaregiverAndDate(cg.getCaregiverID(), visit.getVisitDate());
        cg.setAssignedVisits(assigned);

        if (cg.wouldExceedDailyLimit(visit)) {
            return false;
        }

        if (!visit.assignCaregiver(cg)) {
            return false;
        }
        cg.addAssignedVisit(visit);
        visitDAO.updateAssignment(visit);
        caregiverDAO.saveCaregiver(cg);
        return true;
    }

    public Visit getVisitDetails(String visitID) {
        return visitDAO.findVisit(visitID);
    }
}