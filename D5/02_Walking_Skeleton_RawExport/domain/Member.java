package domain;

import java.util.List;
import java.time.LocalDateTime;

public class Member extends Person {

	private String memberID;

	private int age;

	private String address;

	private String street;

	private String district;

	private String city;

	private String healthContact;

	private String monitoringStatus;

	private double voiceSpeed;

	private double voicePitch;

	private String speakerLanguage;

	private List<String> caregiverPreferences;

	public String getMemberID() {
		return null;
	}

	public String getDistrict() {
		return null;
	}

	public String getSpeakerLanguage() {
		return null;
	}

	public String getMatchingCriteria() {
		return null;
	}

	public boolean isMonitoringActive() {
		return false;
	}

	public MonitoringPause enableAwayMode(String startedBy, LocalDateTime endTime) {
		return null;
	}

}
