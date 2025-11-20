package com.example.Pharma.Drug.Master.Repository;

import com.example.Pharma.Drug.Master.Entity.Drug;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DrugRepository extends JpaRepository<Drug, Long> {
    boolean existsByDrugCode(String drugCode);
    
    List<Drug> findByDrugNameContainingIgnoreCaseOrDrugCodeContainingIgnoreCase(String name, String code);
    List<Drug> findByQuantityInStockLessThanEqual(int threshold);
    List<Drug> findByQuantityInStockGreaterThanAndQuantityInStockLessThanEqual(int min, int max);
    List<Drug> findByExpiryDateAfter(LocalDate date);

}



