package domain;

import dataaccess.AlertDAO;
import dataaccess.EmergencyDispatchDAO;
import dataaccess.MemberDAO;
import dataaccess.SensorEventDAO;

public class EmergencyController {
    private MemberDAO memberDAO;
    private AlertDAO alertDAO;
    private SensorEventDAO sensorEventDAO;
    private EmergencyDispatchDAO emergencyDispatchDAO;

    public EmergencyDispatch handleHardFall(String memberID, String eventDetails) {
        return null;
    }
}
