package domain;

import java.time.LocalDate;

public class WellbeingReport {
    private String reportID;
    private String reportType;
    private LocalDate reportDate;
    private String summaryStatus;
    private String sleepIndicator;
    private String activityIndicator;
    private String mealIndicator;
    private String activityTrend;

    public String getSummaryStatus() {
        return summaryStatus;
    }

    public String getActivityTrend() {
        return activityTrend;
    }
}
