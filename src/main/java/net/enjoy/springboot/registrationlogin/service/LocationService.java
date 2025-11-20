package net.enjoy.springboot.registrationlogin.service;

import net.enjoy.springboot.registrationlogin.dto.LocationDTO;
import net.enjoy.springboot.registrationlogin.entity.PoliceStation;
import net.enjoy.springboot.registrationlogin.repository.PoliceStationRepository;
import net.enjoy.springboot.registrationlogin.config.TwilioSmsSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class LocationService {
    private static final Logger logger = LoggerFactory.getLogger(LocationService.class);
    private final GeocodingService geocodingService;
    private final PoliceStationRepository policeStationRepository;
    private final CallService callService;
    private final TwilioSmsSender smsSender;

    @Autowired
    public LocationService(GeocodingService geocodingService,
                         PoliceStationRepository policeStationRepository,
                         CallService callService,
                         TwilioSmsSender smsSender) {
        this.geocodingService = geocodingService;
        this.policeStationRepository = policeStationRepository;
        this.callService = callService;
        this.smsSender = smsSender;
    }

    public Map<String, Object> handleEmergencyRequest(LocationDTO location) {
        try {
            // Retrieve user details from the LocationDTO
            String name = location.getName();
            String email = location.getEmail();
            String mobileNo = location.getMobileNo();

            // Retrieve the area based on coordinates
            String area = geocodingService.getAreaFromCoordinates(location.getLatitude(), location.getLongitude());

            // Find the nearest police station
            Optional<PoliceStation> policeStation = findPoliceStation(area);
            if (!policeStation.isPresent()) {
                throw new RuntimeException("No police station found in or near " + area);
            }

            // Send the emergency alert with all user details
            sendEmergencyAlert(policeStation.get(), location, area, name, email, mobileNo);

            return createSuccessResponse("Alert sent successfully", area, policeStation.get());
        } catch (Exception e) {
            logger.error("Error handling emergency request", e);
            return createErrorResponse(e.getMessage());
        }
    }

    private Optional<PoliceStation> findPoliceStation(String area) {
        // Try exact area match first
        Optional<PoliceStation> station = policeStationRepository.findByArea(area);
        if (station.isPresent()) {
            return station;
        }

        // Try partial area match
        return policeStationRepository.findByAreaContaining(area);
    }

    private void sendEmergencyAlert(PoliceStation station, LocationDTO location, String area, String name, String email, String mobileNo) {
        String messageBody = String.format(
            "🚨 EMERGENCY ALERT!\n" +
            "Name: %s\n" +
            "Email: %s\n" +
            "Mobile: %s\n" +
            "📍 Location: https://maps.google.com/?q=%f,%f\n" +
            "🏘️ Area: %s",
            name, email, mobileNo, location.getLatitude(), location.getLongitude(), area
        );
        smsSender.sendSms(station.getMobileNumber(), messageBody);
    }

    private Map<String, Object> createSuccessResponse(String message, String area, PoliceStation station) {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", message);
        response.put("area", area);
        response.put("policeStation", station.getArea());
        response.put("mobileNumber", station.getMobileNumber());
        return response;
    }

    private Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "error");
        response.put("message", message);
        return response;
    }
}
