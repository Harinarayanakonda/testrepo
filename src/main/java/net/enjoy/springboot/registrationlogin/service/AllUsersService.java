package net.enjoy.springboot.registrationlogin.service;

import net.enjoy.springboot.registrationlogin.entity.AllUsers;
import net.enjoy.springboot.registrationlogin.repository.AllUsersRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AllUsersService {

    @Autowired
    private AllUsersRepository allUsersRepository;

    // Update or insert coordinates for the user
    public AllUsers updateUserDetails(String email, String name, String mobileNo, Double latitude, Double longitude) {
        // Find the user by email
        Optional<AllUsers> optionalUser = allUsersRepository.findByEmail(email);

        AllUsers user;
        if (optionalUser.isPresent()) {
            // User exists, update their details
            user = optionalUser.get();
            user.setName(name);
            user.setMobileNo(mobileNo);
            user.setLatitude(latitude);
            user.setLongitude(longitude);
        } else {
            // User does not exist, create a new user
            user = new AllUsers();
            user.setEmail(email);
            user.setName(name);
            user.setMobileNo(mobileNo);
            user.setLatitude(latitude);
            user.setLongitude(longitude);
        }

        // Save the user object back to the database
        return allUsersRepository.save(user);
    }

    // Retrieve all users' locations
    public List<AllUsers> getAllUsers() {
        return allUsersRepository.findAll();
    }

    // New method to fetch user by email
    public AllUsers getUserByEmail(String email) {
        return allUsersRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
    }
}