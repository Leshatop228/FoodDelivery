package com.labubu.fooddelivery.payment.service;


import com.labubu.fooddelivery.order.dto.OrderResponse;
import com.labubu.fooddelivery.order.entity.OrderStatus;
import com.labubu.fooddelivery.exception.BadRequestException;
import com.labubu.fooddelivery.order.service.OrderService;
import com.labubu.fooddelivery.payment.dto.PaymentRequest;
import com.labubu.fooddelivery.payment.dto.PaymentResponse;
import com.labubu.fooddelivery.payment.entity.PaymentEntity;
import com.labubu.fooddelivery.payment.entity.PaymentStatus;
import com.labubu.fooddelivery.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderService orderService;

    @Transactional
    public PaymentResponse pay(PaymentRequest request) {
        if (request.getOrderId() == null) {
            throw new BadRequestException("Не указан orderId");
        }

        OrderResponse order = orderService.getOrderById(request.getOrderId());

        if (order.getOrderStatus() != OrderStatus.PENDING_PAYMENT) {
            throw new BadRequestException("Заказ нельзя оплатить, статус: " + order.getOrderStatus());
        }

        PaymentEntity payment = new PaymentEntity();
        payment.setOrderId(order.getId());
        payment.setAmount(order.getTotalAmount());
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setCreatedAt(LocalDateTime.now());
        paymentRepository.save(payment);

        orderService.updateStatus(order.getId(), OrderStatus.PAID);

        PaymentResponse response = new PaymentResponse();
        response.setId(payment.getId());
        response.setOrderId(payment.getOrderId());
        response.setAmount(payment.getAmount());
        response.setStatus(payment.getStatus());
        return response;
    }
}
