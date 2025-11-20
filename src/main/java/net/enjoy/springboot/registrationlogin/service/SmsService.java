package net.enjoy.springboot.registrationlogin.service;  
  
import net.enjoy.springboot.registrationlogin.dto.SmsRequest;  
import org.springframework.beans.factory.annotation.Autowired;  
import org.springframework.stereotype.Service;  
  
@Service  
public class SmsService {  
  
   private final SmsSender smsSender;  
  
   @Autowired  
   public SmsService(SmsSender smsSender) {  
      this.smsSender = smsSender;  
   }  
  
   public void sendSms(SmsRequest smsRequest) {  
      smsSender.sendSms(smsRequest);  
   }  
  
   public void sendSms(String phoneNumber, String message) {  
      smsSender.sendSms(phoneNumber, message);  
   }  
}
