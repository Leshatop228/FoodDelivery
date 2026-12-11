package com.labubu.fooddelivery.delivery.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AssignCourierRequest {
    private Long orderId;
    private String courierName;
    private Integer etaMinutes;
}
