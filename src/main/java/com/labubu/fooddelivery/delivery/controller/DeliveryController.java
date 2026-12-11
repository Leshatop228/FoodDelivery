package com.labubu.fooddelivery.delivery.controller;

import com.labubu.fooddelivery.delivery.dto.AssignCourierRequest;
import com.labubu.fooddelivery.delivery.service.DeliveryService;
import com.labubu.fooddelivery.order.dto.OrderResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/deliveries")
@RequiredArgsConstructor
public class DeliveryController {

    private final DeliveryService deliveryService;

    @PostMapping
    public OrderResponse assign(@RequestBody AssignCourierRequest request) {
        return deliveryService.assignCourier(request);
    }

    @PostMapping("/{orderId}/complete")
    public OrderResponse complete(@PathVariable Long orderId) {
        return deliveryService.complete(orderId);
    }
}
