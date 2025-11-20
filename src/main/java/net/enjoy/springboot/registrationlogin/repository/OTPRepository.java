package net.enjoy.springboot.registrationlogin.repository;

import net.enjoy.springboot.registrationlogin.entity.OTP;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OTPRepository extends JpaRepository<OTP, Long> {
    OTP findTopByPhoneNumberOrderByCreatedAtDesc(String phoneNumber);
    List<OTP> findByPhoneNumberAndVerifiedTrue(String phoneNumber);
    
    @Modifying
    @Transactional
    @Query("DELETE FROM OTP o WHERE o.expiryTime < :dateTime")
    void deleteExpiredOTPs(@Param("dateTime") LocalDateTime dateTime);
    
    @Query("SELECT COUNT(o) > 0 FROM OTP o WHERE o.phoneNumber = :phoneNumber AND o.verified = true AND o.expiryTime > :now")
    boolean hasValidVerifiedOTP(@Param("phoneNumber") String phoneNumber, @Param("now") LocalDateTime now);
}