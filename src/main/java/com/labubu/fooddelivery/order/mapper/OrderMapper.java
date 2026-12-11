package com.labubu.fooddelivery.order.mapper;


import com.labubu.fooddelivery.order.dto.CreateOrderItemRequest;
import com.labubu.fooddelivery.order.dto.CreateOrderRequest;
import com.labubu.fooddelivery.order.dto.OrderItemResponse;
import com.labubu.fooddelivery.order.dto.OrderResponse;
import com.labubu.fooddelivery.order.entity.OrderEntity;
import com.labubu.fooddelivery.order.entity.OrderItemEntity;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class OrderMapper {

    public OrderEntity toEntity(CreateOrderRequest request) {
        OrderEntity order = new OrderEntity();
        order.setCustomerId(request.getCustomerId());
        order.setAddress(request.getAddress());
        return order;

    }

    public OrderItemEntity toItemEntity(CreateOrderItemRequest request) {
        OrderItemEntity orderItem = new OrderItemEntity();
        orderItem.setItemId(request.getItemId());
        orderItem.setQuantity(request.getQuantity());
        return orderItem;

    }
    public OrderResponse toResponse(OrderEntity order) {
        OrderResponse response = new OrderResponse();

        response.setId(order.getId());
        response.setCustomerId(order.getCustomerId());
        response.setAddress(order.getAddress());
        response.setOrderStatus(order.getOrderStatus());
        response.setTotalAmount(order.getTotalAmount());
        response.setCourierName(order.getCourierName());
        response.setEtaMinutes(order.getEtaMinutes());

        List<OrderItemResponse> items = new ArrayList<>();
        for (OrderItemEntity item : order.getOrderItemEntities()){
            items.add(toItemResponse(item));
        }
        response.setItems(items);
        return response;
    }

    private OrderItemResponse toItemResponse(OrderItemEntity item) {
        OrderItemResponse itemResponse = new OrderItemResponse();
        itemResponse.setId(item.getId());
        itemResponse.setItemId(item.getItemId());
        itemResponse.setQuantity(item.getQuantity());
        itemResponse.setPriceAtPurchase(item.getPriceAtPurchase());
        return itemResponse;
    }

}
