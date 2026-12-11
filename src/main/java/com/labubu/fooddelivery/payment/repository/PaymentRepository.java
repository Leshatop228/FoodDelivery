package com.labubu.fooddelivery.payment.repository;

import com.labubu.fooddelivery.payment.entity.PaymentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<PaymentEntity, Long> {
}
