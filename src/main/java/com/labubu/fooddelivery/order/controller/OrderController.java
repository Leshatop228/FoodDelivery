package com.labubu.fooddelivery.order.controller;

import com.labubu.fooddelivery.order.dto.CreateOrderRequest;
import com.labubu.fooddelivery.order.dto.OrderResponse;
import com.labubu.fooddelivery.order.dto.UpdateOrderStatusRequest;
import com.labubu.fooddelivery.order.entity.OrderEntity;
import com.labubu.fooddelivery.order.entity.OrderStatus;
import com.labubu.fooddelivery.order.service.OrderService;
import com.labubu.fooddelivery.user.entity.Role;
import com.labubu.fooddelivery.user.entity.UserEntity;
import com.labubu.fooddelivery.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final UserRepository userRepository;


    @PostMapping
    public OrderResponse createOrder(@RequestBody CreateOrderRequest request) {
        return orderService.createOrder(request);
    }

    @GetMapping("/{id}")
    public OrderResponse getOrder(@PathVariable Long id) {
        return orderService.getOrderById(id);
    }

    @PatchMapping("/{id}/status")
    public OrderResponse updateStatus(@PathVariable Long id,
                                      @RequestBody UpdateOrderStatusRequest request) {
        return orderService.updateStatus(id, request.getStatus());
    }

    @GetMapping
    public List<OrderResponse> getAll(@RequestParam(required = false) OrderStatus status,
                                      @RequestParam(defaultValue = "id") String sortBy,
                                      @RequestParam(defaultValue = "asc") String direction,
                                      Authentication auth) {
        List<OrderResponse> orders = orderService.searchOrders(status, sortBy, direction);
        UserEntity user = userRepository.findByEmail(auth.getName()).orElseThrow();
        if (user.getRole() == Role.ADMIN) {
            return orders;
        }
        return orders.stream()
                .filter(o -> user.getId().equals(o.getCustomerId()))
                .toList();
    }




}
