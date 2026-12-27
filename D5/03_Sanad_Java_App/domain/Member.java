package domain;

import java.time.LocalDateTime;
import java.util.List;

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

    public String getMemberID() { return memberID; }
    public void setMemberID(String memberID) { this.memberID = memberID; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }
    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getHealthContact() { return healthContact; }
    public void setHealthContact(String healthContact) { this.healthContact = healthContact; }
    public String getMonitoringStatus() { return monitoringStatus; }
    public void setMonitoringStatus(String monitoringStatus) { this.monitoringStatus = monitoringStatus; }
    public String getSpeakerLanguage() { return speakerLanguage; }
    public void setSpeakerLanguage(String speakerLanguage) { this.speakerLanguage = speakerLanguage; }

    public String getMatchingCriteria() {
        return district + " | " + speakerLanguage;
    }

    public boolean isMonitoringActive() {
        return "ACTIVE".equalsIgnoreCase(monitoringStatus);
    }

    public MonitoringPause enableAwayMode(String startedBy, LocalDateTime endTime) {
        MonitoringPause pause = new MonitoringPause();
        this.monitoringStatus = "PAUSED";
        return pause;
    }
}