package com.example.demo;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class BasketService {

    private final BasketRepository basketRepository;
    private final ProductRepository productRepository;
    private final SaleService saleService;

    public BasketService(BasketRepository basketRepository,
                         ProductRepository productRepository,
                         SaleService saleService) {
        this.basketRepository = basketRepository;
        this.productRepository = productRepository;
        this.saleService = saleService;
    }

    // ── GET current open basket ──────────────────────────────────────────────

    public Basket getOpenBasket() {
        return basketRepository.findFirstByStatus(Basket.Status.OPEN)
                .orElseThrow(() -> new RuntimeException("No open basket found."));
    }

    // ── ADD product (basket created automatically if needed) ─────────────────

    @Transactional
    public Basket addProduct(Integer productId, Integer quantity) {

        if (quantity <= 0) {
            throw new RuntimeException("Quantity must be greater than zero.");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found!"));

        if (!product.isAvailable()) {
            throw new RuntimeException("Product is not available.");
        }

        if (product.getQuantity() < quantity) {
            throw new RuntimeException("Not enough stock! Only "
                    + product.getQuantity() + " left.");
        }

        // find open basket or create a new one
        Basket basket = basketRepository.findFirstByStatus(Basket.Status.OPEN)
                .orElseGet(() -> basketRepository.save(new Basket()));

        // if product already in basket → increase quantity
        BasketItem existing = basket.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst()
                .orElse(null);

        if (existing != null) {
            int newQty = existing.getQuantity() + quantity;
            if (product.getQuantity() < newQty) {
                throw new RuntimeException("Not enough stock for total quantity " + newQty + ".");
            }
            existing.setQuantity(newQty);
        } else {
            basket.getItems().add(new BasketItem(basket, product, quantity));
        }

        return basketRepository.save(basket);
    }

    // ── REMOVE one item from the basket ───────────────────────────────────

    @Transactional
    public Basket removeItem(Integer itemId) {
        Basket basket = basketRepository.findFirstByStatus(Basket.Status.OPEN)
                .orElseThrow(() -> new RuntimeException("No open basket found."));

        boolean removed = basket.getItems().removeIf(item -> item.getId().equals(itemId));
        if (!removed) {
            throw new RuntimeException("Item not found in basket.");
        }

        return basketRepository.save(basket);
    }

    // ── CONFIRM purchase ─────────────────────────────────────────────────────

    @Transactional
    public List<Sale> confirmBasket() {

        Basket basket = basketRepository.findFirstByStatus(Basket.Status.OPEN)
                .orElseThrow(() -> new RuntimeException("No open basket to confirm."));

        if (basket.getItems().isEmpty()) {
            throw new RuntimeException("Basket is empty.");
        }

        // create one Sale per basket item
        List<Sale> sales = basket.getItems().stream()
                .map(item -> saleService.sellProduct(
                        item.getProduct().getId(),
                        item.getQuantity()))
                .toList();

        basket.setStatus(Basket.Status.CONFIRMED);
        basketRepository.save(basket);

        return sales;
    }
}
