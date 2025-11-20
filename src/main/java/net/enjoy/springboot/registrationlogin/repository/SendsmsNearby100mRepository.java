package net.enjoy.springboot.registrationlogin.repository;

import net.enjoy.springboot.registrationlogin.entity.SendsmsNearby100m;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SendsmsNearby100mRepository extends JpaRepository<SendsmsNearby100m, Long> {
}