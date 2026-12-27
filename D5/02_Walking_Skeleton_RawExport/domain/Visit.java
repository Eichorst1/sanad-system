package domain;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

public class Visit {

	private String visitID;

	private String visitType;

	private String serviceType;

	private String status;

	private String checkInCode;

	private String checkOutCode;

	private double verifiedHours;

	private String visitNote;

	private boolean payrollFinalized;

	public static final int MAX_NOTE_LENGTH = 500;

	private LocalDate visitDate;

	private LocalTime scheduledTime;

	private LocalDateTime checkInTime;

	private LocalDateTime checkOutTime;

	private LocalTime scheduledEndTime;

	public void setMember(Member member) {

	}

	public void setAssignedCaregiver(Caregiver caregiver) {

	}

	public String getMemberName() {
		return null;
	}

	public String getCaregiverName() {
		return null;
	}

	public String getRequiredDistrict() {
		return null;
	}

	public String getRequiredLanguage() {
		return null;
	}

	public String getServiceType() {
		return null;
	}

	public String getStatus() {
		return null;
	}

	public LocalDateTime getCheckOutTime() {
		return null;
	}

	public double getVerifiedHours() {
		return 0;
	}

	public boolean isUnassigned() {
		return false;
	}

	public boolean isAssignedTo(String caregiverID) {
		return false;
	}

	public boolean isValidCheckOutCode(String code) {
		return false;
	}

	public boolean matchesVisit(Caregiver caregiver) {
		return false;
	}

	public double calculateCountedHours() {
		return 0;
	}

	public double calculateDurationHours() {
		return 0;
	}

	public void generateCodes() {

	}

	public boolean assignCaregiver(Caregiver caregiver) {
		return false;
	}

	public boolean canCheckOut(String caregiverID, String code) {
		return false;
	}

	public double completeCheckOut(LocalDateTime checkOutTime) {
		return 0;
	}

	public double calculateVerifiedHours() {
		return 0;
	}

	public boolean submitNote(String caregiverID, String noteText) {
		return false;
	}

}
