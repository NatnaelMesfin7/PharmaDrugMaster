package com.example.Pharma.Drug.Master.Repository;

import com.example.Pharma.Drug.Master.Entity.SaleItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SaleItemRepository extends JpaRepository<SaleItem, Long> {
}
