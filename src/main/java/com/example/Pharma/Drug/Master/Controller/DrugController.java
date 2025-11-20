package com.example.Pharma.Drug.Master.Controller;

import com.example.Pharma.Drug.Master.Dto.DrugDto;
import com.example.Pharma.Drug.Master.Entity.Drug;
import com.example.Pharma.Drug.Master.Service.DrugCategoryService;
import com.example.Pharma.Drug.Master.Service.DrugService;
import com.example.Pharma.Drug.Master.Service.SupplierService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/drugs")
public class DrugController {

    private final DrugService drugService;
    private final DrugCategoryService categoryService;
    private final SupplierService supplierService;

    @Autowired
    public DrugController(DrugService drugService,
                          DrugCategoryService categoryService,
                          SupplierService supplierService) {
        this.drugService = drugService;
        this.categoryService = categoryService;
        this.supplierService = supplierService;
    }

    // list
    @GetMapping
    public String listDrugs(Model model, @RequestParam(required = false) String success) {
        List<Drug> drugs = drugService.getAllDrugs();
        model.addAttribute("drugs", drugs);
        model.addAttribute("outOfStock", drugService.getOutOfStockDrugs());
        model.addAttribute("lowStock", drugService.getLowStockDrugs());
        model.addAttribute("expired", drugService.getExpiredDrugs());
        if (success != null) model.addAttribute("successMessage", success);
        return "drugs/manage-drugs";
    }

    // show add form
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("drug", new DrugDto());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("suppliers", supplierService.findAll());
        return "drugs/add-drug";
    }

    // save (create)
    @PostMapping("/save")
    public String saveDrug(@ModelAttribute("drug") @Valid DrugDto dto,
                           BindingResult result,
                           Model model) {

        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("suppliers", supplierService.findAll());

        if (result.hasErrors()) {
            return "drugs/add-drug";
        }

        try {
            drugService.saveDrug(dto);
            return "redirect:/drugs?success=Drug added successfully";
        } catch (RuntimeException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "drugs/add-drug";
        }
    }

    // edit
    @GetMapping("/edit/{id}")
    public String editDrugForm(@PathVariable Long id, Model model) {
        Drug drug = drugService.findById(id);

        DrugDto dto = new DrugDto();
        dto.setId(drug.getId());
        dto.setName(drug.getDrugName());
        dto.setDrugCode(drug.getDrugCode());
        dto.setBatchNumber(drug.getBatchNumber());
        dto.setManufacturer(drug.getManufacturer());
        dto.setManufactureDate(drug.getManufactureDate());
        dto.setExpiryDate(drug.getExpiryDate());
        dto.setCategoryId(drug.getCategory() != null ? drug.getCategory().getId() : null);
        dto.setSupplierId(drug.getSupplier() != null ? drug.getSupplier().getId() : null);
        dto.setQuantity(drug.getQuantityInStock());
        dto.setPrice(drug.getPricePerUnit());

        model.addAttribute("drug", dto);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("suppliers", supplierService.findAll());
        return "drugs/add-drug";
    }

    // update
    @PostMapping("/update/{id}")
    public String updateDrug(@PathVariable Long id,
                             @ModelAttribute("drug") @Valid DrugDto dto,
                             BindingResult result,
                             Model model) {

        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("suppliers", supplierService.findAll());

        if (result.hasErrors()) {
            return "drugs/add-drug";
        }

        try {
            drugService.updateDrug(id, dto);
            return "redirect:/drugs?success=Drug updated successfully";
        } catch (RuntimeException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "drugs/add-drug";
        }
    }

    // delete
    @GetMapping("/delete/{id}")
    public String deleteDrug(@PathVariable Long id) {
        drugService.deleteDrug(id);
        return "redirect:/drugs?success=Drug deleted successfully";
    }
    
 // ✅ Show restock form
    @GetMapping("/restock/{id}")
    public String showRestockForm(@PathVariable Long id, Model model) {
        Drug drug = drugService.findById(id);
        model.addAttribute("drug", drug);
        return "drugs/restock-drug";
    }

    // ✅ Handle restock update
    @PostMapping("/restock/{id}")
    public String restockDrug(@PathVariable Long id,
                              @RequestParam("quantityToAdd") Integer qty,
                              Model model) {

        try {
            drugService.restockDrug(id, qty);
            return "redirect:/drugs?success=Drug restocked successfully";
        } catch (RuntimeException e) {
            model.addAttribute("errorMessage", e.getMessage());
            Drug drug = drugService.findById(id);
            model.addAttribute("drug", drug);
            return "drugs/restock-drug";
        }
    }

}
