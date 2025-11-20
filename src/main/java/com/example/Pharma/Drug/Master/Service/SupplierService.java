package com.example.Pharma.Drug.Master.Service;

import com.example.Pharma.Drug.Master.Entity.Supplier;
import com.example.Pharma.Drug.Master.Repository.SupplierRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SupplierService {

    private final SupplierRepository supplierRepository;

    public SupplierService(SupplierRepository supplierRepository) {
        this.supplierRepository = supplierRepository;
    }

    public List<Supplier> findAll() {
        return supplierRepository.findAll();
    }

    public Supplier save(Supplier supplier) {
        return supplierRepository.save(supplier);
    }

    public Supplier findById(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Supplier not found with ID: " + id));
    }

    public Supplier update(Long id, Supplier updated) {
        Supplier s = findById(id);

        s.setSupplierName(updated.getSupplierName());
        s.setContactPerson(updated.getContactPerson());
        s.setPhone(updated.getPhone());
        s.setEmail(updated.getEmail());
        s.setAddress(updated.getAddress());

        return supplierRepository.save(s);
    }

    public void delete(Long id) {
        supplierRepository.deleteById(id);
    }
}
