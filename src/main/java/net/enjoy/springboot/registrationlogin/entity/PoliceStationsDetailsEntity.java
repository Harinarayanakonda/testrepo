package net.enjoy.springboot.registrationlogin.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "police_stations", uniqueConstraints = {
    @UniqueConstraint(columnNames = "area"),
    @UniqueConstraint(columnNames = "mobile_number")
})
public class PoliceStationsDetailsEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    
    @Column(nullable = false, length = 100)
    @NotBlank(message = "Area cannot be blank")
    private String area;
    
    @Column(name = "mobile_number", nullable = false)
    @NotBlank(message = "Mobile number cannot be blank")
    private String mobileNumber;
    
    // Default Constructor
    public PoliceStationsDetailsEntity() {}
    
    // Parameterized Constructor
    public PoliceStationsDetailsEntity(String area, String mobileNumber) {
        this.area = area;
        this.mobileNumber = mobileNumber;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getArea() {
        return area;
    }
    
    public void setArea(String area) {
        this.area = area;
    }
    
    public String getMobileNumber() {
        return mobileNumber;
    }
    
    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }
}