package com.carrental.config;

import com.carrental.model.BillingPackage;
import com.carrental.model.CompanyProfile;
import com.carrental.model.Customer;
import com.carrental.model.Trip;
import com.carrental.model.Vehicle;
import com.carrental.repository.BillingPackageRepository;
import com.carrental.repository.CompanyProfileRepository;
import com.carrental.repository.CustomerRepository;
import com.carrental.repository.TripRepository;
import com.carrental.repository.VehicleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final String COMPANY_NAME = "Kiran Car Rental";
    private static final String COMPANY_ADDRESS = "Doddabelle, Kengeri, Bangalore 560060";

    private final CompanyProfileRepository companyProfileRepository;
    private final CustomerRepository customerRepository;
    private final BillingPackageRepository billingPackageRepository;
    private final VehicleRepository vehicleRepository;
    private final TripRepository tripRepository;

    public DataSeeder(CompanyProfileRepository companyProfileRepository,
                      CustomerRepository customerRepository,
                      BillingPackageRepository billingPackageRepository,
                      VehicleRepository vehicleRepository,
                      TripRepository tripRepository) {
        this.companyProfileRepository = companyProfileRepository;
        this.customerRepository = customerRepository;
        this.billingPackageRepository = billingPackageRepository;
        this.vehicleRepository = vehicleRepository;
        this.tripRepository = tripRepository;
    }

    @Override
    public void run(String... args) {
        CompanyProfile companyProfile = companyProfileRepository.findCurrent().orElse(null);
        if (companyProfile == null
            || !COMPANY_NAME.equalsIgnoreCase(companyProfile.getCompanyName())
            || !COMPANY_ADDRESS.equalsIgnoreCase(companyProfile.getAddress())) {
            companyProfileRepository.save(new CompanyProfile(
                companyProfile == null ? null : companyProfile.getId(),
                COMPANY_NAME,
                COMPANY_ADDRESS));
        }

        if (billingPackageRepository.isEmpty()) {
            billingPackageRepository.save(new BillingPackage(null,
                    "Standard 12 Hour Package",
                    12,
                    100,
                    BigDecimal.valueOf(4000)));
        }

        Customer testCustomer = customerRepository.findByName("Mr. Karnakaran")
                .orElseGet(() -> customerRepository.save(new Customer(null, "Mr. Karnakaran", "9876543210")));

        if (vehicleRepository.isEmpty()) {
            Vehicle innova = vehicleRepository.save(new Vehicle(null, "Toyota", "Innova Crysta", "KA 01 AB 1010", true));
            Vehicle city = vehicleRepository.save(new Vehicle(null, "Honda", "City", "KA 01 AB 2020", true));
            Vehicle carens = vehicleRepository.save(new Vehicle(null, "Kia", "Carens", "KA 01 AB 3030", true));

            if (tripRepository.isEmpty()) {
                tripRepository.save(new Trip(null,
                        innova.getId(),
                        testCustomer.getId(),
                        LocalDateTime.now().minusDays(2).withHour(8).withMinute(0).withSecond(0).withNano(0),
                        LocalDateTime.now().minusDays(2).withHour(20).withMinute(0).withSecond(0).withNano(0),
                        12450,
                        12540,
                        BigDecimal.valueOf(4000)));
            }

            vehicleRepository.save(city);
            vehicleRepository.save(carens);
        } else if (tripRepository.isEmpty() && !vehicleRepository.findAll().isEmpty()) {
            Vehicle vehicle = vehicleRepository.findAll().get(0);
            tripRepository.save(new Trip(null,
                    vehicle.getId(),
                    testCustomer.getId(),
                    LocalDateTime.now().minusDays(1).withHour(9).withMinute(30).withSecond(0).withNano(0),
                    LocalDateTime.now().minusDays(1).withHour(18).withMinute(30).withSecond(0).withNano(0),
                    20400,
                    20472,
                    BigDecimal.valueOf(4000)));
        }
    }
}