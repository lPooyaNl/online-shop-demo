package com.example.demo;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product getFirst() {
        return productRepository.findAll().get(0);
    }

    public List<Product> searchByName(String name) {
        return productRepository.findAll().stream()
                .filter(p -> p.getName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
    }

    public Product createProduct(Product product) {
        // Rule: sellPrice > buyPrice
        if (product.getSellPrice() <= product.getBuyPrice()) {
            throw new RuntimeException("Sell price must be higher than buy price!");
        }
        // Rule: same name + same sellPrice → add quantity to existing product
        return productRepository.findByNameIgnoreCaseAndSellPrice(
                product.getName(), product.getSellPrice())
            .map(existing -> {
                existing.setQuantity(existing.getQuantity() + product.getQuantity());
                return productRepository.save(existing);
            })
            .orElseGet(() -> productRepository.save(product));
    }

    public List<Product> getAll() {
        return productRepository.findAll();
    }
}