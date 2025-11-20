package net.enjoy.springboot.registrationlogin.service;  
  
import org.springframework.beans.factory.annotation.Autowired;  
import org.springframework.stereotype.Service;  
import org.slf4j.Logger;  
import org.slf4j.LoggerFactory;  
import java.util.List;  
import java.util.Map;  
import java.time.LocalDateTime;  
import java.time.format.DateTimeFormatter;  
  
@Service  
public class SendsmsNearby100mService {  
    
   private static final Logger logger = LoggerFactory.getLogger(SendsmsNearby100mService.class);  
   private static final double EARTH_RADIUS = 6371000; // Earth's radius in meters  
   private static final double MAX_DISTANCE = 100; // Maximum distance in meters  
    
   @Autowired  
   private SmsService smsService;  
    
   @Autowired  
   private SendEmailToNearby100m sendEmailToNearby100m;  
  
   /**  
    * Sends alerts to nearby users within 100 meters via SMS and email  
    */  
   public String alertNearbyUsers(String senderName, String senderEmail, String senderMobileNo,  
                      double latitude, double longitude,  
                      List<Map<String, Object>> nearbyUsers) {  
       
      logger.info("Starting alert process for sender: {}, location: [{}, {}]",  
             senderName, latitude, longitude);  
       
      int alertsSent = 0;  
      int smsFailures = 0;  
      int emailFailures = 0;  
  
      if (nearbyUsers == null || nearbyUsers.isEmpty()) {  
        logger.warn("No nearby users found to alert");  
        return "No nearby users found.";  
      }  
  
      String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));  
  
      for (Map<String, Object> userMap : nearbyUsers) {  
        try {  
           String userMobileNo = (String) userMap.get("mobileNo");  
           String userEmail = (String) userMap.get("email");  
           String userName = (String) userMap.get("name");  
  
           // Validate user data  
           if (!isValidUserData(userMobileNo, userEmail, senderMobileNo)) {  
              continue;  
           }  
  
           double userLat = ((Number) userMap.get("latitude")).doubleValue();  
           double userLon = ((Number) userMap.get("longitude")).doubleValue();  
  
           double distance = calculateDistance(latitude, longitude, userLat, userLon);  
  
           if (distance <= MAX_DISTANCE) {  
              logger.debug("Processing alert for user: {}, distance: {}m", userName, String.format("%.2f", distance));  
               
              // Format phone number for Twilio  
              String formattedPhoneNumber = formatPhoneNumber(userMobileNo);  
  
              // Prepare alert messages  
              String smsMessage = createSmsMessage(senderName, senderMobileNo, senderEmail,  
                                     latitude, longitude, timestamp);  
               
              // Send alerts  
              boolean smsSuccess = sendSmsAlert(formattedPhoneNumber, smsMessage);  
              boolean emailSuccess = sendEmailAlert(userEmail, senderName, senderMobileNo,  
                                      senderEmail, latitude, longitude);  
  
              // Track success/failure  
              if (smsSuccess || emailSuccess) {  
                alertsSent++;  
              }  
              if (!smsSuccess) smsFailures++;  
              if (!emailSuccess) emailFailures++;  
           }  
        } catch (Exception e) {  
           logger.error("Error processing user alert: {}", e.getMessage(), e);  
        }  
      }  
  
      return generateResultMessage(alertsSent, smsFailures, emailFailures);  
   }  
  
   private boolean isValidUserData(String userMobileNo, String userEmail, String senderMobileNo) {  
      if (userMobileNo == null || userEmail == null) {  
        logger.warn("Invalid user data: missing mobile number or email");  
        return false;  
      }  
  
      if (userMobileNo.equals(senderMobileNo)) {  
        logger.debug("Skipping sender's own number: {}", senderMobileNo);  
        return false;  
      }  
  
      return true;  
   }  
  
   private String formatPhoneNumber(String phoneNumber) {  
      if (phoneNumber == null || phoneNumber.trim().isEmpty()) {  
        throw new IllegalArgumentException("Phone number cannot be null or empty");  
      }  
  
      // Remove all non-digit characters except '+'  
      String cleaned = phoneNumber.replaceAll("[^\\d+]", "");  
  
      // Add country code if it's not already there  
      if (!cleaned.startsWith("+")) {  
        cleaned = "+91" + cleaned; // Assuming the country code is +91 for India  
      }  
  
      // Use libphonenumber to detect the country and add the country code  
      com.google.i18n.phonenumbers.PhoneNumberUtil phoneNumberUtil = com.google.i18n.phonenumbers.PhoneNumberUtil.getInstance();  
      try {  
        com.google.i18n.phonenumbers.Phonenumber.PhoneNumber number = phoneNumberUtil.parse(cleaned, null); // Automatically detects the country  
        return phoneNumberUtil.format(number, com.google.i18n.phonenumbers.PhoneNumberUtil.PhoneNumberFormat.E164);  
      } catch (com.google.i18n.phonenumbers.NumberParseException e) {  
        throw new IllegalArgumentException("Invalid phone number format: " + phoneNumber, e);  
      }  
   }  
  
   private String createSmsMessage(String senderName, String senderMobileNo, String senderEmail,  
                       double latitude, double longitude, String timestamp) {  
      return String.format(  
        "SafeStep Emergency Alert [%s]\n" +  
        "%s needs immediate help!\n" +  
        "Contact: %s\n" +  
        "Email: %s\n" +  
        "Location: https://www.google.com/maps?q=%f,%f\n" +  
        "Please respond if you can help.",  
        timestamp, senderName, senderMobileNo, senderEmail, latitude, longitude  
      );  
   }  
  
   private boolean sendSmsAlert(String phoneNumber, String message) {  
      try {  
        smsService.sendSms(phoneNumber, message);  
        logger.info("SMS sent successfully to: {}", phoneNumber);  
        return true;  
      } catch (Exception e) {  
        logger.error("Failed to send SMS to {}: {}", phoneNumber, e.getMessage());  
        return false;  
      }  
   }  
  
   private boolean sendEmailAlert(String userEmail, String senderName, String senderMobileNo,  
                      String senderEmail, double latitude, double longitude) {  
      try {  
        sendEmailToNearby100m.sendEmailAlert(  
           userEmail,  
           "SafeStep - Emergency Alert",  
           senderName,  
           senderMobileNo,  
           senderEmail,  
           latitude,  
           longitude  
        );  
        logger.info("Email sent successfully to: {}", userEmail);  
        return true;  
      } catch (Exception e) {  
        logger.error("Failed to send email to {}: {}", userEmail, e.getMessage());  
        return false;  
      }  
   }  
  
   private String generateResultMessage(int alertsSent, int smsFailures, int emailFailures) {  
      if (alertsSent > 0) {  
        StringBuilder message = new StringBuilder(  
           String.format("Alert sent to %d nearby users", alertsSent));  
          
        if (smsFailures > 0 || emailFailures > 0) {  
           message.append(" (with some delivery failures)");  
        }  
          
        logger.info(message.toString());  
        return message.toString();  
      } else {  
        logger.warn("No alerts were successfully sent to nearby users");  
        return "No alerts sent to nearby users.";  
      }  
   }  
  
   private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {  
      double dLat = Math.toRadians(lat2 - lat1);  
      double dLon = Math.toRadians(lon2 - lon1);  
      double a = Math.sin(dLat/2) * Math.sin(dLat/2) +  
            Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *  
            Math.sin(dLon/2) * Math.sin(dLon/2);  
      double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));  
       
      return EARTH_RADIUS * c;  
   }  
}
