package domain;

import java.time.LocalDateTime;

public class MonitoringPause {
    private String pauseID;
    private String pauseType;
    private String startedBy;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    public boolean isActive() {
        return false;
    }
}
