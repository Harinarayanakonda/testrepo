package net.enjoy.springboot.registrationlogin.service;

import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber.PhoneNumber;
import org.springframework.stereotype.Service;

@Service
public class PhoneNumberService {
    private final PhoneNumberUtil phoneUtil = PhoneNumberUtil.getInstance();

    public String formatNumber(String phoneNumber) {
        try {
            PhoneNumber number = phoneUtil.parse(phoneNumber, "IN");
            if (!phoneUtil.isValidNumber(number)) {
                throw new IllegalArgumentException("Invalid phone number: " + phoneNumber);
            }
            return phoneUtil.format(number, PhoneNumberUtil.PhoneNumberFormat.E164);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid phone number format", e);
        }
    }
}