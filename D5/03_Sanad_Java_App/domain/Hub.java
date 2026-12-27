package domain;

public class Hub {
    private String serialNumber;
    private int batteryLevel;
    private String powerStatus;
    private String connectionStatus;

    public boolean isOnline() {
        return false;
    }
}
