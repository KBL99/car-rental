package com.carrental.service;

import com.carrental.model.BillingPackage;
import com.carrental.model.Customer;
import com.carrental.model.RentalBookingRequest;
import com.carrental.model.Trip;
import com.carrental.model.Vehicle;
import com.carrental.repository.BillingPackageRepository;
import com.carrental.repository.CustomerRepository;
import com.carrental.repository.TripRepository;
import com.carrental.repository.VehicleRepository;
import com.carrental.service.OwnerSmsService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class RentalService {

    private final VehicleRepository vehicleRepository;
    private final CustomerRepository customerRepository;
    private final TripRepository tripRepository;
    private final BillingPackageRepository billingPackageRepository;
    private final OwnerSmsService ownerSmsService;

    public RentalService(VehicleRepository vehicleRepository,
                         CustomerRepository customerRepository,
                         TripRepository tripRepository,
                         BillingPackageRepository billingPackageRepository,
                         OwnerSmsService ownerSmsService) {
        this.vehicleRepository = vehicleRepository;
        this.customerRepository = customerRepository;
        this.tripRepository = tripRepository;
        this.billingPackageRepository = billingPackageRepository;
        this.ownerSmsService = ownerSmsService;
    }

    public synchronized Trip bookRental(RentalBookingRequest request) {
        if (request.getVehicleId() == null || request.getVehicleId().isBlank()) {
            throw new IllegalArgumentException("Vehicle is required.");
        }
        if (request.getCustomerName() == null || request.getCustomerName().isBlank()) {
            throw new IllegalArgumentException("Customer name is required.");
        }
        if (request.getRentalHours() == null || request.getRentalHours() < 1) {
            throw new IllegalArgumentException("Rental hours must be at least 1.");
        }
        if (request.getStartOdometer() == null || request.getStartOdometer() < 0) {
            throw new IllegalArgumentException("Start odometer is required.");
        }

        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
                .orElseThrow(() -> new IllegalArgumentException("Selected vehicle was not found."));
        if (!vehicle.isAvailable()) {
            throw new IllegalArgumentException("Selected vehicle is no longer available.");
        }

        Customer customer = customerRepository.findByName(request.getCustomerName())
                .filter(existing -> request.getContactNumber() == null || request.getContactNumber().isBlank()
                        || existing.getContactNumber() == null
                        || existing.getContactNumber().equals(request.getContactNumber()))
                .orElseGet(() -> customerRepository.save(new Customer(null, request.getCustomerName(), request.getContactNumber())));

        BillingPackage billingPackage = billingPackageRepository.findDefaultPackage()
                .orElseThrow(() -> new IllegalStateException("Default billing package is not configured."));

        LocalDateTime startDateTime = LocalDateTime.now().withSecond(0).withNano(0);
        LocalDateTime expectedReturnDateTime = startDateTime.plusHours(request.getRentalHours());
        BigDecimal estimatedPrice = estimatePrice(request.getRentalHours(), billingPackage);

        Trip trip = new Trip();
        trip.setId(UUID.randomUUID().toString());
        trip.setVehicleId(vehicle.getId());
        trip.setCustomerId(customer.getId());
        trip.setStartDateTime(startDateTime);
        trip.setEndDateTime(expectedReturnDateTime);
        trip.setStartOdometer(request.getStartOdometer());
        trip.setEndOdometer(null);
        trip.setBasePackagePrice(estimatedPrice);

        tripRepository.save(trip);
        vehicle.setAvailable(false);
        vehicleRepository.save(vehicle);
        ownerSmsService.sendRentalBookedNotification(trip, vehicle, customer, request, billingPackage, estimatedPrice);
        return trip;
    }

    public synchronized Trip completeRental(String tripId, Integer endOdometer) {
        if (tripId == null || tripId.isBlank()) {
            throw new IllegalArgumentException("Trip id is required.");
        }
        if (endOdometer == null || endOdometer < 0) {
            throw new IllegalArgumentException("End odometer is required.");
        }

        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new IllegalArgumentException("Rental record was not found."));
        if (trip.getEndOdometer() != null) {
            throw new IllegalArgumentException("This rental is already closed.");
        }

        Vehicle vehicle = vehicleRepository.findById(trip.getVehicleId())
                .orElseThrow(() -> new IllegalStateException("Vehicle linked to the rental no longer exists."));
        Customer customer = customerRepository.findById(trip.getCustomerId())
            .orElseThrow(() -> new IllegalStateException("Customer linked to the rental no longer exists."));

        trip.setEndDateTime(LocalDateTime.now().withSecond(0).withNano(0));
        trip.setEndOdometer(endOdometer);
        tripRepository.update(trip);

        vehicle.setAvailable(true);
        vehicleRepository.save(vehicle);
        ownerSmsService.sendRentalCompletedNotification(trip, vehicle, customer, endOdometer);
        return trip;
    }

    public BigDecimal estimatePrice(int rentalHours, BillingPackage billingPackage) {
        int packageCount = (int) Math.ceil((double) rentalHours / billingPackage.getDurationHours());
        if (packageCount < 1) {
            packageCount = 1;
        }
        return billingPackage.getPrice()
                .multiply(BigDecimal.valueOf(packageCount))
                .setScale(0, RoundingMode.HALF_UP);
    }
}