package com.example.Pharma.Drug.Master.Controller;

import com.example.Pharma.Drug.Master.Entity.Sale;
import com.example.Pharma.Drug.Master.Entity.SaleItem;
import com.example.Pharma.Drug.Master.Service.SalesReportService;
import com.example.Pharma.Drug.Master.Service.UserService;
import com.example.Pharma.Drug.Master.Service.DrugService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;

import java.security.Principal;
import java.time.LocalDate;
import java.util.*;

@Controller
public class SalesReportController {

    private final SalesReportService salesReportService;
    private final UserService userService;
    private final DrugService drugService;

    public SalesReportController(DrugService drugService, SalesReportService salesReportService, UserService userService) {
    	this.drugService = drugService;
    	this.salesReportService = salesReportService;
        this.userService = userService;
    }

    /**
     * Render the Sales Report Page (Thymeleaf)
     */
    @GetMapping("/sales-report")
    public String viewSalesReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Long drugId,
            @RequestParam(required = false) Long userId,
            Principal principal,
            Model model) {

        boolean isAdmin = userService.isAdmin(principal.getName());

        List<Sale> sales = salesReportService.filterSales(startDate, endDate, drugId, userId, isAdmin, principal.getName());
        model.addAttribute("sales", sales);

        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        model.addAttribute("drugId", drugId);
        model.addAttribute("userId", userId);
        model.addAttribute("isAdmin", isAdmin);
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("drugs", salesReportService.getAllDrugs());
        model.addAttribute("outOfStock", drugService.getOutOfStockDrugs());
        model.addAttribute("lowStock", drugService.getLowStockDrugs());
        return "sales/sales-report";
    }

    /**
     * JSON endpoint for AJAX filtering (used by jQuery)
     */
    @GetMapping("/api/sales-report")
    @ResponseBody
    public List<Map<String, Object>> getSalesReportAjax(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Long drugId,
            @RequestParam(required = false) Long userId,
            Principal principal) {

        boolean isAdmin = userService.isAdmin(principal.getName());

        List<Sale> sales = salesReportService.filterSales(startDate, endDate, drugId, userId, isAdmin, principal.getName());
        List<Map<String, Object>> response = new ArrayList<>();

        for (Sale sale : sales) {
            Map<String, Object> saleMap = new HashMap<>();
            saleMap.put("saleDate", sale.getSaleDate() != null ? sale.getSaleDate().toString() : "");
            saleMap.put("totalRevenue", sale.getTotalRevenue());
            saleMap.put("soldBy", sale.getSoldBy() != null ? sale.getSoldBy().getUsername() : "N/A");

            List<Map<String, Object>> itemsList = new ArrayList<>();
            if (sale.getItems() != null) {
                for (SaleItem item : sale.getItems()) {
                    Map<String, Object> itemMap = new HashMap<>();
                    itemMap.put("drugName", item.getDrug() != null ? item.getDrug().getDrugName() : "Unknown");
                    itemMap.put("quantitySold", item.getQuantitySold());
                    itemsList.add(itemMap);
                }
            }

            saleMap.put("items", itemsList);
            response.add(saleMap);
        }

        return response;
    }
}
