package domain;

import java.time.LocalDate;
import dataaccess.FamilyContactDAO;
import dataaccess.MemberDAO;
import dataaccess.WellbeingReportDAO;

public class WellbeingSummaryController {
    private FamilyContactDAO familyContactDAO;
    private MemberDAO memberDAO;
    private WellbeingReportDAO wellbeingReportDAO;

    public WellbeingReport getDailySummary(String familyID, String memberID, LocalDate date) {
        return null;
    }
}
