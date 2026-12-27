package domain;

import dataaccess.MemberDAO;
import dataaccess.EmergencyDispatchDAO;
import dataaccess.SensorEventDAO;
import dataaccess.AlertDAO;

public class EmergencyController {

	private MemberDAO memberDAO;

	private EmergencyDispatchDAO emergencyDispatchDAO;

	private SensorEventDAO sensorEventDAO;

	private AlertDAO alertDAO;

	public EmergencyDispatch handleHardFall(String memberID, String eventDetails) {
		return null;
	}

}
