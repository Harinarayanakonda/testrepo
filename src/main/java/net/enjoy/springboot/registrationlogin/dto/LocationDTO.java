package net.enjoy.springboot.registrationlogin.dto;

public class LocationDTO {
    private double latitude;
    private double longitude;
    private String name;
    private String email;
    private String mobileNo;

    // Default constructor
    public LocationDTO() {}

    // Constructor with parameters
    public LocationDTO(double latitude, double longitude, String name, String email, String mobileNo) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.name = name;
        this.email = email;
        this.mobileNo = mobileNo;
    }

    // Getters and Setters
    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMobileNo() {
        return mobileNo;
    }

    public void setMobileNo(String mobileNo) {
        this.mobileNo = mobileNo;
    }

    @Override
    public String toString() {
        return "LocationDTO{" +
                "latitude=" + latitude +
                ", longitude=" + longitude +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", mobileNo='" + mobileNo + '\'' +
                '}';
    }
}
