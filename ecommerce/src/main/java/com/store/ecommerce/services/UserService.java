package com.store.ecommerce.services;

import com.store.ecommerce.entities.Role;
import com.store.ecommerce.entities.User;
import com.store.ecommerce.repositories.RoleRepository;
import com.store.ecommerce.repositories.UserRepository;
import com.store.ecommerce.security.JwtService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public String register(
            String name,
            String email,
            String password
    ) {
        validateRegistrationData(name, email, password);

        String normalizedEmail = email
                .trim()
                .toLowerCase();

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException(
                    "Email is already registered"
            );
        }

        Role customerRole = roleRepository
                .findByName("CUSTOMER")
                .orElseGet(() ->
                        roleRepository.save(
                                new Role("CUSTOMER")
                        )
                );

        String encodedPassword =
                passwordEncoder.encode(password);

        User user = new User(
                name.trim(),
                normalizedEmail,
                encodedPassword,
                customerRole
        );

        userRepository.save(user);

        return "User registered successfully";
    }

    public String login(
            String email,
            String password
    ) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Email is required"
            );
        }

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException(
                    "Password is required"
            );
        }

        String normalizedEmail = email
                .trim()
                .toLowerCase();

        User user = userRepository
                .findByEmail(normalizedEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid email or password"
                        )
                );

        if (!passwordEncoder.matches(
                password,
                user.getPassword()
        )) {
            throw new IllegalArgumentException(
                    "Invalid email or password"
            );
        }

        return jwtService.generateToken(
                user.getEmail()
        );
    }

    public User getUserById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException(
                    "User id is required"
            );
        }

        return userRepository
                .findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "User not found with id: " + id
                        )
                );
    }

    public User getCurrentUser() {
        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        if (
                authentication == null
                        || !authentication.isAuthenticated()
                        || authentication.getName()
                        .equals("anonymousUser")
        ) {
            throw new IllegalArgumentException(
                    "User is not authenticated"
            );
        }

        String email = authentication
                .getName()
                .trim()
                .toLowerCase();

        return userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Authenticated user not found"
                        )
                );
    }

    private void validateRegistrationData(
            String name,
            String email,
            String password
    ) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Name is required"
            );
        }

        if (name.trim().length() > 100) {
            throw new IllegalArgumentException(
                    "Name cannot exceed 100 characters"
            );
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Email is required"
            );
        }

        String normalizedEmail = email
                .trim()
                .toLowerCase();

        if (
                !normalizedEmail.contains("@")
                        || !normalizedEmail.contains(".")
        ) {
            throw new IllegalArgumentException(
                    "Email format is invalid"
            );
        }

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException(
                    "Password is required"
            );
        }

        if (password.length() < 6) {
            throw new IllegalArgumentException(
                    "Password must contain at least 6 characters"
            );
        }
    }
}