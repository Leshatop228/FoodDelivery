package com.labubu.fooddelivery.order.dto;

import com.labubu.fooddelivery.order.entity.OrderStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateOrderStatusRequest {
    private OrderStatus status;
}
