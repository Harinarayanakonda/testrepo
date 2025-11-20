package net.enjoy.springboot.registrationlogin.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import net.enjoy.springboot.registrationlogin.dto.UserDto;
import net.enjoy.springboot.registrationlogin.entity.Admin;
import net.enjoy.springboot.registrationlogin.entity.User;
import net.enjoy.springboot.registrationlogin.service.OTPService;
import net.enjoy.springboot.registrationlogin.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private OTPService otpService;

    // Index page
    @GetMapping("/index")
    public String index() {
        return "index";
    }

    // Home page (requires authentication)
    @GetMapping("/home")
    public String home() {
        return "home";
    }

    // Show registration form
    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new UserDto());
        return "register";
    }

    
    // Handle login logic for users and admins
    @PostMapping("/login")
    public String login(@RequestParam("email") String email,
                        @RequestParam("password") String password,
                        Model model, HttpSession session) {
        // First check for admin login
        Admin admin = userService.findAdminByEmailAndPassword(email, password);
        if (admin != null) {
            // Set admin to session (optional)
            session.setAttribute("loggedInAdmin", admin);
            return "redirect:/admin.html";  // Redirect to admin page if login is successful
        }

        // Check if the user exists in the database
        User user = userService.findUserByEmail(email);
        if (user != null && user.getPassword().equals(password)) {
            // Set user to session (optional)
            session.setAttribute("loggedInUser", user);
            return "redirect:/home.html";  // Redirect to user home page
        }

        // If both fail, return to login with error message
        model.addAttribute("loginError", true);
        return "login";  // Invalid login attempt
    }

    
    
    // Handle registration form submission
    @PostMapping("/register/save")
    public String registration(@Valid @ModelAttribute("user") UserDto userDto, BindingResult result, Model model) {
        try {
            // Verify if OTP was validated for this mobile number
            if (!otpService.isOTPVerified(userDto.getMobileNumber())) {
                result.rejectValue("mobileNumber", null, "Mobile number not verified with OTP");
                return "register";
            }

            // Check for existing user
            User existingUser = userService.findUserByEmail(userDto.getEmail());
            if (existingUser != null) {
                result.rejectValue("email", null, "Account already exists with this email");
                return "register";
            }

            // Check existing mobile number
            User existingMobile = userService.findUserByMobileNo(userDto.getMobileNumber());
            if (existingMobile != null) {
                result.rejectValue("mobileNumber", null, "Account already exists with this mobile number");
                return "register";
            }

            // Validate form data
            if (result.hasErrors()) {
                model.addAttribute("user", userDto);
                return "register";
            }

            // Save user and redirect
            userService.saveUser(userDto);
            return "redirect:/login?registration=success";

        } catch (Exception e) {
            model.addAttribute("errorMessage", "Registration failed: " + e.getMessage());
            return "register";
        }
    }

    // List all users (admin only)
    @GetMapping("/users")
    public String users(Model model) {
        List<UserDto> users = userService.findAllUsers();
        model.addAttribute("users", users);
        return "users";
    }

    // Login page
    @GetMapping("/login")
    public String loginForm() {
        return "login";
    }

    // Handle login error
    @GetMapping("/login-error")
    public String loginError(Model model) {
        model.addAttribute("loginError", true);
        return "login";
    }

    // Navigation pages
    @GetMapping("/about")
    public String about() {
        return "about";
    }

    @GetMapping("/contact")
    public String contact() {
        return "contact";
    }

    @GetMapping("/features")
    public String features() {
        return "features";
    }

    @GetMapping("/laws")
    public String laws() {
        return "laws";
    }

    // Logout handler
    @GetMapping("/logout")
    public String logout() {
        return "redirect:/login?logout";
    }

    // Nearby users map
    @GetMapping("/nearby-users-map")
    public String showNearbyUsersMap() {
        return "nearby-users-map";
    }

    // Handle successful registration
    @GetMapping("/register-success")
    public String registerSuccess(Model model) {
        model.addAttribute("message", "Registration successful! Please login.");
        return "login";
    }

    // REST endpoint to check email availability
    @GetMapping("/check-email")
    @ResponseBody
    public boolean checkEmail(@RequestParam String email) {
        return userService.findUserByEmail(email) == null;
    }

    // REST endpoint to check mobile number availability
    @GetMapping("/check-mobile")
    @ResponseBody
    public boolean checkMobile(@RequestParam String mobileNumber) {
        return userService.findUserByMobileNo(mobileNumber) == null;
    }

    // Error page
    @GetMapping("/error")
    public String handleError() {
        return "error";
    }
    
    @GetMapping("/calling")
    public String calling(Model model) {
        // Add any necessary attributes to the model
        model.addAttribute("emergencyNumber", "+918096551482");
        return "calling";
    }
    
    @GetMapping("/medicalguide")
    public String redirectToMedicalGuide() {
        return "medicalguide"; 
    }
    
    
    @GetMapping("/callfriendsfamily")
    public String sendAlertToFriendsFamily() {
        return "callfriendsfamily"; 
    }
    
    
    @GetMapping("/msgfriendsfamily")
    public String sendSmsToFriendsFamily() {
        return "msgfriendsfamily"; 
    }
    
   
}