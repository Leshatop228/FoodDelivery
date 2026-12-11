package com.labubu.fooddelivery.order.repository;

import com.labubu.fooddelivery.order.entity.OrderEntity;
import com.labubu.fooddelivery.order.entity.OrderItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemJpaRepository extends JpaRepository<OrderItemEntity,Long> {

}
