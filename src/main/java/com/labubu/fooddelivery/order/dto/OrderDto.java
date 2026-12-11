package com.labubu.fooddelivery.order.dto;

import com.labubu.fooddelivery.order.entity.OrderStatus;

import java.math.BigDecimal;
import java.util.Set;

public record  OrderDto(
        Long id,
        Long customerId,
        String address,
        BigDecimal totalAmount,
        String courierName,
        Integer etaMinutes,
        OrderStatus orderStatus,
        Set<OrderItemDto> orderItemEntity
) {

}
