package domain;

import java.time.LocalTime;
import java.util.List;
import dataaccess.AuditDAO;
import dataaccess.MemberDAO;
import dataaccess.RoutineProfileDAO;

public class RoutineProfileController {
    private MemberDAO memberDAO;
    private RoutineProfileDAO routineProfileDAO;
    private AuditDAO auditDAO;

    public RoutineProfile getRoutineProfile(String memberID) {
        return null;
    }

    public void updateRoutineProfile(String memberID, LocalTime wakeUpTime, List<LocalTime> mealTimes, List<LocalTime> reminderTimes, int threshold) {
    }
}
