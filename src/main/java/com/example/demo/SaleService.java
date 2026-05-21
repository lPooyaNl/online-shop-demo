package com.example.demo;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class SaleService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;

    public SaleService(SaleRepository saleRepository, 
                       ProductRepository productRepository) {
        this.saleRepository = saleRepository;
        this.productRepository = productRepository;
    }

    public Sale sellProduct(Integer productId, int quantitySold) {

        // Step 1 — find the product
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new RuntimeException("Product not found!"));

        // Step 2 — check if available
        if (!product.isAvailable()) {
            throw new RuntimeException("Product is not available!");
        }

        // Step 3 — check if enough stock
        if (product.getQuantity() < quantitySold) {
            throw new RuntimeException("Not enough stock! Only " 
                + product.getQuantity() + " left.");
        }

        // Step 4 — create the sale
        Sale sale = new Sale(product, quantitySold);

        // Step 5 — decrease quantity (available updates automatically!)
        product.setQuantity(product.getQuantity() - quantitySold);

        // Step 6 — save both
        productRepository.save(product);
        return saleRepository.save(sale);
    }

    public List<Sale> getAllSales() {
        return saleRepository.findAll();
    }
}