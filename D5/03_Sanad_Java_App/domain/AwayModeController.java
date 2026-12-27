package domain;

import java.time.LocalDateTime;
import dataaccess.MemberDAO;
import dataaccess.MonitoringPauseDAO;

public class AwayModeController {
    private MemberDAO memberDAO;
    private MonitoringPauseDAO monitoringPauseDAO;

    public MonitoringPause enableAwayMode(String memberID, String startedBy, LocalDateTime endTime) {
        return null;
    }
}
