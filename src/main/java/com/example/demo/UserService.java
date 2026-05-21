package com.example.demo;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User register(String firstName, String lastName,
            String email, String password, String address) {

        // check if email already exists
        if (userRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException("Email already registered!");
        }

        // validate fields
        if (firstName == null || firstName.isBlank()) {
            throw new RuntimeException("First name is required!");
        }
        if (email == null || email.isBlank()) {
            throw new RuntimeException("Email is required!");
        }
        if (password == null || password.length() < 6) {
            throw new RuntimeException("Password must be at least 6 characters!");
        }

        // encrypt password before saving to DB
        String encryptedPassword = passwordEncoder.encode(password);

        User user = new User(firstName, lastName, email,
                encryptedPassword, address, "USER");
        return userRepository.save(user);
    }

    public User login(String email, String password) {

        // Step 1 — find user by email
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found!"));

        // Step 2 — check if password matches the encrypted one
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Wrong password!");
        }

        // Step 3 — return the user (Spring will handle the session)
        return user;
    }
}