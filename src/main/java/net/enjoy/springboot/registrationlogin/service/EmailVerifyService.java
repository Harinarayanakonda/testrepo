package net.enjoy.springboot.registrationlogin.service;

import net.enjoy.springboot.registrationlogin.entity.EmailVerifyToken;
import net.enjoy.springboot.registrationlogin.repository.EmailVerifyTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
public class EmailVerifyService {

    @Autowired
    private EmailVerifyTokenRepository tokenRepository;

    @Autowired
    private EmailService emailService; // Service to send emails

    private static final int OTP_LENGTH = 6; // Length of the OTP
    private static final SecureRandom random = new SecureRandom(); // SecureRandom for better randomness

    // Method to generate a 6-digit OTP
    private String generateOtp() {
        return String.valueOf(100000 + random.nextInt(900000)); // Generates a random number between 100000 and 999999
    }

    public void sendVerificationEmail(String email) {
        String otp = generateOtp(); // Generate a new 6-digit OTP
        LocalDateTime expiryDate = LocalDateTime.now().plusMinutes(5); // OTP expires in 5 minutes

        // Check if an OTP already exists for this email and delete it
        tokenRepository.findByEmail(email).ifPresent(tokenRepository::delete);

        // Create and save the new OTP record
        EmailVerifyToken verifyToken = new EmailVerifyToken();
        verifyToken.setEmail(email);
        verifyToken.setToken(otp);
        verifyToken.setExpiryDate(expiryDate);
        tokenRepository.save(verifyToken); // Save the new OTP info

        // Send the OTP via email
        String subject = "Your OTP Code";
        String text = "Your OTP code is: " + otp; // Use the OTP in the email content
        emailService.sendEmail(email, subject, text);
    }

    public boolean verifyToken(String email, String token) {
        return tokenRepository.findByEmail(email)
                .filter(verifyToken -> verifyToken.getToken().equals(token) && !isTokenExpired(verifyToken))
                .isPresent();
    }

    private boolean isTokenExpired(EmailVerifyToken token) {
        return LocalDateTime.now().isAfter(token.getExpiryDate());
    }
}