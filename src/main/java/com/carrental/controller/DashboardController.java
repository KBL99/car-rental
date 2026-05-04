package com.carrental.controller;

import com.carrental.model.BillingPackage;
import com.carrental.model.AdminPricingForm;
import com.carrental.model.CompanyProfile;
import com.carrental.model.Customer;
import com.carrental.model.RentalBookingRequest;
import com.carrental.model.Trip;
import com.carrental.repository.BillingPackageRepository;
import com.carrental.repository.CompanyProfileRepository;
import com.carrental.repository.CustomerRepository;
import com.carrental.repository.TripRepository;
import com.carrental.repository.VehicleRepository;
import com.carrental.service.RentalService;
import com.carrental.viewmodel.ActiveRentalView;
import com.carrental.viewmodel.DashboardTripView;
import com.carrental.viewmodel.DashboardVehicleView;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.List;

@Controller
public class DashboardController {

    private final CompanyProfileRepository companyProfileRepository;
    private final VehicleRepository vehicleRepository;
    private final CustomerRepository customerRepository;
    private final TripRepository tripRepository;
    private final BillingPackageRepository billingPackageRepository;
    private final RentalService rentalService;

    public DashboardController(CompanyProfileRepository companyProfileRepository,
                               VehicleRepository vehicleRepository,
                               CustomerRepository customerRepository,
                               TripRepository tripRepository,
                               BillingPackageRepository billingPackageRepository,
                               RentalService rentalService) {
        this.companyProfileRepository = companyProfileRepository;
        this.vehicleRepository = vehicleRepository;
        this.customerRepository = customerRepository;
        this.tripRepository = tripRepository;
        this.billingPackageRepository = billingPackageRepository;
        this.rentalService = rentalService;
    }

    @GetMapping({"/", "/dashboard"})
    public String intro(Model model) {
        prepareCommonModel(model);
        model.addAttribute("availableVehicleCount", vehicleRepository.findAvailableVehicles().size());
        model.addAttribute("activeRentalCount", tripRepository.findActiveTrips().size());
        model.addAttribute("completedTripCount", completedTrips().size());
        return "intro";
    }

    @GetMapping("/book-car")
    public String bookCar(Model model, HttpSession session) {
        prepareCommonModel(model);
        model.addAttribute("bookingRequest", new RentalBookingRequest());
        model.addAttribute("availableVehicleOptions", vehicleRepository.findAvailableVehicles());
        model.addAttribute("estimatedHourlyRate", estimateHourlyRate(defaultBillingPackage()));
        model.addAttribute("adminLoggedIn", isAdminLoggedIn(session));
        model.addAttribute("pricingForm", toForm(defaultBillingPackage()));
        return "book-car";
    }

    @GetMapping("/active-rentals")
    public String activeRentals(Model model) {
        prepareCommonModel(model);
        model.addAttribute("activeRentals", tripRepository.findActiveTrips().stream().map(this::toActiveRentalView).toList());
        model.addAttribute("availableVehicleCount", vehicleRepository.findAvailableVehicles().size());
        model.addAttribute("activeRentalCount", tripRepository.findActiveTrips().size());
        return "active-rentals";
    }

    @GetMapping("/completed-rentals")
    public String completedRentals(Model model) {
        prepareCommonModel(model);
        model.addAttribute("completedTrips", completedTrips());
        model.addAttribute("completedTripCount", completedTrips().size());
        return "completed-rentals";
    }

    @PostMapping("/rentals/book")
    public String bookRental(@ModelAttribute RentalBookingRequest bookingRequest, RedirectAttributes redirectAttributes) {
        try {
            Trip trip = rentalService.bookRental(bookingRequest);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Rental booked successfully for trip " + trip.getId() + ". SMS sent to the owner.");
        } catch (IllegalArgumentException | IllegalStateException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
        }
        return "redirect:/book-car";
    }

    @PostMapping("/rentals/{tripId}/complete")
    public String completeRental(@PathVariable String tripId,
                                 @RequestParam Integer endOdometer,
                                 RedirectAttributes redirectAttributes) {
        try {
            rentalService.completeRental(tripId, endOdometer);
            redirectAttributes.addFlashAttribute("successMessage", "Rental closed successfully and vehicle is available again.");
        } catch (IllegalArgumentException | IllegalStateException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
        }
        return "redirect:/active-rentals";
    }

    @PostMapping("/book-car/pricing")
    public String updateBookingPagePricing(@ModelAttribute AdminPricingForm pricingForm,
                                           HttpSession session,
                                           RedirectAttributes redirectAttributes) {
        if (!isAdminLoggedIn(session)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please sign in as admin to edit pricing.");
            return "redirect:/admin/login";
        }

        if (pricingForm.getDurationHours() == null || pricingForm.getDurationHours() < 1
                || pricingForm.getIncludedKilometers() == null || pricingForm.getIncludedKilometers() < 1
                || pricingForm.getPrice() == null || pricingForm.getPrice().compareTo(BigDecimal.ONE) < 0
                || pricingForm.getPackageName() == null || pricingForm.getPackageName().isBlank()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please fill out all pricing fields correctly.");
            return "redirect:/book-car";
        }

        BillingPackage billingPackage = defaultBillingPackage();
        billingPackage.setPackageName(pricingForm.getPackageName());
        billingPackage.setDurationHours(pricingForm.getDurationHours());
        billingPackage.setIncludedKilometers(pricingForm.getIncludedKilometers());
        billingPackage.setPrice(pricingForm.getPrice());
        billingPackageRepository.save(billingPackage);

        redirectAttributes.addFlashAttribute("successMessage", "Pricing updated successfully from the booking page.");
        return "redirect:/book-car";
    }

    private void prepareCommonModel(Model model) {
        CompanyProfile companyProfile = companyProfileRepository.findCurrent()
                .orElseGet(() -> new CompanyProfile(null, "Kiran Car Rental", "Doddabelle, Kengeri, Bangalore 560060"));

        BillingPackage billingPackage = defaultBillingPackage();

        model.addAttribute("companyProfile", companyProfile);
        model.addAttribute("billingPackage", billingPackage);
        model.addAttribute("availableVehicleCount", vehicleRepository.findAvailableVehicles().size());
        model.addAttribute("activeRentalCount", tripRepository.findActiveTrips().size());
        model.addAttribute("completedTripCount", completedTrips().size());
        model.addAttribute("availableVehicles", vehicleRepository.findAvailableVehicles().stream()
                .map(vehicle -> new DashboardVehicleView(vehicle.getMake(), vehicle.getModel(), vehicle.getLicensePlate(), vehicle.isAvailable()))
                .toList());
        model.addAttribute("recentTrips", tripRepository.findRecentTrips(5).stream().map(this::toDashboardTripView).toList());
    }

    private BillingPackage defaultBillingPackage() {
        return billingPackageRepository.findDefaultPackage()
                .orElseGet(() -> new BillingPackage(null, "Standard 12 Hour Package", 12, 100, BigDecimal.valueOf(4000)));
    }

    private List<DashboardTripView> completedTrips() {
        return tripRepository.findAll().stream()
                .filter(trip -> trip.getEndOdometer() != null)
                .map(this::toDashboardTripView)
                .toList();
    }

    private DashboardTripView toDashboardTripView(Trip trip) {
        String vehicleDisplayName = vehicleRepository.findById(trip.getVehicleId())
                .map(vehicle -> vehicle.getMake() + " " + vehicle.getModel() + " • " + vehicle.getLicensePlate())
                .orElse("Unknown Vehicle");
        String customerName = customerRepository.findById(trip.getCustomerId())
                .map(Customer::getName)
                .orElse("Unknown Customer");
        int distanceTravelled = 0;
        if (trip.getStartOdometer() != null && trip.getEndOdometer() != null) {
            distanceTravelled = Math.max(trip.getEndOdometer() - trip.getStartOdometer(), 0);
        }

        return new DashboardTripView(vehicleDisplayName,
                customerName,
                trip.getStartDateTime(),
                trip.getEndDateTime(),
                distanceTravelled,
                trip.getBasePackagePrice());
    }

    private ActiveRentalView toActiveRentalView(Trip trip) {
        BillingPackage billingPackage = defaultBillingPackage();
        String vehicleDisplayName = vehicleRepository.findById(trip.getVehicleId())
                .map(vehicle -> vehicle.getMake() + " " + vehicle.getModel() + " • " + vehicle.getLicensePlate())
                .orElse("Unknown Vehicle");
        String customerName = customerRepository.findById(trip.getCustomerId())
                .map(Customer::getName)
                .orElse("Unknown Customer");
        int rentalHours = trip.getStartDateTime() != null && trip.getEndDateTime() != null
                ? (int) java.time.Duration.between(trip.getStartDateTime(), trip.getEndDateTime()).toHours()
                : billingPackage.getDurationHours();
        if (rentalHours < 1) {
            rentalHours = billingPackage.getDurationHours();
        }

        return new ActiveRentalView(
                trip.getId(),
                vehicleDisplayName,
                customerName,
                trip.getStartDateTime(),
                trip.getEndDateTime(),
                rentalHours,
                trip.getBasePackagePrice());
    }

    private BigDecimal estimateHourlyRate(BillingPackage billingPackage) {
        return billingPackage.getPrice().divide(BigDecimal.valueOf(billingPackage.getDurationHours()), 0, java.math.RoundingMode.HALF_UP);
    }

    private AdminPricingForm toForm(BillingPackage billingPackage) {
        AdminPricingForm form = new AdminPricingForm();
        form.setPackageName(billingPackage.getPackageName());
        form.setDurationHours(billingPackage.getDurationHours());
        form.setIncludedKilometers(billingPackage.getIncludedKilometers());
        form.setPrice(billingPackage.getPrice());
        return form;
    }

    private boolean isAdminLoggedIn(HttpSession session) {
        Object adminLoggedIn = session.getAttribute("ADMIN_LOGGED_IN");
        return adminLoggedIn instanceof Boolean && (Boolean) adminLoggedIn;
    }
}
