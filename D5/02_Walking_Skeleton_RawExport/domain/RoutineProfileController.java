package domain;

import dataaccess.RoutineProfileDAO;
import dataaccess.MemberDAO;
import dataaccess.AuditDAO;
import java.time.LocalTime;
import java.util.List;

public class RoutineProfileController {

	private RoutineProfileDAO routineProfileDAO;

	private MemberDAO memberDAO;

	private AuditDAO auditDAO;

	public RoutineProfile getRoutineProfile(String memberID) {
		return null;
	}

	public void updateRoutineProfile(String memberID, LocalTime wakeUpTime, List<LocalTime> mealTimes, List<LocalTime> reminderTimes, int threshold) {

	}

}
