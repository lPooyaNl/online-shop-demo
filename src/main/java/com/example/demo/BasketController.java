package com.example.demo;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;    // ← add this import
import java.util.List;

@RestController
@RequestMapping("/api/basket")
public class BasketController {

    private final BasketService basketService;

    public BasketController(BasketService basketService) {
        this.basketService = basketService;
    }

    @GetMapping
    public ResponseEntity<Basket> getBasket() {
        try {
            return ResponseEntity.ok(basketService.getOpenBasket());
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/add")
    public Basket addProduct(@RequestParam Integer productId,
                             @RequestParam Integer quantity) {
        return basketService.addProduct(productId, quantity);
    }

    @DeleteMapping("/remove/{itemId}")
    public ResponseEntity<?> removeItem(@PathVariable Integer itemId) {
        try {
            return ResponseEntity.ok(basketService.removeItem(itemId));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ← only this method changes
    @PostMapping("/confirm")
    public ResponseEntity<?> confirmBasket(HttpSession session) {

        // check if user is logged in
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity
                .status(401)
                .body("Please login to complete your purchase!");
        }

        // user is logged in — proceed
        List<Sale> sales = basketService.confirmBasket();
        return ResponseEntity.ok(sales);
    }
}