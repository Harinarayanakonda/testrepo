package net.enjoy.springboot.registrationlogin.controller;

import net.enjoy.springboot.registrationlogin.service.ResetPasswordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ResetPasswordController {

    @Autowired
    private ResetPasswordService resetPasswordService;

    @GetMapping("/forgot-password")
    public String showForgotPasswordPage() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String forgotPass(@RequestParam String email, Model model) {
        String response = resetPasswordService.forgotPass(email);

        if (response.startsWith("Invalid")) {
            model.addAttribute("error", "Invalid email address.");
            return "forgot-password";
        } else {
            model.addAttribute("resetLink", "https://localhost:8443/reset-password?token=" + response);
            return "check-your-email";
        }
    }

    @GetMapping("/reset-password")
    public String showResetPasswordPage(@RequestParam String token, Model model) {
        model.addAttribute("token", token);
        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String resetPass(@RequestParam String token,
                            @RequestParam String password,
                            @RequestParam String confirmPassword,
                            Model model) {
        if (!password.equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match.");
            return "reset-password";
        }

        String result = resetPasswordService.resetPass(token, password);
        if (result.equals("Your password has been successfully updated.")) {
            model.addAttribute("message", "Your password has been successfully reset.");
            return "login";
        } else {
            model.addAttribute("error", result);
            return "reset-password";
        }
    }
}
