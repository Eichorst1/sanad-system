package domain;

import dataaccess.WellbeingReportDAO;
import dataaccess.AlertDAO;
import dataaccess.VisitDAO;
import dataaccess.VisitRatingDAO;
import java.time.LocalDate;

public class ServicePerformanceController {

	private WellbeingReportDAO wellbeingReportDAO;

	private AlertDAO alertDAO;

	private VisitDAO visitDAO;

	private VisitRatingDAO visitRatingDAO;

	public String getServicePerformance(LocalDate startDate, LocalDate endDate, String memberID) {
		return null;
	}

}
