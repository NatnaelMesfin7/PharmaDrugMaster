package com.example.Pharma.Drug.Master.Service;

import com.example.Pharma.Drug.Master.Entity.Drug;
import com.example.Pharma.Drug.Master.Entity.Sale;
import com.example.Pharma.Drug.Master.Repository.DrugRepository;
import com.example.Pharma.Drug.Master.Repository.SaleRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class SalesReportService {

    private final SaleRepository saleRepository;
    private final DrugRepository drugRepository;

    public SalesReportService(SaleRepository saleRepository, DrugRepository drugRepository) {
        this.saleRepository = saleRepository;
        this.drugRepository = drugRepository;
    }

    public List<Sale> filterSales(LocalDate start, LocalDate end, Long drugId, Long userId, boolean isAdmin, String username) {

        // Convert LocalDate to LocalDateTime for repository queries
        LocalDateTime startDateTime = (start != null) ? start.atStartOfDay() : null;
        LocalDateTime endDateTime = (end != null) ? end.atTime(23, 59, 59) : null;

        if (isAdmin) {
            return saleRepository.filterSalesForAdmin(startDateTime, endDateTime, drugId, userId);
        } else {
            return saleRepository.filterSalesForUser(startDateTime, endDateTime, drugId, username);
        }
    }

    public List<Drug> getAllDrugs() {
        return drugRepository.findAll();
    }
}
