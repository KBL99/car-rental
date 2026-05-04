package com.carrental;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CarRentalApplication {

    public static void main(String[] args) {
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
        setSystemProperty(dotenv, "APP_COMPANY_NAME", "app.company.name");
        setSystemProperty(dotenv, "APP_COMPANY_ADDRESS", "app.company.address");
        setSystemProperty(dotenv, "TWILIO_ACCOUNT_SID", "twilio.account-sid");
        setSystemProperty(dotenv, "TWILIO_AUTH_TOKEN", "twilio.auth-token");
        setSystemProperty(dotenv, "TWILIO_FROM_NUMBER", "twilio.from-number");
        setSystemProperty(dotenv, "OWNER_PHONE_NUMBER", "twilio.owner-number");
        setSystemProperty(dotenv, "ADMIN_USERNAME", "admin.username");
        setSystemProperty(dotenv, "ADMIN_PASSWORD_HASH", "admin.password-hash");
        SpringApplication.run(CarRentalApplication.class, args);
    }

    private static void setSystemProperty(Dotenv dotenv, String envKey, String propertyKey) {
        String value = dotenv.get(envKey);
        if (value != null && !value.isBlank()) {
            System.setProperty(propertyKey, value);
        }
    }
}