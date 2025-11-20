package net.enjoy.springboot.registrationlogin.service;

import net.enjoy.springboot.registrationlogin.entity.ResetPasswordUser;
import net.enjoy.springboot.registrationlogin.repository.ResetPasswordUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Logger;

@Service
public class ResetPasswordService {

    private static final long EXPIRE_TOKEN = 30; // Token expiry time in minutes
    private static final Logger LOGGER = Logger.getLogger(ResetPasswordService.class.getName());

    @Autowired
    private ResetPasswordUserRepository userRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    // Handle forgot password (send reset email)
    @Transactional
    public String forgotPass(String email) {
        LOGGER.info("Attempting to send reset password email to: " + email);

        Optional<ResetPasswordUser> userOptional = Optional.ofNullable(userRepository.findByEmail(email));

        if (!userOptional.isPresent()) {
            LOGGER.warning("Email not found: " + email);
            return "Invalid email id.";
        }

        ResetPasswordUser user = userOptional.get();
        String token = generateToken();  // Generate a reset token
        user.setToken(token);  // Set the token for the user
        user.setTokenCreationDate(LocalDateTime.now());  // Set token creation time

        userRepository.save(user);  // Save the user with token in the database

        // Send the reset password email
        sendResetPasswordEmail(user.getEmail(), token);

        LOGGER.info("Password reset token sent to: " + email);
        return token;
    }

    // Handle reset password
    @Transactional
    public String resetPass(String token, String password) {
        LOGGER.info("Attempting to reset password with token: " + token);

        Optional<ResetPasswordUser> userOptional = Optional.ofNullable(userRepository.findByToken(token));

        if (!userOptional.isPresent()) {
            LOGGER.warning("Invalid token: " + token);
            return "Invalid token";
        }

        ResetPasswordUser user = userOptional.get();
        LocalDateTime tokenCreationDate = user.getTokenCreationDate();

        // Check if the token has expired
        if (isTokenExpired(tokenCreationDate)) {
            LOGGER.warning("Token expired: " + token);
            return "Token expired.";
        }

        user.setPassword(passwordEncoder.encode(password));  // Encode the new password before saving
        user.setToken(null);  // Clear token after use
        user.setTokenCreationDate(null);  // Clear token creation date

        userRepository.save(user);  // Save the updated user to the database

        LOGGER.info("Password reset successfully for token: " + token);
        return "Your password has been successfully updated.";
    }

    // Helper method to generate a token
    private String generateToken() {
        return UUID.randomUUID().toString();
    }

    // Helper method to check if the token has expired
    private boolean isTokenExpired(LocalDateTime tokenCreationDate) {
        LocalDateTime now = LocalDateTime.now();
        Duration diff = Duration.between(tokenCreationDate, now);
        return diff.toMinutes() >= EXPIRE_TOKEN;  // Token is expired if it exceeds the defined expiration time
    }

    // Helper method to send the password reset email
    private void sendResetPasswordEmail(String email, String token) {
        String resetLink = "https://localhost:8443/reset-password?token=" + token;  // URL for resetting the password
        String subject = "Password Reset Request";
        String text = "<p>Click the link below to reset your password:</p>" +
                      "<a href=\"" + resetLink + "\">Reset Password</a>";  // HTML body content

        emailService.sendEmail(email, subject, text);  // Send the email with reset link
    }
}
