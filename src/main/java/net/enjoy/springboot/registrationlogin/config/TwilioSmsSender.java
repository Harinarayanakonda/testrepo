package net.enjoy.springboot.registrationlogin.config;

import net.enjoy.springboot.registrationlogin.dto.SmsRequest;
import net.enjoy.springboot.registrationlogin.service.SmsSender;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.rest.api.v2010.account.MessageCreator;
import com.twilio.type.PhoneNumber;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber;
import com.google.i18n.phonenumbers.NumberParseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service("twilio")
public class TwilioSmsSender implements SmsSender {

    private static final Logger LOGGER = LoggerFactory.getLogger(TwilioSmsSender.class);
    private final TwilioConfiguration twilioConfiguration;

    @Autowired
    public TwilioSmsSender(TwilioConfiguration twilioConfiguration) {
        this.twilioConfiguration = twilioConfiguration;
        LOGGER.info("Twilio Sender initialized with: AccountSID={}, FromNumber={}",
                twilioConfiguration.getAccountSid(),
                twilioConfiguration.getTrialNumber());
    }

    @Override
    public void sendSms(String phoneNumber, String message) {
        try {
            String formattedNumber = formatPhoneNumber(phoneNumber);
            if (isPhoneNumberValid(formattedNumber)) {
                PhoneNumber to = new PhoneNumber(formattedNumber);
                PhoneNumber from = new PhoneNumber(twilioConfiguration.getTrialNumber());

                LOGGER.info("Sending SMS to: {}", formattedNumber);
                MessageCreator creator = Message.creator(to, from, message);
                Message response = creator.create();

                LOGGER.info("SMS sent successfully. SID: {}, Status: {}",
                        response.getSid(),
                        response.getStatus());
            } else {
                LOGGER.error("Invalid phone number format: {}", phoneNumber);
                throw new IllegalArgumentException("Invalid phone number format: " + phoneNumber);
            }
        } catch (Exception e) {
            LOGGER.error("Failed to send SMS to {}: {}", phoneNumber, e.getMessage());
            throw new RuntimeException("Failed to send SMS: " + e.getMessage());
        }
    }

    private String formatPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Phone number cannot be null or empty");
        }

        // Remove all non-digit characters except '+'
        String cleaned = phoneNumber.replaceAll("[^\\d+]", "");

        // Use libphonenumber to detect the country and add the country code
        PhoneNumberUtil phoneNumberUtil = PhoneNumberUtil.getInstance();
        try {
            // Default region "IN" for India
            Phonenumber.PhoneNumber number = phoneNumberUtil.parse(cleaned, "IN");
            return phoneNumberUtil.format(number, PhoneNumberUtil.PhoneNumberFormat.E164);
        } catch (NumberParseException e) {
            throw new IllegalArgumentException("Invalid phone number format: " + phoneNumber, e);
        }
    }

    private boolean isPhoneNumberValid(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            return false;
        }

        // Use libphonenumber to validate the phone number format
        PhoneNumberUtil phoneNumberUtil = PhoneNumberUtil.getInstance();
        try {
            Phonenumber.PhoneNumber number = phoneNumberUtil.parse(phoneNumber, null); // Region can be provided if needed
            return phoneNumberUtil.isValidNumber(number);
        } catch (NumberParseException e) {
            LOGGER.error("Phone number validation failed: {}, Error: {}", phoneNumber, e.getMessage());
            return false; // Invalid phone number format
        }
    }

    @Override
    public void sendSms(SmsRequest smsRequest) {
        sendSms(smsRequest.getPhoneNumber(), smsRequest.getMessage());
    }
}
