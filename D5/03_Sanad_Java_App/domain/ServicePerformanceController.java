package domain;

import java.time.LocalDate;
import dataaccess.AlertDAO;
import dataaccess.VisitDAO;
import dataaccess.VisitRatingDAO;
import dataaccess.WellbeingReportDAO;

public class ServicePerformanceController {
    private AlertDAO alertDAO;
    private VisitDAO visitDAO;
    private VisitRatingDAO visitRatingDAO;
    private WellbeingReportDAO wellbeingReportDAO;

    public String getServicePerformance(LocalDate startDate, LocalDate endDate, String memberID) {
        return null;
    }
}
