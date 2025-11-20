package net.enjoy.springboot.registrationlogin.controller;

import jakarta.servlet.http.HttpSession;
import net.enjoy.springboot.registrationlogin.entity.User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController {

    private final HttpSession httpSession;

    public UserController(HttpSession httpSession) {
        this.httpSession = httpSession;
    }

    @GetMapping("/api/user-details")
    public User getUserDetails() {
        return (User) httpSession.getAttribute("loggedInUser");
    }
}