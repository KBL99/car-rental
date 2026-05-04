package com.carrental.controller;

import com.carrental.model.AdminLoginRequest;
import com.carrental.model.AdminPricingForm;
import com.carrental.model.BillingPackage;
import com.carrental.repository.BillingPackageRepository;
import com.carrental.service.AdminAuthService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AdminAuthService adminAuthService;
    private final BillingPackageRepository billingPackageRepository;

    public AdminController(AdminAuthService adminAuthService, BillingPackageRepository billingPackageRepository) {
        this.adminAuthService = adminAuthService;
        this.billingPackageRepository = billingPackageRepository;
    }

    @GetMapping("/login")
    public String loginPage(Model model) {
        model.addAttribute("loginRequest", new AdminLoginRequest());
        model.addAttribute("credentialsConfigured", adminAuthService.isConfigured());
        return "admin-login";
    }

    @PostMapping("/login")
    public String login(@ModelAttribute AdminLoginRequest loginRequest,
                        HttpSession session,
                        RedirectAttributes redirectAttributes) {
        if (!adminAuthService.isConfigured()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Admin credentials are not configured in .env yet.");
            return "redirect:/admin/login";
        }

        if (adminAuthService.authenticate(loginRequest.getUsername(), loginRequest.getPassword())) {
            session.setAttribute("ADMIN_LOGGED_IN", true);
            redirectAttributes.addFlashAttribute("successMessage", "Admin login successful.");
            return "redirect:/admin";
        }

        redirectAttributes.addFlashAttribute("errorMessage", "Invalid admin username or password.");
        return "redirect:/admin/login";
    }

    @GetMapping
    public String adminHome(Model model, HttpSession session) {
        Object adminDashboardOpened = session.getAttribute("ADMIN_DASHBOARD_OPENED");
        if (adminDashboardOpened instanceof Boolean && (Boolean) adminDashboardOpened) {
            session.removeAttribute("ADMIN_DASHBOARD_OPENED");
            return "redirect:/";
        }

        session.setAttribute("ADMIN_DASHBOARD_OPENED", true);
        BillingPackage billingPackage = currentPackage();
        model.addAttribute("pricingForm", toForm(billingPackage));
        model.addAttribute("billingPackage", billingPackage);
        return "admin-dashboard";
    }

    @PostMapping("/pricing")
    public String updatePricing(@ModelAttribute AdminPricingForm pricingForm, RedirectAttributes redirectAttributes) {
        if (pricingForm.getDurationHours() == null || pricingForm.getDurationHours() < 1
                || pricingForm.getIncludedKilometers() == null || pricingForm.getIncludedKilometers() < 1
                || pricingForm.getPrice() == null || pricingForm.getPrice().compareTo(BigDecimal.ONE) < 0
                || pricingForm.getPackageName() == null || pricingForm.getPackageName().isBlank()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please fill out all pricing fields correctly.");
            return "redirect:/admin";
        }

        BillingPackage billingPackage = currentPackage();
        billingPackage.setPackageName(pricingForm.getPackageName());
        billingPackage.setDurationHours(pricingForm.getDurationHours());
        billingPackage.setIncludedKilometers(pricingForm.getIncludedKilometers());
        billingPackage.setPrice(pricingForm.getPrice());
        billingPackageRepository.save(billingPackage);

        redirectAttributes.addFlashAttribute("successMessage", "Pricing logic updated successfully.");
        return "redirect:/admin";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/admin/login";
    }

    private BillingPackage currentPackage() {
        return billingPackageRepository.findDefaultPackage()
                .orElseGet(() -> billingPackageRepository.save(
                        new BillingPackage(null, "Standard 12 Hour Package", 12, 100, BigDecimal.valueOf(4000))));
    }

    private AdminPricingForm toForm(BillingPackage billingPackage) {
        AdminPricingForm form = new AdminPricingForm();
        form.setPackageName(billingPackage.getPackageName());
        form.setDurationHours(billingPackage.getDurationHours());
        form.setIncludedKilometers(billingPackage.getIncludedKilometers());
        form.setPrice(billingPackage.getPrice());
        return form;
    }
}