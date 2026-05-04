package com.carrental.service;

import com.carrental.model.BillingPackage;
import com.carrental.model.Customer;
import com.carrental.model.RentalBookingRequest;
import com.carrental.model.Trip;
import com.carrental.model.Vehicle;
import com.twilio.Twilio;
import com.twilio.exception.ApiException;
import com.twilio.rest.api.v2010.account.Message;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

@Service
public class OwnerSmsService {

    private static final Logger logger = LoggerFactory.getLogger(OwnerSmsService.class);

    private final String accountSid;
    private final String authToken;
    private final String fromNumber;
    private final String ownerNumber;

    public OwnerSmsService(
            @Value("${twilio.account-sid:}") String accountSid,
            @Value("${twilio.auth-token:}") String authToken,
            @Value("${twilio.from-number:}") String fromNumber,
            @Value("${twilio.owner-number:}") String ownerNumber) {
        this.accountSid = accountSid;
        this.authToken = authToken;
        this.fromNumber = fromNumber;
        this.ownerNumber = ownerNumber;
    }

    @PostConstruct
    public void init() {
        if (hasTwilioConfig()) {
            Twilio.init(accountSid, authToken);
        }
    }

    public void sendRentalBookedNotification(Trip trip,
                                             Vehicle vehicle,
                                             Customer customer,
                                             RentalBookingRequest request,
                                             BillingPackage billingPackage,
                                             BigDecimal estimatedPrice) {
        if (!hasTwilioConfig()) {
            logger.info("Twilio is not configured. Skipping SMS for trip {}.", trip.getId());
            return;
        }

        String messageBody = buildMessage(trip, vehicle, customer, request, billingPackage, estimatedPrice);

        try {
            Message.creator(
                            new com.twilio.type.PhoneNumber(ownerNumber),
                            new com.twilio.type.PhoneNumber(fromNumber),
                            messageBody)
                    .create();
            logger.info("Owner SMS sent for trip {}.", trip.getId());
        } catch (ApiException exception) {
            logger.warn("Failed to send owner SMS for trip {}: {}", trip.getId(), exception.getMessage());
        }
    }

    public void sendRentalCompletedNotification(Trip trip,
                                                Vehicle vehicle,
                                                Customer customer,
                                                Integer endOdometer) {
        if (!hasTwilioConfig()) {
            logger.info("Twilio is not configured. Skipping completion SMS for trip {}.", trip.getId());
            return;
        }

        String messageBody = buildCompletionMessage(trip, vehicle, customer, endOdometer);

        try {
            Message.creator(
                            new com.twilio.type.PhoneNumber(ownerNumber),
                            new com.twilio.type.PhoneNumber(fromNumber),
                            messageBody)
                    .create();
            logger.info("Owner completion SMS sent for trip {}.", trip.getId());
        } catch (ApiException exception) {
            logger.warn("Failed to send completion SMS for trip {}: {}", trip.getId(), exception.getMessage());
        }
    }

    private boolean hasTwilioConfig() {
        return isPresent(accountSid) && isPresent(authToken) && isPresent(fromNumber) && isPresent(ownerNumber);
    }

    private boolean isPresent(String value) {
        return value != null && !value.isBlank();
    }

    private String buildMessage(Trip trip,
                                Vehicle vehicle,
                                Customer customer,
                                RentalBookingRequest request,
                                BillingPackage billingPackage,
                                BigDecimal estimatedPrice) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
        return "Kiran Car Rental booking confirmed. " +
                "Trip ID: " + trip.getId() + ". " +
                "Vehicle: " + vehicle.getMake() + " " + vehicle.getModel() + " (" + vehicle.getLicensePlate() + "). " +
                "Customer: " + customer.getName() + ". " +
                "Phone: " + (request.getContactNumber() == null ? "N/A" : request.getContactNumber()) + ". " +
                "Hours: " + request.getRentalHours() + ". " +
                "Package: " + billingPackage.getDurationHours() + "h/" + billingPackage.getIncludedKilometers() + "km. " +
                "Start Odometer: " + request.getStartOdometer() + ". " +
                "Expected Return: " + trip.getEndDateTime().format(formatter) + ". " +
                "Estimated Price: Rs " + estimatedPrice + ".";
    }

    private String buildCompletionMessage(Trip trip,
                                          Vehicle vehicle,
                                          Customer customer,
                                          Integer endOdometer) {
        int distanceTravelled = 0;
        if (trip.getStartOdometer() != null && endOdometer != null) {
            distanceTravelled = Math.max(endOdometer - trip.getStartOdometer(), 0);
        }

        return "Kiran Car Rental booking completed. " +
                "Trip ID: " + trip.getId() + ". " +
                "Vehicle: " + vehicle.getMake() + " " + vehicle.getModel() + " (" + vehicle.getLicensePlate() + "). " +
                "Customer: " + customer.getName() + ". " +
                "Start Odometer: " + trip.getStartOdometer() + ". " +
                "End Odometer: " + endOdometer + ". " +
                "Distance: " + distanceTravelled + " km. " +
                "Closed At: " + trip.getEndDateTime() + ".";
    }
}