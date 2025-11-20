package net.enjoy.springboot.registrationlogin.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public class PoliceAlertRequest {

    @JsonProperty("phoneNumber")
    @NotBlank
    private String phoneNumber; // Police station phone number

    @JsonProperty("message")
    @NotBlank
    private String message; // Alert message content

    private String email; // User email
    private String name; // User name
    private String mobileNo; // User mobile number
    private String latitude; // User's latitude
    private String longitude; // User's longitude

    // Default constructor
    public PoliceAlertRequest() {
    }

    // Constructor
    public PoliceAlertRequest(String phoneNumber, String message, String email, String name, String mobileNo, String latitude, String longitude) {
        this.phoneNumber = phoneNumber;
        this.message = message;
        this.email = email;
        this.name = name;
        this.mobileNo = mobileNo;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    // Getters and Setters
    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMobileNo() {
        return mobileNo;
    }

    public void setMobileNo(String mobileNo) {
        this.mobileNo = mobileNo;
    }

    public String getLatitude() {
        return latitude;
    }

    public void setLatitude(String latitude) {
        this.latitude = latitude;
    }

    public String getLongitude() {
        return longitude;
    }

    public void setLongitude(String longitude) {
        this.longitude = longitude;
    }
}