package net.enjoy.springboot.registrationlogin.repository;  
  
import net.enjoy.springboot.registrationlogin.entity.AllUsers;  
import org.springframework.data.jpa.repository.JpaRepository;  
  
import java.util.Optional;  
  
public interface AllUsersRepository extends JpaRepository<AllUsers, Long> {  
  
   Optional<AllUsers> findByEmail(String email);  
   Optional<AllUsers> findByMobileNo(String mobileNo);  
}
