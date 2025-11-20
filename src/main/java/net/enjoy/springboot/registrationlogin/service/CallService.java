package net.enjoy.springboot.registrationlogin.service;

import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Call;
import com.twilio.type.PhoneNumber;
import net.enjoy.springboot.registrationlogin.config.TwilioConfiguration;
import net.enjoy.springboot.registrationlogin.entity.CallLog;
import net.enjoy.springboot.registrationlogin.entity.PoliceStation;
import net.enjoy.springboot.registrationlogin.repository.CallRepository;
import net.enjoy.springboot.registrationlogin.repository.PoliceStationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class CallService {
    private static final Logger logger = LoggerFactory.getLogger(CallService.class);
    private final PhoneNumberUtil phoneUtil = PhoneNumberUtil.getInstance();
    
    private final CallRepository callRepository;
    private final TwilioConfiguration twilioConfiguration;
    private final PoliceStationRepository policeStationRepository;

    @Autowired
    public CallService(CallRepository callRepository, 
                      TwilioConfiguration twilioConfiguration, 
                      PoliceStationRepository policeStationRepository) {
        this.callRepository = callRepository;
        this.twilioConfiguration = twilioConfiguration;
        this.policeStationRepository = policeStationRepository;
        Twilio.init(twilioConfiguration.getAccountSid(), twilioConfiguration.getAuthToken());
        logger.info("CallService initialized with Twilio configuration");
    }

    private String formatPhoneNumber(String phoneNumber) {
        try {
            // Parse phone number
            Phonenumber.PhoneNumber number = phoneUtil.parse(phoneNumber, "IN");
            
            if (!phoneUtil.isValidNumber(number)) {
                throw new IllegalArgumentException("Invalid phone number: " + phoneNumber);
            }
            
            // Format to E.164 format (+91XXXXXXXXXX)
            String formattedNumber = phoneUtil.format(number, PhoneNumberUtil.PhoneNumberFormat.E164);
            logger.info("Formatted phone number {} to {}", phoneNumber, formattedNumber);
            return formattedNumber;
            
        } catch (NumberParseException e) {
            logger.error("Error parsing phone number: {}", phoneNumber, e);
            throw new IllegalArgumentException("Invalid phone number format: " + phoneNumber, e);
        }
    }

    public String initiateCall(String toNumber) {
        try {
            String formattedNumber = formatPhoneNumber(toNumber);
            logger.info("Initiating call to: {}", formattedNumber);

            PhoneNumber to = new PhoneNumber(formattedNumber);
            PhoneNumber from = new PhoneNumber(twilioConfiguration.getTrialNumber());
            String twimlUrl = "https://handler.twilio.com/twiml/EH5c8e17cff2ab74802cc4811bb8b6472f";

            Call call = Call.creator(to, from, new URI(twimlUrl)).create();
            logger.info("Call initiated with SID: {}", call.getSid());

            saveCallLog(from.toString(), formattedNumber, call.getSid(), call.getStatus().toString());
            return call.getSid();

        } catch (Exception e) {
            logger.error("Failed to initiate call to: {}", toNumber, e);
            throw new RuntimeException("Failed to initiate call: " + e.getMessage());
        }
    }

    public String initiateCallByLocation(double latitude, double longitude) {
        try {
            logger.info("Finding nearest police station for location: {}, {}", latitude, longitude);
            Optional<PoliceStation> policeStation = policeStationRepository.findNearestPoliceStation(latitude, longitude);

            if (!policeStation.isPresent()) {
                String errorMsg = "No nearby police station found for location";
                logger.error(errorMsg);
                throw new RuntimeException(errorMsg);
            }

            String formattedNumber = formatPhoneNumber(policeStation.get().getMobileNumber());
            policeStation.get().setMobileNumber(formattedNumber); // Update the stored number
            
            logger.info("Found police station: {}, formatted number: {}", 
                       policeStation.get().getArea(), formattedNumber);

            return initiateCall(formattedNumber);

        } catch (Exception e) {
            logger.error("Failed to initiate location-based call", e);
            throw new RuntimeException("Failed to initiate call: " + e.getMessage());
        }
    }

    public void endCall(String callSid) {
        try {
            logger.info("Ending call with SID: {}", callSid);
            Call.updater(callSid).setStatus(Call.UpdateStatus.COMPLETED).update();
            
            Optional<CallLog> callLog = callRepository.findByCallSid(callSid);
            if (callLog.isPresent()) {
                CallLog log = callLog.get();
                log.setStatus("COMPLETED");
                callRepository.save(log);
                logger.info("Call log updated for SID: {}", callSid);
            }
        } catch (Exception e) {
            logger.error("Failed to end call: {}", callSid, e);
            throw new RuntimeException("Failed to end call: " + e.getMessage());
        }
    }

    private void saveCallLog(String fromNumber, String toNumber, String callSid, String status) {
        try {
            CallLog callLog = new CallLog();
            callLog.setFromNumber(fromNumber);
            callLog.setToNumber(toNumber);
            callLog.setCallTime(LocalDateTime.now());
            callLog.setStatus(status);
            callLog.setCallSid(callSid);
            callRepository.save(callLog);
            logger.info("Call log saved for SID: {}", callSid);
        } catch (Exception e) {
            logger.error("Failed to save call log for SID: {}", callSid, e);
        }
    }
}