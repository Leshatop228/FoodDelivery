package com.labubu.fooddelivery.order.service.impl;

import com.labubu.fooddelivery.menu.repository.MenuItemRepository;
import com.labubu.fooddelivery.order.dto.CreateOrderItemRequest;
import com.labubu.fooddelivery.order.dto.CreateOrderRequest;
import com.labubu.fooddelivery.order.dto.OrderResponse;
import com.labubu.fooddelivery.order.entity.OrderEntity;
import com.labubu.fooddelivery.order.entity.OrderItemEntity;
import com.labubu.fooddelivery.order.entity.OrderStatus;
import com.labubu.fooddelivery.exception.BadRequestException;
import com.labubu.fooddelivery.exception.NotFoundException;
import com.labubu.fooddelivery.order.mapper.OrderMapper;
import com.labubu.fooddelivery.order.repository.OrderJpaRepository;
import com.labubu.fooddelivery.order.service.OrderService;
import com.labubu.fooddelivery.user.entity.UserEntity;
import com.labubu.fooddelivery.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderJpaRepository orderRepository;
    private final OrderMapper orderMapper;
    private final MenuItemRepository menuItemRepository;
    private final UserRepository userRepository;


    @Override
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        OrderEntity order = orderMapper.toEntity(request);

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Пользователь не найден: " + email));
        order.setCustomerId(user.getId());

        if (request.getAddress() == null || request.getAddress().isBlank()) {
            throw new BadRequestException("Адрес не может быть пустым");
        }
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new BadRequestException("Заказ должен содержать позиции");
        }

        for (CreateOrderItemRequest itemRequest : request.getItems()) {
            if (itemRequest.getItemId() == null) {
                throw new BadRequestException("Не указан itemId");
            }
            if (itemRequest.getQuantity() == null || itemRequest.getQuantity() <= 0) {
                throw new BadRequestException("Количество должно быть больше 0");
            }
        }

        order.setOrderStatus(OrderStatus.PENDING_PAYMENT);

        BigDecimal total = BigDecimal.ZERO;

        for (CreateOrderItemRequest itemRequest : request.getItems()) {
            OrderItemEntity item = orderMapper.toItemEntity(itemRequest);

            BigDecimal price = getPrice(itemRequest.getItemId());
            item.setPriceAtPurchase(price);
            item.setOrder(order);
            order.getOrderItemEntities().add(item);

            BigDecimal itemTotal = price.multiply(
                    BigDecimal.valueOf(itemRequest.getQuantity()));
            total = total.add(itemTotal);
        }

        order.setTotalAmount(total);

        OrderEntity saved = orderRepository.save(order);
        return orderMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        OrderEntity order = orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Заказ не найден: " + id));

        return orderMapper.toResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        List<OrderResponse> result = new ArrayList<>();
        for (OrderEntity order : orderRepository.findAll()) {
            result.add(orderMapper.toResponse(order));
        }
        return result;
    }

    private BigDecimal getPrice(Long itemId) {
        return menuItemRepository.findById(itemId)
                .orElseThrow(() -> new NotFoundException("Блюдо не найдено: " + itemId))
                .getPrice();
    }

    @Override
    @Transactional
    public OrderResponse updateStatus(Long id, OrderStatus status) {
        if (status == null) {
            throw new BadRequestException("Статус не указан");
        }

        OrderEntity order = orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Заказ не найден: " + id));

        order.setOrderStatus(status);
        return orderMapper.toResponse(orderRepository.save(order));
    }


    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> searchOrders(OrderStatus status, String sortBy, String direction) {
        if (!sortBy.equals("id") && !sortBy.equals("totalAmount") && !sortBy.equals("orderStatus")) {
            throw new BadRequestException("Сортировка по полю не поддерживается: " + sortBy);
        }

        Sort sort = Sort.by(sortBy);
        if (direction.equalsIgnoreCase("desc")) {
            sort = sort.descending();
        }

        List<OrderEntity> orders;
        if (status == null) {
            orders = orderRepository.findAll(sort);
        } else {
            orders = orderRepository.findByOrderStatus(status, sort);
        }

        List<OrderResponse> result = new ArrayList<>();
        for (OrderEntity order : orders) {
            result.add(orderMapper.toResponse(order));
        }
        return result;
    }
}
