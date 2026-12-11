package com.labubu.fooddelivery.menu.dto;

import java.math.BigDecimal;

public record MenuItemResponse(Long id, String name, BigDecimal price, Integer calories) {
}
