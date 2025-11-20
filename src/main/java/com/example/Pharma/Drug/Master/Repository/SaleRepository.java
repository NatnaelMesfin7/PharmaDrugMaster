package com.example.Pharma.Drug.Master.Repository;

import com.example.Pharma.Drug.Master.Entity.Sale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SaleRepository extends JpaRepository<Sale, Long> {
    List<Sale> findBySaleDateBetween(LocalDateTime start, LocalDateTime end);
    @Query("""
            SELECT DISTINCT s FROM Sale s 
            JOIN s.items i 
            WHERE (:start IS NULL OR s.saleDate >= :start)
              AND (:end IS NULL OR s.saleDate <= :end)
              AND (:drugId IS NULL OR i.drug.id = :drugId)
              AND (:userId IS NULL OR s.soldBy.id = :userId)
            ORDER BY s.saleDate DESC
        """)
        List<Sale> filterSalesForAdmin(LocalDateTime start, LocalDateTime end, Long drugId, Long userId);

        @Query("""
            SELECT DISTINCT s FROM Sale s 
            JOIN s.items i 
            WHERE s.soldBy.username = :username
              AND (:start IS NULL OR s.saleDate >= :start)
              AND (:end IS NULL OR s.saleDate <= :end)
              AND (:drugId IS NULL OR i.drug.id = :drugId)
            ORDER BY s.saleDate DESC
        """)
        List<Sale> filterSalesForUser(LocalDateTime start, LocalDateTime end, Long drugId, String username);
}
