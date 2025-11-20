package net.enjoy.springboot.registrationlogin.service;

import net.enjoy.springboot.registrationlogin.entity.Admin;
import net.enjoy.springboot.registrationlogin.repository.AdminRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AdminService {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;  // Automatically injects BCryptPasswordEncoder

    public Admin findByEmail(String email) {
        return adminRepository.findByEmail(email);
    }

    public boolean validateAdmin(String email, String password) {
        Admin admin = adminRepository.findByEmail(email);
        if (admin != null) {
            return passwordEncoder.matches(password, admin.getPassword());  // Compare raw password with hashed password
        }
        return false;
    }
}
