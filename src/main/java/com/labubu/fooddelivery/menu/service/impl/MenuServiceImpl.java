package com.labubu.fooddelivery.menu.service;

import com.labubu.fooddelivery.menu.dto.MenuItemRequest;
import com.labubu.fooddelivery.menu.dto.MenuItemResponse;
import com.labubu.fooddelivery.menu.entity.MenuItemEntity;
import com.labubu.fooddelivery.menu.mapper.MenuMapper;
import com.labubu.fooddelivery.menu.repository.MenuItemRepository;
import com.labubu.fooddelivery.menu.validator.MenuValidator;
import com.labubu.fooddelivery.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MenuServiceImpl implements MenuService {

    private final MenuItemRepository menuItemRepository;
    private final MenuValidator menuValidator;
    private final MenuMapper menuMapper;

    @Override
    public List<MenuItemResponse> getAll() {
        return menuItemRepository.findAll().stream()
                .map(menuMapper::toResponse)
                .toList();
    }

    @Override
    public MenuItemResponse getById(Long id) {
        return menuMapper.toResponse(findOrThrow(id));
    }

    @Override
    public MenuItemResponse create(MenuItemRequest request) {
        menuValidator.validate(request);
        MenuItemEntity item = new MenuItemEntity();
        menuMapper.fillEntity(item, request);
        return menuMapper.toResponse(menuItemRepository.save(item));
    }

    @Override
    public MenuItemResponse update(Long id, MenuItemRequest request) {
        menuValidator.validate(request);
        MenuItemEntity item = findOrThrow(id);
        menuMapper.fillEntity(item, request);
        return menuMapper.toResponse(menuItemRepository.save(item));
    }

    @Override
    public void delete(Long id) {
        menuItemRepository.delete(findOrThrow(id));
    }

    private MenuItemEntity findOrThrow(Long id) {
        return menuItemRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Блюдо не найдено: " + id));
    }
}
