package domain;

import java.time.LocalDateTime;

public class SensorEvent {
    private String eventID;
    private String eventType;
    private LocalDateTime eventTime;
    private String eventDetails;

    public String getEventType() {
        return eventType;
    }

    public LocalDateTime getEventTime() {
        return eventTime;
    }
}
