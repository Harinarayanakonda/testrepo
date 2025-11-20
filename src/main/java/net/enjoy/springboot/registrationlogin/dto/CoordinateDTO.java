package net.enjoy.springboot.registrationlogin.dto;

public class CoordinateDTO {
   private Double latitude;
   private Double longitude;
   private Double accuracy;

   // Getters and setters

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

   public Double getAccuracy() {
      return accuracy;
   }

   public void setAccuracy(Double accuracy) {
      this.accuracy = accuracy;
   }
}