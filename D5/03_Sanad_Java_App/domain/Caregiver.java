package domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Caregiver extends Person {
    private String caregiverID;
    private List<String> skills = new ArrayList<>();
    private List<String> languages = new ArrayList<>();
    private String district;
    private String availabilityStatus;
    private LocalDate backgroundCheckExpiryDate;
    private double dailyVerifiedHours;
    public static final int MAX_DAILY_HOURS = 10;
    private List<Visit> assignedVisits = new ArrayList<>();

    public String getCaregiverID() { return caregiverID; }
    public void setCaregiverID(String caregiverID) { this.caregiverID = caregiverID; }
    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills; }
    public List<String> getLanguages() { return languages; }
    public void setLanguages(List<String> languages) { this.languages = languages; }
    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }
    public String getAvailabilityStatus() { return availabilityStatus; }
    public void setAvailabilityStatus(String status) { this.availabilityStatus = status; }
    public LocalDate getBackgroundCheckExpiryDate() { return backgroundCheckExpiryDate; }
    public void setBackgroundCheckExpiryDate(LocalDate d) { this.backgroundCheckExpiryDate = d; }
    public double getDailyVerifiedHours() { return dailyVerifiedHours; }
    public void setDailyVerifiedHours(double h) { this.dailyVerifiedHours = h; }

    public boolean hasSkill(String serviceType) {
        if (skills == null || serviceType == null) return false;
        for (String s : skills) {
            if (s.trim().equalsIgnoreCase(serviceType.trim())) return true;
        }
        return false;
    }

    public boolean speaksLanguage(String language) {
        if (languages == null || language == null) return false;
        for (String l : languages) {
            if (l.trim().equalsIgnoreCase(language.trim())) return true;
        }
        return false;
    }

    public void setAssignedVisits(List<Visit> visits) {
        this.assignedVisits = visits != null ? visits : new ArrayList<>();
    }

    public double calculateDailyHours(LocalDate visitDate) {
        double total = 0.0;
        if (assignedVisits == null) return total;
        for (Visit v : assignedVisits) {
            if (v.getVisitDate() != null && v.getVisitDate().equals(visitDate)) {
                total += v.calculateCountedHours();
            }
        }
        return total;
    }

    public boolean wouldExceedDailyLimit(Visit visit) {
        if (visit == null || visit.getVisitDate() == null) return true;
        double currentHours = calculateDailyHours(visit.getVisitDate());
        double visitDuration = visit.calculateDurationHours();
        return (currentHours + visitDuration) > MAX_DAILY_HOURS;
    }

    public void addAssignedVisit(Visit visit) {
        if (assignedVisits == null) assignedVisits = new ArrayList<>();
        if (visit != null) assignedVisits.add(visit);
    }

    public void addVerifiedHours(double hours) {
        this.dailyVerifiedHours += hours;
    }

    public boolean canTake(LocalDate date, double hours) {
        return "AVAILABLE".equalsIgnoreCase(availabilityStatus)
            && (calculateDailyHours(date) + hours) <= MAX_DAILY_HOURS;
    }

    public double getWorkHours(LocalDate date) {
        return calculateDailyHours(date);
    }
}