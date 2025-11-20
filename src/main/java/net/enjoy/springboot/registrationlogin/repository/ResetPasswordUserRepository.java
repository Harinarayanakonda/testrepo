package net.enjoy.springboot.registrationlogin.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import net.enjoy.springboot.registrationlogin.entity.ResetPasswordUser;

public interface ResetPasswordUserRepository extends JpaRepository<ResetPasswordUser, Long> {
    ResetPasswordUser findByEmail(String email);
    ResetPasswordUser findByToken(String token);
}
