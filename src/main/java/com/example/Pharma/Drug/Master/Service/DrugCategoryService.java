package com.example.Pharma.Drug.Master.Service;

import com.example.Pharma.Drug.Master.Entity.DrugCategory;
import com.example.Pharma.Drug.Master.Repository.DrugCategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DrugCategoryService {

    private final DrugCategoryRepository categoryRepository;

    public DrugCategoryService(DrugCategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<DrugCategory> findAll() {
        return categoryRepository.findAll();
    }

    public DrugCategory findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found with ID: " + id));
    }

    public DrugCategory save(DrugCategory category) {
        return categoryRepository.save(category);
    }

    public DrugCategory update(Long id, DrugCategory updatedCategory) {
        DrugCategory existing = findById(id);

        existing.setName(updatedCategory.getName());
        existing.setDescription(updatedCategory.getDescription());

        return categoryRepository.save(existing);
    }

    public void delete(Long id) {
        categoryRepository.deleteById(id);
    }
}
