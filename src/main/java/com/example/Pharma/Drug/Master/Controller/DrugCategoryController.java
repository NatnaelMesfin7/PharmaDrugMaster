package com.example.Pharma.Drug.Master.Controller;

import com.example.Pharma.Drug.Master.Dto.DrugCategoryDto;
import com.example.Pharma.Drug.Master.Entity.DrugCategory;
import com.example.Pharma.Drug.Master.Service.DrugCategoryService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@PreAuthorize("hasRole('ADMIN')")
public class DrugCategoryController {

	@Autowired
    private DrugCategoryService categoryService;

    public DrugCategoryController(DrugCategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // ✅ List categories
    @GetMapping("/drugcategories")
    public String listCategories(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        return "drugs/category-list";
    }

    // ✅ Add form
    @GetMapping("/add_drugcategory")
    public String addCategoryForm(Model model) {
        model.addAttribute("category", new DrugCategoryDto());
        return "drugs/category-form";
    }

    // ✅ Save new category
    @PostMapping("/add_drugcategory")
    public String saveCategory(@Valid @ModelAttribute("category") DrugCategoryDto dto,
                               BindingResult result,
                               Model model) {

        if (result.hasErrors()) {
            return "drugs/category-form";
        }

        DrugCategory category = new DrugCategory(dto.getName(), dto.getDescription());
        categoryService.save(category);

        model.addAttribute("successMessage", "Category added successfully.");
        return "redirect:/drugcategories";
    }

    // ✅ Edit form
    @GetMapping("/edit_drugcategory/{id}")
    public String editCategory(@PathVariable Long id, Model model) {
        DrugCategory category = categoryService.findById(id);

        DrugCategoryDto dto = new DrugCategoryDto();
        dto.setId(category.getId());
        dto.setName(category.getName());
        dto.setDescription(category.getDescription());

        model.addAttribute("category", dto);
        return "drugs/category-form";
    }

    // ✅ Update
    @PostMapping("/edit_drugcategory/{id}")
    public String updateCategory(@PathVariable Long id,
                                 @Valid @ModelAttribute("category") DrugCategoryDto dto,
                                 BindingResult result,
                                 Model model) {

        if (result.hasErrors()) {
            return "drugs/category-form";
        }

        DrugCategory updated = new DrugCategory(dto.getName(), dto.getDescription());
        categoryService.update(id, updated);

        return "redirect:/drugcategories";
    }

    // ✅ Delete
    @GetMapping("/delete_drugcategory/{id}")
    public String deleteCategory(@PathVariable Long id) {
        categoryService.delete(id);
        return "redirect:/drugcategories";
    }
}
