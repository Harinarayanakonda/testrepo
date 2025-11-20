package net.enjoy.springboot.registrationlogin.repository;

import net.enjoy.springboot.registrationlogin.entity.PoliceStationsDetailsEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PoliceStationsDetailsRepository extends JpaRepository<PoliceStationsDetailsEntity, Integer> {
    boolean existsByArea(String area);
    boolean existsByMobileNumber(String mobileNumber);
    boolean existsByAreaAndIdNot(String area, int id);
    boolean existsByMobileNumberAndIdNot(String mobileNumber, int id);
}