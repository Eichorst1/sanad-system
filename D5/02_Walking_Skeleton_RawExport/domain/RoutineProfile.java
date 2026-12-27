package domain;

import java.time.LocalDateTime;
import java.util.List;
import java.time.LocalTime;

public class RoutineProfile {

	private String profileID;

	private int inactivityThresholdMinutes;

	private LocalDateTime updatedAt;

	private List<LocalTime> reminderTimes;

	private List<LocalTime> mealTimes;

	private LocalTime wakeUpTime;

	public void updateSchedule(LocalTime wakeUpTime, List<LocalTime> mealTimes, List<LocalTime> reminderTimes, int threshold) {

	}

}
