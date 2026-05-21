package com.example.demo;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/sales")
public class SaleController {

    private final SaleService saleService;

    public SaleController(SaleService saleService) {
        this.saleService = saleService;
    }

    // POST /api/sales/sell?productId=1&quantity=2
    @PostMapping("/sell")
    public Sale sellProduct(@RequestParam Integer productId,
                            @RequestParam int quantity) {
        return saleService.sellProduct(productId, quantity);
    }

    // GET /api/sales
    @GetMapping
    public List<Sale> getAllSales() {
        return saleService.getAllSales();
    }
}