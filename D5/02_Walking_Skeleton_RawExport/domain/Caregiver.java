package domain;

import java.util.List;
import java.time.LocalDate;

public class Caregiver extends Person {

	private String caregiverID;

	private List<String> skills;

	private List<String> languages;

	private String district;

	private String availabilityStatus;

	private double dailyVerifiedHours;

	public static final int MAX_DAILY_HOURS = 10;

	private LocalDate backgroundCheckExpiryDate;

	public String getCaregiverID() {
		return null;
	}

	public boolean hasSkill(String serviceType) {
		return false;
	}

	public boolean speaksLanguage(String language) {
		return false;
	}

	public void setAssignedVisits(List<Visit> visits) {

	}

	public double calculateDailyHours(LocalDate visitDate) {
		return 0;
	}

	public boolean wouldExceedDailyLimit(Visit visit) {
		return false;
	}

	public void addAssignedVisit(Visit visit) {

	}

	public void addVerifiedHours(double hours) {

	}

	public boolean canTake(LocalDate date, double hours) {
		return false;
	}

	public double getWorkHours(LocalDate date) {
		return 0;
	}

	public void setAvailabilityStatus(String status) {

	}

}
