package com.labubu.fooddelivery;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MenuIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String basicAuth(String email, String password) {
        String token = Base64.getEncoder()
                .encodeToString((email + ":" + password).getBytes(StandardCharsets.UTF_8));
        return "Basic " + token;
    }

    @Test
    void fullMenuCrudFlow() throws Exception {
        String adminAuth = basicAuth("admin@example.com", "admin");

        // 1. Получить список блюд из БД (5 блюд из Liquibase)
        mockMvc.perform(get("/api/menu").header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").exists());

        // 2. Создать новое блюдо
        String createJson = """
                {"name": "Тестовый суп", "price": 350.00, "calories": 250}
                """;
        String response = mockMvc.perform(post("/api/menu")
                        .header("Authorization", adminAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Тестовый суп"))
                .andReturn().getResponse().getContentAsString();

        JsonNode created = objectMapper.readTree(response);
        long id = created.get("id").asLong();

        // 3. Получить по ID
        mockMvc.perform(get("/api/menu/" + id).header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));

        // 4. Обновить блюдо
        String updateJson = """
                {"name": "Обновлённый суп", "price": 400.00, "calories": 300}
                """;
        mockMvc.perform(put("/api/menu/" + id)
                        .header("Authorization", adminAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Обновлённый суп"));

        // 5. Удалить блюдо
        mockMvc.perform(delete("/api/menu/" + id).header("Authorization", adminAuth))
                .andExpect(status().isOk());
    }
}
