package net.enjoy.springboot.registrationlogin.dto;

public class CallRequest {
    private String toNumber;
    private String emergencyType;

    public CallRequest() {}

    public CallRequest(String toNumber, String emergencyType) {
        this.toNumber = toNumber;
        this.emergencyType = emergencyType;
    }

    public String getToNumber() {
        return toNumber;
    }

    public void setToNumber(String toNumber) {
        this.toNumber = toNumber;
    }

    public String getEmergencyType() {
        return emergencyType;
    }

    public void setEmergencyType(String emergencyType) {
        this.emergencyType = emergencyType;
    }
}