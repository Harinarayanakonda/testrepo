package net.enjoy.springboot.registrationlogin.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import jakarta.mail.internet.MimeMessage;

@Service
public class SendEmailToNearby100m {
    @Autowired
    private JavaMailSender mailSender;

    public void sendEmailAlert(String toEmail, String subject, String name, String mobileNo, 
                             String senderEmail, double latitude, double longitude) {
        try {
            if (!isValidEmail(toEmail)) {
                throw new IllegalArgumentException("Invalid email address: " + toEmail);
            }

            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            String googleMapsLink = String.format(
                "https://www.google.com/maps?q=%f,%f",
                latitude,
                longitude
            );

            String htmlContent = String.format("""
                <div style="font-family: Arial, sans-serif; padding: 20px; max-width: 600px; margin: 0 auto;">
                    <div style="background-color: #ff5252; color: white; padding: 20px; text-align: center; border-radius: 5px;">
                        <h1 style="margin: 0;">SafeStep Emergency Alert</h1>
                    </div>
                    <div style="background-color: #f8f9fa; padding: 20px; margin-top: 20px; border-radius: 5px;">
                        <h2 style="color: #dc3545; margin-top: 0;">Emergency Help Needed!</h2>
                        <div style="font-size: 16px; line-height: 1.5;">
                            <p><strong>Name:</strong> %s</p>
                            <p><strong>Mobile:</strong> %s</p>
                            <p><strong>Email:</strong> %s</p>
                            <p><strong>Location:</strong> <a href="%s" target="_blank" style="color: #007bff; text-decoration: none;">Click here to view location</a></p>
                            <p><strong>Coordinates:</strong> %.6f, %.6f</p>
                        </div>
                    </div>
                    <div style="text-align: center; margin-top: 20px; color: #6c757d;">
                        <p>This is an automated emergency alert from SafeStep.</p>
                        <p style="color: #dc3545; font-weight: bold;">Please respond immediately if you can help.</p>
                    </div>
                </div>
                """,
                name,
                mobileNo,
                senderEmail,
                googleMapsLink,
                latitude,
                longitude
            );

            helper.setTo(toEmail);
            helper.setSubject("SafeStep - Emergency Alert");
            helper.setText(htmlContent, true);
            helper.setFrom("chinnudarling0412@gmail.com"); // Replace with your email

            mailSender.send(mimeMessage);
            System.out.println("Emergency alert email sent successfully to: " + toEmail);
            
        } catch (Exception e) {
            System.err.println("Failed to send emergency alert email to " + toEmail + ": " + e.getMessage());
            throw new RuntimeException("Email sending failed", e);
        }
    }

    private boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
        return email.matches(emailRegex);
    }
}