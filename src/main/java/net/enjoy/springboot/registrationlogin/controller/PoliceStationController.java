package net.enjoy.springboot.registrationlogin.controller;

import net.enjoy.springboot.registrationlogin.dto.LocationDTO;
import net.enjoy.springboot.registrationlogin.service.LocationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/police-stations")
public class PoliceStationController {
    private static final Logger logger = LoggerFactory.getLogger(PoliceStationController.class);
    private final LocationService locationService;

    @Autowired
    public PoliceStationController(LocationService locationService) {
        this.locationService = locationService;
    }

    @PostMapping("/nearest")
    public ResponseEntity<?> findNearestStation(@RequestBody LocationDTO location) {
        try {
            logger.info("Received request to find nearest police station at: {}", location);
            Map<String, Object> response = locationService.handleEmergencyRequest(location);
            
            if ("success".equals(response.get("status"))) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            logger.error("Error processing request", e);
            return ResponseEntity.badRequest()
                .body(Map.of(
                    "status", "error",
                    "message", e.getMessage()
                ));
        }
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleException(Exception e) {
        logger.error("Unhandled exception", e);
        return ResponseEntity.internalServerError()
            .body(Map.of(
                "status", "error",
                "message", "Internal server error"
            ));
    }
}