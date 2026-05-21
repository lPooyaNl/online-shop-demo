package com.example.demo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataLoader(ProductRepository productRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {

        // ── Products ─────────────────────────────────────────────────────────
        if (productRepository.count() == 0) {
            productRepository.save(new Product("Laptop",       800.00, 999.99, 5));
            productRepository.save(new Product("Smartphone",   300.00, 499.99, 10));
            productRepository.save(new Product("Phone Case",     5.00,  19.99, 50));
            productRepository.save(new Product("Tablet",       200.00, 299.99, 0));
            System.out.println("✅ Products loaded!");
        } else {
            System.out.println("⚠️ Products already in DB, skipping.");
        }

        // ── Users ─────────────────────────────────────────────────────────────
        if (userRepository.count() == 0) {
            // Pooyan — ADMIN: can add products AND confirm purchases
            userRepository.save(new User(
                    "Pooyan", "Admin",
                    "pooyan@gmail.com",
                    passwordEncoder.encode("abc324"),
                    "Admin Address",
                    "ADMIN"));

            // Alex — USER: can browse and confirm purchases only
            userRepository.save(new User(
                    "Alex", "Smith",
                    "alex@example.com",
                    passwordEncoder.encode("alex123"),
                    "Alex Address",
                    "USER"));

            System.out.println("✅ Users created: pooyan@gmail.com (ADMIN), alex@example.com (USER)");
        } else {
            System.out.println("⚠️ Users already in DB, skipping.");
        }
    }
}