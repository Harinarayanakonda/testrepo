package net.enjoy.springboot.registrationlogin.service;

import net.enjoy.springboot.registrationlogin.dto.SmsRequest;

public interface SmsSender {

    void sendSms(SmsRequest smsRequest);

	void sendSms(String phoneNumber, String fullMessage);
}
