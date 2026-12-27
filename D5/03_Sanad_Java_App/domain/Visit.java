package domain;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Random;

public class Visit {
    private String visitID;
    private String visitType;
    private LocalDate visitDate;
    private LocalTime scheduledTime;
    private LocalTime scheduledEndTime;
    private String serviceType;
    private String status;
    private String checkInCode;
    private String checkOutCode;
    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime;
    private double verifiedHours;
    private String visitNote;
    private boolean payrollFinalized;
    public static final int MAX_NOTE_LENGTH = 500;

    private Member member;
    private Caregiver assignedCaregiver;

    public String getVisitID() { return visitID; }
    public void setVisitID(String visitID) { this.visitID = visitID; }
    public String getVisitType() { return visitType; }
    public void setVisitType(String visitType) { this.visitType = visitType; }
    public LocalDate getVisitDate() { return visitDate; }
    public void setVisitDate(LocalDate visitDate) { this.visitDate = visitDate; }
    public LocalTime getScheduledTime() { return scheduledTime; }
    public void setScheduledTime(LocalTime scheduledTime) { this.scheduledTime = scheduledTime; }
    public LocalTime getScheduledEndTime() { return scheduledEndTime; }
    public void setScheduledEndTime(LocalTime scheduledEndTime) { this.scheduledEndTime = scheduledEndTime; }
    public String getServiceType() { return serviceType; }
    public void setServiceType(String serviceType) { this.serviceType = serviceType; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCheckInCode() { return checkInCode; }
    public void setCheckInCode(String checkInCode) { this.checkInCode = checkInCode; }
    public String getCheckOutCode() { return checkOutCode; }
    public void setCheckOutCode(String checkOutCode) { this.checkOutCode = checkOutCode; }
    public LocalDateTime getCheckInTime() { return checkInTime; }
    public void setCheckInTime(LocalDateTime checkInTime) { this.checkInTime = checkInTime; }
    public LocalDateTime getCheckOutTime() { return checkOutTime; }
    public void setCheckOutTime(LocalDateTime checkOutTime) { this.checkOutTime = checkOutTime; }
    public double getVerifiedHours() { return verifiedHours; }
    public void setVerifiedHours(double verifiedHours) { this.verifiedHours = verifiedHours; }
    public String getVisitNote() { return visitNote; }
    public void setVisitNote(String visitNote) { this.visitNote = visitNote; }
    public boolean isPayrollFinalized() { return payrollFinalized; }
    public void setPayrollFinalized(boolean payrollFinalized) { this.payrollFinalized = payrollFinalized; }

    public Member getMember() { return member; }
    public void setMember(Member member) { this.member = member; }
    public Caregiver getAssignedCaregiver() { return assignedCaregiver; }
    public void setAssignedCaregiver(Caregiver caregiver) { this.assignedCaregiver = caregiver; }

    public String getMemberName() {
        return member != null ? member.getName() : "";
    }

    public String getCaregiverName() {
        return assignedCaregiver != null ? assignedCaregiver.getName() : "";
    }

    public String getRequiredDistrict() {
        return member != null ? member.getDistrict() : "";
    }

    public String getRequiredLanguage() {
        return member != null ? member.getSpeakerLanguage() : "";
    }

    public boolean isUnassigned() {
        return "UNASSIGNED".equalsIgnoreCase(status) || assignedCaregiver == null;
    }

    public boolean isAssignedTo(String caregiverID) {
        return assignedCaregiver != null && caregiverID != null
            && caregiverID.equals(assignedCaregiver.getCaregiverID());
    }

    public boolean isValidCheckOutCode(String code) {
        return checkOutCode != null && code != null && checkOutCode.equals(code.trim());
    }

    public boolean matchesVisit(Caregiver caregiver) {
        if (caregiver == null || member == null) return false;
        if (!"AVAILABLE".equalsIgnoreCase(caregiver.getAvailabilityStatus())) return false;
        if (!caregiver.getDistrict().equalsIgnoreCase(getRequiredDistrict())) return false;
        if (!caregiver.hasSkill(serviceType)) return false;
        return caregiver.speaksLanguage(getRequiredLanguage());
    }

    public double calculateCountedHours() {
        if (verifiedHours > 0.0) return verifiedHours;
        return calculateDurationHours();
    }

    public double calculateDurationHours() {
        if (scheduledTime == null || scheduledEndTime == null) return 0.0;
        long mins = Duration.between(scheduledTime, scheduledEndTime).toMinutes();
        return Math.max(0.0, mins / 60.0);
    }

    public void generateCodes() {
        Random rnd = new Random();
        this.checkInCode = String.format("%06d", rnd.nextInt(900000) + 100000);
        this.checkOutCode = String.format("%06d", rnd.nextInt(900000) + 100000);
    }

    public boolean assignCaregiver(Caregiver caregiver) {
        if (!isUnassigned() || caregiver == null) return false;
        this.assignedCaregiver = caregiver;
        this.status = "ASSIGNED";
        generateCodes();
        return true;
    }

    public boolean canCheckOut(String caregiverID, String code) {
        return "IN_PROGRESS".equalsIgnoreCase(status)
            && isAssignedTo(caregiverID)
            && isValidCheckOutCode(code);
    }

    public double completeCheckOut(LocalDateTime checkOutTime) {
        this.checkOutTime = checkOutTime;
        this.verifiedHours = calculateVerifiedHours();
        this.status = "COMPLETED";
        return this.verifiedHours;
    }

    public double calculateVerifiedHours() {
        if (checkInTime != null && checkOutTime != null) {
            long mins = Duration.between(checkInTime, checkOutTime).toMinutes();
            double hrs = Math.round((mins / 60.0) * 10.0) / 10.0;
            return Math.max(0.5, hrs);
        }
        return calculateDurationHours();
    }

    public boolean submitNote(String caregiverID, String noteText) {
        if (!isAssignedTo(caregiverID) || noteText == null || noteText.trim().isEmpty()) return false;
        if (noteText.length() > MAX_NOTE_LENGTH) return false;
        this.visitNote = noteText.trim();
        return true;
    }
}