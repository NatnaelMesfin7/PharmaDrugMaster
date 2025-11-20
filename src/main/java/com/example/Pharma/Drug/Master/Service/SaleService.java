package com.example.Pharma.Drug.Master.Service;

import com.example.Pharma.Drug.Master.Dto.CartItemDto;
import com.example.Pharma.Drug.Master.Entity.*;
import com.example.Pharma.Drug.Master.Repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
public class SaleService {

    private final SaleRepository saleRepository;
    private final SaleItemRepository saleItemRepository;
    private final DrugRepository drugRepository;
    private final UserRepository userRepository;

    public SaleService(SaleRepository saleRepository,
                       SaleItemRepository saleItemRepository,
                       DrugRepository drugRepository,
                       UserRepository userRepository) {
        this.saleRepository = saleRepository;
        this.saleItemRepository = saleItemRepository;
        this.drugRepository = drugRepository;
        this.userRepository = userRepository;
    }

  @Transactional
  public Sale completeSale(String username, List<CartItemDto> cart) {
	  if (cart == null || cart.isEmpty()) {
		 throw new RuntimeException("Cart is empty");
	  }

	  User cashier = userRepository.findByUsername(username)
			  .orElseThrow(() -> new RuntimeException("User not found: " + username));

	  Sale sale = new Sale();
	  sale.setSoldBy(cashier);

	  double total = cart.stream()
			  .mapToDouble(item -> item.getQuantity() * item.getPricePerUnit())
			  .sum();
	  sale.setTotalRevenue(total);

	  Sale savedSale = saleRepository.save(sale);

	  List<SaleItem> items = new ArrayList<>();
	  for (CartItemDto cartItem : cart) {
		  if (cartItem == null) continue;

		  Drug drug = drugRepository.findById(cartItem.getDrugId())
				  .orElseThrow(() -> new RuntimeException("Drug not found: " + cartItem.getDrugId()));

		  if (drug.getQuantityInStock() < cartItem.getQuantity()) {
			  throw new RuntimeException("Insufficient stock for " + drug.getDrugName());
		  }

        // Reduce stock
		  drug.setQuantityInStock(drug.getQuantityInStock() - cartItem.getQuantity());
		  drugRepository.save(drug);

        // Create SaleItem
		  SaleItem item = new SaleItem();
		  item.setSale(savedSale);
		  item.setDrug(drug);
		  item.setUnitPrice(cartItem.getPricePerUnit());
		  item.setQuantitySold(cartItem.getQuantity()); // ✅ must set
		  saleItemRepository.save(item);

		  items.add(item);
	  }

	  savedSale.setItems(items);
	  return saleRepository.save(savedSale);
}


}
