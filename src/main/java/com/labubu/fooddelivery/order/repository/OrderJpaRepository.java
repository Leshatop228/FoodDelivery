package com.labubu.fooddelivery.order.repository;

import com.labubu.fooddelivery.order.entity.OrderEntity;
import com.labubu.fooddelivery.order.entity.OrderStatus;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderJpaRepository extends JpaRepository<OrderEntity, Long> {
    List<OrderEntity> findByOrderStatus(OrderStatus status, Sort sort);
    List<OrderEntity> findByCustomerId(Long customerId, Sort sort);
    List<OrderEntity> findByCustomerIdAndOrderStatus(Long customerId, OrderStatus status, Sort sort);
    List<OrderEntity> findByCustomerId(Long customerId);

}
