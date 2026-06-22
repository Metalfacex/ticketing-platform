package com.ticketing_platform.controller;

import com.ticketing_platform.config.JwtService;
import com.ticketing_platform.entity.User;
import com.ticketing_platform.enums.UserRole;
import com.ticketing_platform.repository.UserRepository;
import at.favre.lib.crypto.bcrypt.BCrypt;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final JwtService jwtService;

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String password = request.get("password");

        // Find user by email
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        // Verify password
        BCrypt.Result result = BCrypt.verifyer()
                .verify(password.toCharArray(), user.getPassword());

        if (!result.verified) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        // Generate token
        String token = jwtService.generateToken(
                user.getEmail(),
                user.getRole().name()
        );

        return Map.of(
                "token", token,
                "id", String.valueOf(user.getId()),
                "email", user.getEmail(),
                "role", user.getRole().name(),
                "name", user.getName()
        );
    }


}