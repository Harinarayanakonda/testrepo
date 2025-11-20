package net.enjoy.springboot.registrationlogin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import net.enjoy.springboot.registrationlogin.config.TwilioConfiguration;

@SpringBootApplication
@EnableConfigurationProperties(TwilioConfiguration.class) 
@EnableJpaRepositories(basePackages = "net.enjoy.springboot.registrationlogin.repository")
@EntityScan(basePackages = "net.enjoy.springboot.registrationlogin.entity")
public class RegistrationLoginApplication {

    public static void main(String[] args) {
        SpringApplication.run(RegistrationLoginApplication.class, args);
    }
}
