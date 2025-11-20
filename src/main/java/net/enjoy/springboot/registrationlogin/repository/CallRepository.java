package net.enjoy.springboot.registrationlogin.repository;

import net.enjoy.springboot.registrationlogin.entity.CallLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CallRepository extends JpaRepository<CallLog, Long> {
    Optional<CallLog> findByCallSid(String callSid);
    List<CallLog> findAllByOrderByCallTimeDesc();
    Optional<CallLog> findByCallSidAndStatus(String callSid, String status);
}