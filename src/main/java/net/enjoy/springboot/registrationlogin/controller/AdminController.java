package net.enjoy.springboot.registrationlogin.controller;

import jakarta.servlet.http.HttpSession;
import net.enjoy.springboot.registrationlogin.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Controller
public class AdminController {

    @Autowired
    private AdminService adminService;

    // Display login page with various status messages
    @GetMapping("/adminlogin")
    public String showLoginPage(
            @RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "logout", required = false) String logout,
            @RequestParam(value = "expired", required = false) String expired,
            Model model) {
        
        if (error != null) {
            model.addAttribute("error", "Invalid credentials, please try again.");
        }
        if (logout != null) {
            model.addAttribute("message", "You have been logged out successfully.");
        }
        if (expired != null) {
            model.addAttribute("error", "Your session has expired. Please login again.");
        }
        return "adminlogin";
    }

    // Process login with custom authentication
    @PostMapping("/adminlogin")
    public String processLogin(
            @RequestParam String email,
            @RequestParam String password,
            HttpSession session,
            Model model) {
        
        if (adminService.validateAdmin(email, password)) {
            session.setAttribute("adminEmail", email);
            session.setMaxInactiveInterval(30 * 60); // 30 minutes session timeout
            return "redirect:/admindashboard";
        }
        
        model.addAttribute("error", "Invalid admin credentials");
        return "adminlogin";
    }

    // Display dashboard with security checks
    @GetMapping("/admindashboard")
    public String showDashboard(HttpSession session, Authentication authentication) {
        // Check both custom session and Spring Security authentication
        String adminEmail = (String) session.getAttribute("adminEmail");
        boolean isAuthenticated = (authentication != null && authentication.isAuthenticated());
        
        if (adminEmail != null || isAuthenticated) {
            return "admindashboard";
        }
        
        return "redirect:/adminlogin?error=true";
    }

    // Handle logout with both custom session and Spring Security
    @GetMapping("/adminlogout")
    public String logout(HttpServletRequest request, HttpServletResponse response) {
        // Clear custom session
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        
        // Clear Spring Security context
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null) {
            new SecurityContextLogoutHandler().logout(request, response, auth);
        }
        
        return "redirect:/adminlogin?logout=true";
    }

    // Session check interceptor method
    @ModelAttribute
    public void checkSession(HttpSession session, HttpServletRequest request) {
        String adminEmail = (String) session.getAttribute("adminEmail");
        if (adminEmail == null && !request.getRequestURI().contains("login")) {
            throw new SessionExpiredException("Session expired");
        }
    }

    // Custom exception handler for session expiration
    @ExceptionHandler(SessionExpiredException.class)
    public String handleSessionExpired() {
        return "redirect:/adminlogin?expired=true";
    }
}

// Custom exception for session handling
class SessionExpiredException extends RuntimeException {
    public SessionExpiredException(String message) {
        super(message);
    }
}