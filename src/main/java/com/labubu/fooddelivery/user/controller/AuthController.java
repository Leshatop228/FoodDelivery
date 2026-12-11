package com.labubu.fooddelivery.user.controller;

import com.labubu.fooddelivery.user.entity.Role;
import com.labubu.fooddelivery.user.entity.UserEntity;
import com.labubu.fooddelivery.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String password = body.get("password");
        String name = body.getOrDefault("name", "Клиент");

        if (userRepository.findByEmail(email).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Email уже занят"));
        }

        UserEntity user = UserEntity.builder()
                .email(email)
                .password(password)
                .name(name)
                .role(Role.CLIENT)
                .build();
        userRepository.save(user);
        return ResponseEntity.ok(Map.of("email", user.getEmail(), "role", user.getRole()));
    }

    @GetMapping("/me")
    public Map<String, Object> me(Authentication auth) {
        return Map.of("email", auth.getName(), "roles", auth.getAuthorities());
    }
}
