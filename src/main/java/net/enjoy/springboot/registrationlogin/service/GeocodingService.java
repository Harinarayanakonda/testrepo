package net.enjoy.springboot.registrationlogin.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Map;

@Service
public class GeocodingService {
    private static final Logger logger = LoggerFactory.getLogger(GeocodingService.class);
    private final RestTemplate restTemplate;
    private static final String NOMINATIM_URL = "https://nominatim.openstreetmap.org/reverse";
    
    @Autowired
    public GeocodingService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public String getAreaFromCoordinates(double latitude, double longitude) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", "WomenSafetyApp/1.0");
            
            String url = String.format("%s?format=json&lat=%f&lon=%f", 
                                     NOMINATIM_URL, latitude, longitude);
            
            ResponseEntity<Map> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                new HttpEntity<>(headers),
                Map.class
            );
            
            Map<String, Object> body = response.getBody();
            if (body != null && body.containsKey("address")) {
                Map<String, String> address = (Map<String, String>) body.get("address");
                return extractArea(address);
            }
            
            logger.warn("No area found for coordinates: {}, {}", latitude, longitude);
            return "Unknown Area";
            
        } catch (Exception e) {
            logger.error("Error in geocoding service", e);
            throw new RuntimeException("Failed to get area from coordinates", e);
        }
    }

    private String extractArea(Map<String, String> address) {
        String[] possibleFields = {"suburb", "city", "town", "village", "district"};
        
        for (String field : possibleFields) {
            if (address.containsKey(field)) {
                return address.get(field);
            }
        }
        return "Unknown Area";
    }
}