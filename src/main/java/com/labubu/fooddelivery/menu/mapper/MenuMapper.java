package com.labubu.fooddelivery.menu.mapper;

import com.labubu.fooddelivery.menu.dto.MenuItemRequest;
import com.labubu.fooddelivery.menu.dto.MenuItemResponse;
import com.labubu.fooddelivery.menu.entity.MenuItemEntity;
import org.springframework.stereotype.Component;

@Component
public class MenuMapper {

    public MenuItemResponse toResponse(MenuItemEntity e) {
        return new MenuItemResponse(e.getId(), e.getName(), e.getPrice(), e.getCalories());
    }

    public void fillEntity(MenuItemEntity item, MenuItemRequest r) {
        item.setName(r.name().trim());
        item.setPrice(r.price());
        item.setCalories(r.calories());
    }
}
