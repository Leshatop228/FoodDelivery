package com.labubu.fooddelivery.delivery.repository;

import com.labubu.fooddelivery.delivery.entity.DeliveryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface DeliveryRepository extends JpaRepository<DeliveryEntity, Long> {
    Optional<DeliveryEntity> findByOrderId(Long orderId);
}
