package net.enjoy.springboot.registrationlogin.dto;

public class UserDetailsDTO {
   private String name;
   private String mobileNo;
   private Double latitude;
   private Double longitude;

   // Getters and setters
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

   public Double getLatitude() {
      return latitude;
   }

   public void setLatitude(Double latitude) {
      this.latitude = latitude;
   }

   public Double getLongitude() {
      return longitude;
   }

   public void setLongitude(Double longitude) {
      this.longitude = longitude;
   }
}