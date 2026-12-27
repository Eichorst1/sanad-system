package domain;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public class RoutineProfile {
    private String profileID;
    private LocalTime wakeUpTime;
    private List<LocalTime> mealTimes;
    private List<LocalTime> reminderTimes;
    private int inactivityThresholdMinutes;
    private LocalDateTime updatedAt;

    public void updateSchedule(LocalTime wakeUpTime, List<LocalTime> mealTimes, List<LocalTime> reminderTimes, int threshold) {
    }
}
