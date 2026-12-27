package domain;

import dataaccess.MemberDAO;
import dataaccess.MonitoringPauseDAO;
import java.time.LocalDateTime;

public class AwayModeController {

	private MemberDAO memberDAO;

	private MonitoringPauseDAO monitoringPauseDAO;

	public MonitoringPause enableAwayMode(String memberID, String startedBy, LocalDateTime endTime) {
		return null;
	}

}
