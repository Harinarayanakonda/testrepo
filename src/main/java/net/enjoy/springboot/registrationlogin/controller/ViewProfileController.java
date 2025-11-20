package net.enjoy.springboot.registrationlogin.controller;

import net.enjoy.springboot.registrationlogin.entity.User;
import net.enjoy.springboot.registrationlogin.service.ViewProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@Controller
public class ViewProfileController {

    @Autowired
    private ViewProfileService viewProfileService;

    @GetMapping("/viewprofile")
    public String viewProfile(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user != null) {
            User updatedUser = viewProfileService.getUserProfile(user.getEmail());
            model.addAttribute("user", updatedUser);
            return "viewprofile";
        }
        return "redirect:/login";
    }

    @PostMapping("/api/user/profile/image")
    @ResponseBody
    public ResponseEntity<?> uploadProfilePicture(@RequestParam("image") MultipartFile file, 
                                                HttpSession session) {
        try {
            User user = (User) session.getAttribute("loggedInUser");
            if (user != null) {
                String imageUrl = viewProfileService.uploadProfilePicture(user, file);
                return ResponseEntity.ok().body(imageUrl);
            }
            return ResponseEntity.badRequest().body("User not logged in");
        } catch (IOException e) {
            return ResponseEntity.badRequest().body("Failed to upload image");
        }
    }

    @DeleteMapping("/api/user/profile/image")
    @ResponseBody
    public ResponseEntity<?> removeProfilePicture(HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user != null) {
            viewProfileService.removeProfilePicture(user);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.badRequest().body("User not logged in");
    }
}