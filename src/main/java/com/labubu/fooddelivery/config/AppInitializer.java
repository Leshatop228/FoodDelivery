package com.labubu.fooddelivery.config;

import com.labubu.fooddelivery.user.entity.Role;
import com.labubu.fooddelivery.user.entity.UserEntity;
import com.labubu.fooddelivery.user.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AppInitializer {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @PostConstruct
    public void init() {
        createUserIfNotExists("admin@example.com", "admin", "Администратор", Role.ADMIN);
        createUserIfNotExists("client@example.com", "client", "Клиент", Role.CLIENT);
    }

    private void createUserIfNotExists(String email, String rawPassword, String name, Role role) {
        UserEntity user = userRepository.findByEmail(email).orElseGet(UserEntity::new);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setName(name);
        user.setRole(role);
        userRepository.save(user);
    }

}
