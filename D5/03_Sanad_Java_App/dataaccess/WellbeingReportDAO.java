package dataaccess;

import java.time.LocalDate;
import java.util.List;
import domain.WellbeingReport;

public class WellbeingReportDAO {
    public List<WellbeingReport> findReports(String memberID, int months) {
        return null;
    }

    public List<WellbeingReport> findReportsByPeriod(LocalDate startDate, LocalDate endDate) {
        return null;
    }
}
