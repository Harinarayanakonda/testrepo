package net.enjoy.springboot.registrationlogin.controller;  
  
import jakarta.servlet.http.HttpSession;  
import net.enjoy.springboot.registrationlogin.entity.User;  
import net.enjoy.springboot.registrationlogin.service.SendsmsNearby100mService;  
import org.springframework.beans.factory.annotation.Autowired;  
import org.springframework.http.ResponseEntity;  
import org.springframework.web.bind.annotation.*;  
  
import java.util.List;  
import java.util.Map;  
  
@RestController  
@RequestMapping("/api/alert")  
public class SendsmsNearby100mController {  
   @Autowired  
   private SendsmsNearby100mService sendsmsNearby100mService;  
  
   @PostMapping("/trigger")  
   public ResponseEntity<String> triggerAlert(HttpSession session, @RequestBody Map<String, Object> requestBody) {  
      try {  
        User loggedInUser = (User) session.getAttribute("loggedInUser");  
        if (loggedInUser == null) {  
           return ResponseEntity.badRequest().body("User not logged in.");  
        }  
  
        double latitude = ((Number) requestBody.get("latitude")).doubleValue();  
        double longitude = ((Number) requestBody.get("longitude")).doubleValue();  
        @SuppressWarnings("unchecked")  
        List<Map<String, Object>> nearbyUsers = (List<Map<String, Object>>) requestBody.get("nearbyUsers");  
  
        String result = sendsmsNearby100mService.alertNearbyUsers(  
              loggedInUser.getName(),  
              loggedInUser.getEmail(),  
              loggedInUser.getMobileNo(),  
              latitude,  
              longitude,  
              nearbyUsers  
        );  
  
        return ResponseEntity.ok(result);  
      } catch (Exception e) {  
        return ResponseEntity.internalServerError().body("Error: " + e.getMessage());  
      }  
   }  
}
