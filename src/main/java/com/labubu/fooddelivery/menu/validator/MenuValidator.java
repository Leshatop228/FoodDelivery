package com.labubu.fooddelivery.menu.validator;

import com.labubu.fooddelivery.menu.dto.MenuItemRequest;
import com.labubu.fooddelivery.exception.BadRequestException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class MenuValidator {

    public void validate(MenuItemRequest r) {
        if (r == null) {
            throw new BadRequestException("Тело запроса не может быть пустым");
        }
        if (r.name() == null || r.name().isBlank()) {
            throw new BadRequestException("Название блюда не может быть пустым");
        }
        if (r.price() == null || r.price().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Цена должна быть больше 0");
        }
        if (r.calories() != null && r.calories() < 0) {
            throw new BadRequestException("Калорийность не может быть отрицательной");
        }
    }
}
