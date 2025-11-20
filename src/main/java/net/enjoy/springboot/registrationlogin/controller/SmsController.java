package net.enjoy.springboot.registrationlogin.controller;

import net.enjoy.springboot.registrationlogin.dto.LocationDTO;
import net.enjoy.springboot.registrationlogin.service.LocationService;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/api/v1/sms")
@CrossOrigin("*")
public class SmsController {

    private final LocationService locationService;

    @Autowired
    public SmsController(LocationService locationService) {
        this.locationService = locationService;
    }

    @PostMapping
    public ResponseEntity<?> sendSms(@Valid @RequestBody LocationDTO locationDTO) {
        try {
            // Pass the LocationDTO to the LocationService
            Map<String, Object> response = locationService.handleEmergencyRequest(locationDTO);

            if ("success".equals(response.get("status"))) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "status", "error",
                            "message", e.getMessage()
                    ));
        }
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleException(Exception e) {
        return ResponseEntity.internalServerError()
                .body(Map.of(
                        "status", "error",
                        "message", "Internal server error"
                ));
    }
}
