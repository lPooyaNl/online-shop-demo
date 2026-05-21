package com.example.demo;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import java.time.LocalDateTime;

@Entity
public class Sale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private LocalDateTime saleDate;      
    private Integer quantitySold;
    private double totalPrice;           

    @ManyToOne                           // ← many sales → one product
    @JoinColumn(name = "product_id")
    private Product product;

    public Sale() {}

    public Sale(Product product, Integer quantitySold) {
        this.product = product;
        this.quantitySold = quantitySold;
        this.saleDate = LocalDateTime.now();              // ← auto date!
        this.totalPrice = product.getSellPrice() * quantitySold; // ← auto price!
    }

    // getters
    public Integer getId() { return id; }
    public LocalDateTime getSaleDate() { return saleDate; }
    public Integer getQuantitySold() { return quantitySold; }
    public Double getTotalPrice() { return totalPrice; }
    public Product getProduct() { return product; }

    // setters
    public void setId(Integer id) { this.id = id; }
    public void setSaleDate(LocalDateTime saleDate) { this.saleDate = saleDate; }
    public void setQuantitySold(Integer quantitySold) { this.quantitySold = quantitySold; }
    public void setTotalPrice(Double totalPrice) { this.totalPrice = totalPrice; }
    public void setProduct(Product product) { this.product = product; }
}