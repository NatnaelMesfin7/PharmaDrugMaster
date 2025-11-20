package com.example.Pharma.Drug.Master.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.example.Pharma.Drug.Master.Service.DrugService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {
	@Autowired
	private DrugService drugService;
    @GetMapping("/dashboard")
    public String redirectDashboard(@AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return "redirect:/users/login";
        }

        // Get user role
        String role = userDetails.getAuthorities().stream()
                .map(auth -> auth.getAuthority())
                .filter(auth -> auth.startsWith("ROLE_"))
                .findFirst()
                .orElse("ROLE_USER");

        // Redirect based on role
        return switch (role) {
            case "ROLE_ADMIN" -> "redirect:/admin/dashboard";
            case "ROLE_PHARMACIST" -> "redirect:/pharmacist/dashboard";
            default -> "redirect:/users/login?unauthorized";
        };
    }

    // ADMIN DASHBOARD
    @GetMapping("/admin/dashboard")
    public String adminDashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        model.addAttribute("username", userDetails.getUsername());
        model.addAttribute("role", "ADMIN");
        return "admin/dashboard";
    }

    // PHARMACIST DASHBOARD
    @GetMapping("/pharmacist/dashboard")
    public String pharmacistDashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        model.addAttribute("username", userDetails.getUsername());
        model.addAttribute("outOfStock", drugService.getOutOfStockDrugs());
        model.addAttribute("lowStock", drugService.getLowStockDrugs());
        model.addAttribute("expired", drugService.getExpiredDrugs());
        model.addAttribute("role", "PHARMACIST");
        return "pharmacist/dashboard";
    }

}
