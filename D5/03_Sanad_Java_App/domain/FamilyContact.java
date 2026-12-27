package domain;

public class FamilyContact extends Person {
    private String familyID;
    private String relation;
    private int callOrder;
    private String timeZone;

    public String getFamilyID() {
        return familyID;
    }

    public int getCallOrder() {
        return callOrder;
    }

    public String getTimeZone() {
        return timeZone;
    }
}
