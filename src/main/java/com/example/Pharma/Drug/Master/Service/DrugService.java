package com.example.Pharma.Drug.Master.Service;

import com.example.Pharma.Drug.Master.Dto.DrugDto;
import com.example.Pharma.Drug.Master.Entity.Drug;
import com.example.Pharma.Drug.Master.Entity.DrugCategory;
import com.example.Pharma.Drug.Master.Entity.Supplier;
import com.example.Pharma.Drug.Master.Repository.DrugCategoryRepository;
import com.example.Pharma.Drug.Master.Repository.DrugRepository;
import com.example.Pharma.Drug.Master.Repository.SupplierRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class DrugService {

    private final DrugRepository drugRepository;
    private final DrugCategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;

    @Autowired
    public DrugService(DrugRepository drugRepository,
                       DrugCategoryRepository categoryRepository,
                       SupplierRepository supplierRepository) {
        this.drugRepository = drugRepository;
        this.categoryRepository = categoryRepository;
        this.supplierRepository = supplierRepository;
    }

    // list
    public List<Drug> getAllDrugs() {
        return drugRepository.findAll();
    }
    
    public List<Drug> getNonExpiredDrugs() {
        LocalDate today = LocalDate.now();
        return drugRepository.findByExpiryDateAfter(today);
    }

    // save new
    public Drug saveDrug(DrugDto dto) {
        if (drugRepository.existsByDrugCode(dto.getDrugCode())) {
            throw new RuntimeException("Drug code already exists: " + dto.getDrugCode());
        }

        DrugCategory category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found with ID: " + dto.getCategoryId()));

        Supplier supplier = supplierRepository.findById(dto.getSupplierId())
                .orElseThrow(() -> new RuntimeException("Supplier not found with ID: " + dto.getSupplierId()));

        Drug drug = new Drug();
        drug.setDrugCode(dto.getDrugCode());
        drug.setDrugName(dto.getName());
        drug.setBatchNumber(dto.getBatchNumber());
        drug.setManufacturer(dto.getManufacturer());
        drug.setManufactureDate(dto.getManufactureDate());
        drug.setExpiryDate(dto.getExpiryDate());
        drug.setCategory(category);
        drug.setSupplier(supplier);
        drug.setQuantityInStock(dto.getQuantity());
        drug.setPricePerUnit(dto.getPrice());

        return drugRepository.save(drug);
    }

    // update
    public Drug updateDrug(Long id, DrugDto dto) {
        Drug drug = drugRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Drug not found with ID: " + id));

        // if changing code ensure uniqueness (and it's not the same as other)
        if (!drug.getDrugCode().equals(dto.getDrugCode()) && drugRepository.existsByDrugCode(dto.getDrugCode())) {
            throw new RuntimeException("Drug code already exists: " + dto.getDrugCode());
        }

        DrugCategory category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found with ID: " + dto.getCategoryId()));

        Supplier supplier = supplierRepository.findById(dto.getSupplierId())
                .orElseThrow(() -> new RuntimeException("Supplier not found with ID: " + dto.getSupplierId()));

        drug.setDrugCode(dto.getDrugCode());
        drug.setDrugName(dto.getName());
        drug.setBatchNumber(dto.getBatchNumber());
        drug.setManufacturer(dto.getManufacturer());
        drug.setManufactureDate(dto.getManufactureDate());
        drug.setExpiryDate(dto.getExpiryDate());
        drug.setCategory(category);
        drug.setSupplier(supplier);
        drug.setQuantityInStock(dto.getQuantity());
        drug.setPricePerUnit(dto.getPrice());

        return drugRepository.save(drug);
    }

    public void deleteDrug(Long id) {
        drugRepository.deleteById(id);
    }

    public Drug findById(Long id) {
        return drugRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Drug not found with ID: " + id));
    }
    
    public Drug saveEntity(Drug drug) {
        return drugRepository.save(drug);
    }
    
    public Drug restockDrug(Long id, Integer quantityToAdd) {

        if (quantityToAdd <= 0) {
            throw new RuntimeException("Quantity to add must be greater than 0");
        }

        Drug drug = drugRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Drug not found with ID: " + id));

        int updatedQuantity = drug.getQuantityInStock() + quantityToAdd;
        drug.setQuantityInStock(updatedQuantity);

        return drugRepository.save(drug);
    }
    
    public List<Drug> searchByNameOrCode(String query) {
        return drugRepository.findByDrugNameContainingIgnoreCaseOrDrugCodeContainingIgnoreCase(query, query);
    }
    
    public Optional<Drug> getDrugById(Long id) {
        return drugRepository.findById(id);
    }

    public List<Drug> getOutOfStockDrugs() {
        return drugRepository.findByQuantityInStockLessThanEqual(0);
    }

    public List<Drug> getLowStockDrugs() {
        return drugRepository.findByQuantityInStockGreaterThanAndQuantityInStockLessThanEqual(0, 10); // customize threshold
    }
    
    public List<Drug> getExpiredDrugs() {
        LocalDate today = LocalDate.now();
        return drugRepository.findAll().stream()
                .filter(drug -> drug.getExpiryDate().isBefore(today))
                .toList();
    }

}
