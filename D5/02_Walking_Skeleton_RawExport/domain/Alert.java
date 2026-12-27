package domain;

import java.time.LocalDateTime;

public class Alert {

	private String alertID;

	private String alertType;

	private String speakerResponse;

	private int escalationLevel;

	private String outcome;

	private LocalDateTime alertTime;

	private LocalDateTime resolutionTime;

	public Member getMember() {
		return null;
	}

	public double getResponseTime() {
		return 0;
	}

	public boolean isFalseAlarm() {
		return false;
	}

	public String getOutcome() {
		return null;
	}

	public int getEscalationLevel() {
		return 0;
	}

	public void setEscalationLevel(int level) {

	}

	public void recordFamilyResponse(String familyID, String note) {

	}

	public void markUnansweredCall() {

	}

	public FamilyContact getNextContact() {
		return null;
	}

	public String getEscalationStatus() {
		return null;
	}

	public void linkUrgentVisit(Visit visit) {

	}

	public EscalationStep addStep(int level, String action) {
		return null;
	}

}
