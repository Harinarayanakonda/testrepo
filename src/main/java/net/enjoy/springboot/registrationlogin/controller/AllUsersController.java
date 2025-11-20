package net.enjoy.springboot.registrationlogin.controller;

import net.enjoy.springboot.registrationlogin.dto.UserDetailsDTO;
import net.enjoy.springboot.registrationlogin.entity.AllUsers;
import net.enjoy.springboot.registrationlogin.service.AllUsersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.logging.Logger;

@RestController
@RequestMapping("/nearby-users-map")
public class AllUsersController {

    @Autowired
    private AllUsersService allUsersService;

    private static final Logger LOGGER = Logger.getLogger(AllUsersController.class.getName());

    // Endpoint to update the details of the logged-in user
    @PutMapping("/update-details")
    public AllUsers updateUserDetails(@RequestBody UserDetailsDTO userDetailsDTO, Principal principal) {
        String email = principal.getName(); // Get the logged-in user's email from the Principal object
        LOGGER.info("Updating details for email: " + email);
        return allUsersService.updateUserDetails(email, userDetailsDTO.getName(), userDetailsDTO.getMobileNo(), userDetailsDTO.getLatitude(), userDetailsDTO.getLongitude());
    }

    // Endpoint to fetch all user locations
    @GetMapping("/all-locations")
    public List<AllUsers> getAllUserLocations() {
        return allUsersService.getAllUsers();
    }

    // New endpoint to fetch the logged-in user's details
    @GetMapping("/user-details")
    public AllUsers getUserDetails(Principal principal) {
        String email = principal.getName(); // Get the logged-in user's email from the Principal object
        return allUsersService.getUserByEmail(email);
    }
}