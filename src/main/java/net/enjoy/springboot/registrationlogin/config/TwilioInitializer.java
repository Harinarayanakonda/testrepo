package net.enjoy.springboot.registrationlogin.config;

import com.twilio.Twilio;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import jakarta.annotation.PostConstruct;

@Configuration
public class TwilioInitializer {

    private final static Logger LOGGER = LoggerFactory.getLogger(TwilioInitializer.class);
    private final TwilioConfiguration twilioConfiguration;

    @Autowired
    public TwilioInitializer(TwilioConfiguration twilioConfiguration) {
        this.twilioConfiguration = twilioConfiguration;
    }

    @PostConstruct
    public void initTwilio() {
        try {
            LOGGER.info("Starting Twilio initialization...");
            LOGGER.info("Account SID: {}", twilioConfiguration.getAccountSid());
            LOGGER.info("Trial Number: {}", twilioConfiguration.getTrialNumber());
            
            Twilio.init(
                twilioConfiguration.getAccountSid(),
                twilioConfiguration.getAuthToken()
            );

            LOGGER.info("Twilio initialized successfully");

        } catch (Exception e) {
            LOGGER.error("Error initializing Twilio: {}", e.getMessage(), e);
            throw new RuntimeException("Could not initialize Twilio", e);
        }
    }
}