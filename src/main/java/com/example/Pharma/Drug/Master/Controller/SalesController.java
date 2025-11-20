package com.example.Pharma.Drug.Master.Controller;

import com.example.Pharma.Drug.Master.Dto.CartItemDto;
import com.example.Pharma.Drug.Master.Dto.DrugDto;
import com.example.Pharma.Drug.Master.Entity.Drug;
import com.example.Pharma.Drug.Master.Service.DrugService;
import com.example.Pharma.Drug.Master.Service.SaleService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/sales")
public class SalesController {

    private final DrugService drugService;
    private final SaleService saleService;

    public SalesController(DrugService drugService, SaleService saleService) {
        this.drugService = drugService;
        this.saleService = saleService;
    }

    // ✅ Display sales page
    @GetMapping
    public String salesPage(Model model, HttpSession session,
                            @RequestParam(required = false) String success,
                            @RequestParam(required = false) String error,
                            @RequestParam(required = false) String search) {

        List<Drug> drugs = drugService.getNonExpiredDrugs();

        // ✅ Convert to DTOs
        List<DrugDto> drugDtos = drugs.stream().map(drug -> {
            DrugDto dto = new DrugDto();
            dto.setId(drug.getId());
            dto.setName(drug.getDrugName());
            dto.setDrugCode(drug.getDrugCode());
            dto.setBatchNumber(drug.getBatchNumber());
            dto.setManufacturer(drug.getManufacturer());
            dto.setManufactureDate(drug.getManufactureDate());
            dto.setExpiryDate(drug.getExpiryDate());
            dto.setPrice(drug.getPricePerUnit());
            dto.setQuantity(drug.getQuantityInStock());
            dto.setCategoryName(drug.getCategory() != null ? drug.getCategory().getName() : "N/A");
            dto.setSupplierName(drug.getSupplier() != null ? drug.getSupplier().getSupplierName() : "N/A");
            return dto;
        }).toList();

        model.addAttribute("drugs", drugDtos);
        model.addAttribute("searchQuery", search != null ? search : "");
        model.addAttribute("successMessage", success);
        model.addAttribute("errorMessage", error);

        List<CartItemDto> cart = getCart(session);
        model.addAttribute("cart", cart);
        model.addAttribute("cartTotal", cart.stream().mapToDouble(CartItemDto::getSubtotal).sum());
        model.addAttribute("outOfStock", drugService.getOutOfStockDrugs());
        model.addAttribute("lowStock", drugService.getLowStockDrugs());
        model.addAttribute("expired", drugService.getExpiredDrugs());
        return "sales/sales-page";
    }

   

    @PostMapping("/checkout")
    @ResponseBody
	public String checkout(@RequestBody List<CartItemDto> cart, Principal principal) {
    	if (cart == null || cart.isEmpty()) {
    		return "Cart is empty";
    	}
    	if (principal == null) {
    		return "User not authenticated";
    	}

    	try {
    		saleService.completeSale(principal.getName(), cart);
    		return "Sale completed successfully";
    	} catch (RuntimeException e) {
    		return "Error: " + e.getMessage();
    	}
    }


    // ✅ Get cart from session
    @SuppressWarnings("unchecked")
    private List<CartItemDto> getCart(HttpSession session) {
        List<CartItemDto> cart = (List<CartItemDto>) session.getAttribute("cart");
        if (cart == null) {
            cart = new ArrayList<>();
            session.setAttribute("cart", cart);
        }
        return cart;
    }
}
