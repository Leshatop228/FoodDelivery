package com.labubu.fooddelivery.order.dto;


import com.labubu.fooddelivery.order.entity.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {

    private Long id;

    private Long customerId;

    private String address;

    private BigDecimal totalAmount;

    private String courierName;

    private Integer etaMinutes;

    private OrderStatus orderStatus;

    private List<OrderItemResponse> items;

}
