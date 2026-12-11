package com.labubu.fooddelivery.delivery.service;

import com.labubu.fooddelivery.delivery.dto.AssignCourierRequest;
import com.labubu.fooddelivery.order.dto.OrderResponse;
import com.labubu.fooddelivery.order.entity.OrderEntity;
import com.labubu.fooddelivery.order.entity.OrderStatus;
import com.labubu.fooddelivery.exception.BadRequestException;
import com.labubu.fooddelivery.exception.NotFoundException;
import com.labubu.fooddelivery.order.repository.OrderJpaRepository;
import com.labubu.fooddelivery.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeliveryService {

    private final OrderJpaRepository orderRepository;
    private final OrderService orderService;

    @Transactional
    public OrderResponse assignCourier(AssignCourierRequest request) {
        if (request.getOrderId() == null) {
            throw new BadRequestException("Не указан orderId");
        }
        if (request.getCourierName() == null || request.getCourierName().isBlank()) {
            throw new BadRequestException("Имя курьера не может быть пустым");
        }
        if (request.getEtaMinutes() == null || request.getEtaMinutes() <= 0) {
            throw new BadRequestException("Время доставки должно быть больше 0");
        }

        OrderEntity order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new NotFoundException("Заказ не найден: " + request.getOrderId()));

        if (order.getOrderStatus() != OrderStatus.PAID) {
            throw new BadRequestException("Курьера можно назначить только оплаченному заказу, статус: "
                    + order.getOrderStatus());
        }

        order.setCourierName(request.getCourierName());
        order.setEtaMinutes(request.getEtaMinutes());
        order.setOrderStatus(OrderStatus.PENDING_DELIVERY);
        orderRepository.save(order);

        return orderService.getOrderById(order.getId());
    }

    @Transactional
    public OrderResponse complete(Long orderId) {
        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Заказ не найден: " + orderId));

        if (order.getOrderStatus() != OrderStatus.PENDING_DELIVERY) {
            throw new BadRequestException("Заказ нельзя завершить его статус: " + order.getOrderStatus());
        }

        order.setOrderStatus(OrderStatus.DELIVERED);
        orderRepository.save(order);

        return orderService.getOrderById(orderId);
    }
}
