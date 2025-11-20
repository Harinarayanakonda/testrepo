package net.enjoy.springboot.registrationlogin.controller;

import net.enjoy.springboot.registrationlogin.service.EmailVerifyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/otp")
public class EmailVerifyTokenController {

    @Autowired
    private EmailVerifyService emailVerifyService;

    @PostMapping("/send/email")
    public String sendEmailOtp(@RequestParam String email) {
        try {
            emailVerifyService.sendVerificationEmail(email);
            return "OTP sent";
        } catch (Exception e) {
            // Log the error and return a user-friendly error message
            e.printStackTrace();
            return "Failed to send OTP. Please try again.";
        }
    }

    @PostMapping("/verify/email")
    public boolean verifyEmailOtp(@RequestParam String email, @RequestParam String otp) {
        return emailVerifyService.verifyToken(email, otp);
    }
}