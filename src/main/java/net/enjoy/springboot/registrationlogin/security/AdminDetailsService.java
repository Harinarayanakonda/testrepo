package net.enjoy.springboot.registrationlogin.security;

import jakarta.servlet.http.HttpSession;
import net.enjoy.springboot.registrationlogin.entity.Admin;
import net.enjoy.springboot.registrationlogin.repository.AdminRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service("adminDetailsService")
public class AdminDetailsService implements UserDetailsService {

    private final AdminRepository adminRepository;
    private final HttpSession httpSession;

    public AdminDetailsService(AdminRepository adminRepository, HttpSession httpSession) {
        this.adminRepository = adminRepository;
        this.httpSession = httpSession;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Admin admin = adminRepository.findByEmail(email);
        
        if (admin == null) {
            throw new UsernameNotFoundException("Admin not found with email: " + email);
        }

        // Store admin email in session
        httpSession.setAttribute("adminEmail", admin.getEmail());
        
        // Create authorities list
        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));

        return org.springframework.security.core.userdetails.User
                .withUsername(admin.getEmail())
                .password(admin.getPassword())
                .authorities(authorities)
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(false)
                .build();
    }
}