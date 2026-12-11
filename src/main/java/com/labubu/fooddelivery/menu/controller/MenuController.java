package com.labubu.fooddelivery.menu.controller;

import com.labubu.fooddelivery.menu.dto.MenuItemRequest;
import com.labubu.fooddelivery.menu.dto.MenuItemResponse;
import com.labubu.fooddelivery.menu.service.MenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/menu")
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    @PostMapping
    public MenuItemResponse create(@RequestBody MenuItemRequest request) {
        return menuService.create(request);
    }

    @GetMapping
    public List<MenuItemResponse> getAll() {
        return menuService.getAll();
    }

    @GetMapping("/{id}")
    public MenuItemResponse getById(@PathVariable Long id) {
        return menuService.getById(id);
    }

    @PutMapping("/{id}")
    public MenuItemResponse update(@PathVariable Long id, @RequestBody MenuItemRequest request) {
        return menuService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        menuService.delete(id);
    }
}
