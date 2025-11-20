package com.example.Pharma.Drug.Master.Controller;

import com.example.Pharma.Drug.Master.Dto.SupplierDto;
import com.example.Pharma.Drug.Master.Entity.Supplier;
import com.example.Pharma.Drug.Master.Service.SupplierService;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@PreAuthorize("hasRole('ADMIN')")
public class SupplierController {

    private final SupplierService supplierService;

    public SupplierController(SupplierService supplierService) {
        this.supplierService = supplierService;
    }

    // ✅ List suppliers
    @GetMapping("/drugsuppliers")
    public String listSuppliers(Model model) {
        model.addAttribute("suppliers", supplierService.findAll());
        return "drugs/supplier-list";
    }

    // ✅ Add form
    @GetMapping("/add_supplier")
    public String addSupplierForm(Model model) {
        model.addAttribute("supplier", new SupplierDto());
        return "drugs/supplier-form";
    }

    // ✅ Save supplier
    @PostMapping("/add_supplier")
    public String saveSupplier(@Valid @ModelAttribute("supplier") SupplierDto dto,
                               BindingResult result) {

        if (result.hasErrors()) {
            return "drugs/supplier-form";
        }

        Supplier s = new Supplier(
                dto.getSupplierName(),
                dto.getContactPerson(),
                dto.getPhone(),
                dto.getEmail(),
                dto.getAddress()
        );

        supplierService.save(s);

        return "redirect:/drugsuppliers";
    }

    // ✅ Edit
    @GetMapping("/update_supplier/{id}")
    public String editSupplier(@PathVariable Long id, Model model) {

        Supplier s = supplierService.findById(id);

        SupplierDto dto = new SupplierDto();
        dto.setId(s.getId());
        dto.setSupplierName(s.getSupplierName());
        dto.setContactPerson(s.getContactPerson());
        dto.setPhone(s.getPhone());
        dto.setEmail(s.getEmail());
        dto.setAddress(s.getAddress());

        model.addAttribute("supplier", dto);
        return "drugs/supplier-form";
    }

    // ✅ Update
    @PostMapping("/update_supplier/{id}")
    public String updateSupplier(@PathVariable Long id,
                                 @Valid @ModelAttribute("supplier") SupplierDto dto,
                                 BindingResult result) {

        if (result.hasErrors()) {
            return "drugs/supplier-form";
        }

        Supplier updated = new Supplier(
                dto.getSupplierName(),
                dto.getContactPerson(),
                dto.getPhone(),
                dto.getEmail(),
                dto.getAddress()
        );

        supplierService.update(id, updated);
        return "redirect:/drugsuppliers";
    }

    // ✅ Delete
    @GetMapping("/delete_supplier/{id}")
    public String deleteSupplier(@PathVariable Long id) {
        supplierService.delete(id);
        return "redirect:/drugsuppliers";
    }
}
