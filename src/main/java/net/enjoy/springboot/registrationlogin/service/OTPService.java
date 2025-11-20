package net.enjoy.springboot.registrationlogin.service;

import net.enjoy.springboot.registrationlogin.entity.OTP;
import net.enjoy.springboot.registrationlogin.repository.OTPRepository;
import net.enjoy.springboot.registrationlogin.dto.SmsRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Random;

@Service
public class OTPService {
    
    private static final Logger LOGGER = LoggerFactory.getLogger(OTPService.class);
    
    @Autowired
    private OTPRepository otpRepository;
    
    @Autowired
    private SmsService smsService;

    // Generate and send OTP
    public String generateOTP(String phoneNumber) {
        try {
            cleanupExpiredOTPs();

            String otp = String.format("%06d", new Random().nextInt(999999));
            LOGGER.info("Generated OTP for phone number: {}", phoneNumber);
            
            if (!phoneNumber.startsWith("+")) {
                phoneNumber = "+91" + phoneNumber;
            }
            
            OTP otpEntity = new OTP(phoneNumber, otp);
            otpRepository.save(otpEntity);
            
            String message = String.format(
                "Your SafeStep verification code is: %s\n" +
                "Valid for 5 minutes only.\n" +
                "Do not share this OTP with anyone.",
                otp
            );
            
            smsService.sendSms(new SmsRequest(phoneNumber, message));
            LOGGER.info("OTP sent successfully to {}", phoneNumber);
            
            return otp;
        } catch (Exception e) {
            LOGGER.error("Error in generateOTP: {}", e.getMessage());
            throw e;
        }
    }

    // Verify OTP
    public boolean verifyOTP(String phoneNumber, String otp) {
        try {
            if (!phoneNumber.startsWith("+")) {
                phoneNumber = "+91" + phoneNumber;
            }

            OTP otpEntity = otpRepository.findTopByPhoneNumberOrderByCreatedAtDesc(phoneNumber);
            
            if (otpEntity != null) {
                boolean isValid = otpEntity.getOtpValue().equals(otp) &&
                                !otpEntity.isVerified() &&
                                otpEntity.getExpiryTime().isAfter(LocalDateTime.now());
                
                if (isValid) {
                    otpEntity.setVerified(true);
                    otpRepository.save(otpEntity);
                    LOGGER.info("OTP verified successfully for {}", phoneNumber);
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            LOGGER.error("Error in verifyOTP: {}", e.getMessage());
            return false;
        }
    }

    // Check if OTP is verified
    public boolean isOTPVerified(String phoneNumber) {
        try {
            if (!phoneNumber.startsWith("+")) {
                phoneNumber = "+91" + phoneNumber;
            }

            return otpRepository.hasValidVerifiedOTP(phoneNumber, LocalDateTime.now());
        } catch (Exception e) {
            LOGGER.error("Error in isOTPVerified: {}", e.getMessage());
            return false;
        }
    }

    // Cleanup expired OTPs
    @Transactional
    public void cleanupExpiredOTPs() {
        try {
            otpRepository.deleteExpiredOTPs(LocalDateTime.now());
            LOGGER.info("Cleaned up expired OTPs");
        } catch (Exception e) {
            LOGGER.error("Error in cleanupExpiredOTPs: {}", e.getMessage());
        }
    }
}