package com.labubu.fooddelivery.menu.service;

import com.labubu.fooddelivery.menu.dto.MenuItemRequest;
import com.labubu.fooddelivery.menu.dto.MenuItemResponse;

import java.util.List;

public interface MenuService {

    List<MenuItemResponse> getAll();

    MenuItemResponse getById(Long id);

    MenuItemResponse create(MenuItemRequest request);

    MenuItemResponse update(Long id, MenuItemRequest request);

    void delete(Long id);
}
