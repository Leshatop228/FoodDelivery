package com.labubu.fooddelivery.order.service;

import com.labubu.fooddelivery.order.dto.CreateOrderRequest;
import com.labubu.fooddelivery.order.dto.OrderResponse;
import com.labubu.fooddelivery.order.entity.OrderStatus;

import java.util.List;

public interface OrderService {

    OrderResponse createOrder(CreateOrderRequest request);
    OrderResponse getOrderById(Long id);
    List<OrderResponse> getAllOrders();
    OrderResponse updateStatus(Long id, OrderStatus status);
    List<OrderResponse> searchOrders(OrderStatus status, String sortBy, String direction);




}
