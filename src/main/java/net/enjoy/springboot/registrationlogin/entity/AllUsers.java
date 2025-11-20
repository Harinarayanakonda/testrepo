package net.enjoy.springboot.registrationlogin.entity;  
  
import jakarta.persistence.Entity;  
import jakarta.persistence.GeneratedValue;  
import jakarta.persistence.GenerationType;  
import jakarta.persistence.Id;  
import jakarta.persistence.Table;  
  
@Entity  
@Table(name = "all_users")  
public class AllUsers {  
  
   @Id  
   @GeneratedValue(strategy = GenerationType.IDENTITY)  
   private Long id;  
  
   private String name; // This will store the user's name  
   private String email; // Added email field  
   private String mobileNo; // Added mobile number field  
   private Double latitude; // Use Double for better precision  
   private Double longitude; // Use Double for better precision  
  
  
   // Getters and Setters  
  
   public Long getId() {  
      return id;  
   }  
  
   public void setId(Long id) {  
      this.id = id;  
   }  
  
   public String getName() { // Getter for name  
      return name;  
   }  
  
   public void setName(String name) { // Setter for name  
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
  
   @Override  
   public String toString() {  
      return "AllUsers{" +  
           "id=" + id +  
           ", name='" + name + '\'' +  
           ", email='" + email + '\'' +  
           ", mobileNo='" + mobileNo + '\'' +  
           ", latitude=" + latitude +  
           ", longitude=" + longitude +  
           '}';  
   }  
}
