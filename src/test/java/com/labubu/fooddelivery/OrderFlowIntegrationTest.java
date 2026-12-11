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
class OrderFlowIntegrationTest {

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
    void fullOrderPaymentDeliveryFlow() throws Exception {
        String clientAuth = basicAuth("client@example.com", "client");
        String adminAuth = basicAuth("admin@example.com", "admin");

        // 1. Клиент создаёт заказ (берём первое блюдо id=1 из Liquibase)
        String createOrderJson = """
                {
                  "address": "ул. Пушкина, д. 10",
                  "items": [{"itemId": 1, "quantity": 2}]
                }
                """;
        String orderResponse = mockMvc.perform(post("/api/orders")
                        .header("Authorization", clientAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createOrderJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andReturn().getResponse().getContentAsString();

        JsonNode createdOrder = objectMapper.readTree(orderResponse);
        long orderId = createdOrder.get("id").asLong();

        // 2. Просмотр заказа по ID
        mockMvc.perform(get("/api/orders/" + orderId)
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(orderId));

        // 3. Поиск, фильтрация и сортировка заказов
        mockMvc.perform(get("/api/orders")
                        .header("Authorization", adminAuth)
                        .param("status", "PENDING_PAYMENT")
                        .param("sortBy", "totalAmount")
                        .param("direction", "desc"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/orders")
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk());

        // 4. Оплата заказа
        String payJson = "{\"orderId\": " + orderId + "}";
        mockMvc.perform(post("/api/payments")
                        .header("Authorization", clientAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payJson))
                .andExpect(status().isOk());

        // 5. Назначение курьера
        String assignJson = """
                {"orderId": %d, "courierName": "Иван Курьер", "etaMinutes": 25}
                """.formatted(orderId);
        mockMvc.perform(post("/api/deliveries")
                        .header("Authorization", adminAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(assignJson))
                .andExpect(status().isOk());

        // 6. Завершение доставки
        mockMvc.perform(post("/api/deliveries/" + orderId + "/complete")
                        .header("Authorization", adminAuth))
                .andExpect(status().isOk());

        // 7. Ручное обновление статуса админом
        mockMvc.perform(patch("/api/orders/" + orderId + "/status")
                        .header("Authorization", adminAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"DELIVERED\"}"))
                .andExpect(status().isOk());
    }
}
