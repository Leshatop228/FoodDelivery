package com.labubu.fooddelivery.menu.dto;

import java.math.BigDecimal;

public record MenuItemRequest(String name, BigDecimal price, Integer calories) {
}
