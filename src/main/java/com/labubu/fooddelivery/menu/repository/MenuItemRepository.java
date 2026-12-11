package com.labubu.fooddelivery.menu.repository;

import com.labubu.fooddelivery.menu.entity.MenuItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MenuItemRepository extends JpaRepository<MenuItemEntity, Long> {
}
