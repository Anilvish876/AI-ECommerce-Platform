package com.anil.ecommerce.orderservice.service;

import com.anil.ecommerce.orderservice.client.ProductClient;
import com.anil.ecommerce.orderservice.dto.CreateOrderRequest;
import com.anil.ecommerce.orderservice.dto.OrderItemRequest;
import com.anil.ecommerce.orderservice.dto.OrderResponse;
import com.anil.ecommerce.orderservice.dto.ProductResponse;
import com.anil.ecommerce.orderservice.entity.Order;
import com.anil.ecommerce.orderservice.entity.OrderItem;
import com.anil.ecommerce.orderservice.entity.OrderStatusHistory;
import com.anil.ecommerce.orderservice.enums.OrderStatus;
import com.anil.ecommerce.orderservice.exception.*;
import com.anil.ecommerce.orderservice.mapper.OrderMapper;
import com.anil.ecommerce.orderservice.repository.OrderRepository;
import com.anil.ecommerce.orderservice.repository.OrderStatusHistoryRepository;
import feign.FeignException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.anil.ecommerce.orderservice.dto.OrderStatusHistoryResponse;
import jakarta.persistence.OptimisticLockException;
import org.springframework.dao.OptimisticLockingFailureException;

import java.util.List;
import java.math.BigDecimal;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductClient productClient;
    private final OrderStatusHistoryRepository orderStatusHistoryRepository;

    public OrderService(
            OrderRepository orderRepository,
            ProductClient productClient,
            OrderStatusHistoryRepository orderStatusHistoryRepository
    ) {
        this.orderRepository = orderRepository;
        this.productClient = productClient;
        this.orderStatusHistoryRepository = orderStatusHistoryRepository;
    }

    @Transactional
    public OrderResponse createOrder(UUID userId, CreateOrderRequest request) {

        Order order = new Order();
        order.setUserId(userId);
        order.setStatus(OrderStatus.PENDING);

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItemRequest itemRequest : request.items()) {

            ProductResponse product;

            try {
                product = productClient.getProductById(itemRequest.productId());

            } catch (FeignException.NotFound exception) {
                throw new ProductNotFoundException(itemRequest.productId());

            } catch (FeignException exception) {
                throw new ProductServiceUnavailableException(
                        "Unable to retrieve product details. Product Service returned HTTP "
                                + exception.status()
                );
            }

            if (product == null) {
                throw new ProductServiceUnavailableException(
                        "Product Service returned an empty response."
                );
            }

            if (!product.active()) {
                throw new IllegalArgumentException(
                        "Product is not available: " + product.name()
                );
            }

            BigDecimal subtotal = product.price()
                    .multiply(BigDecimal.valueOf(itemRequest.quantity()));

            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(product.id());
            orderItem.setProductName(product.name());
            orderItem.setQuantity(itemRequest.quantity());
            orderItem.setUnitPrice(product.price());
            orderItem.setSubtotal(subtotal);

            order.addItem(orderItem);

            totalAmount = totalAmount.add(subtotal);
        }

        order.setTotalAmount(totalAmount);

        Order savedOrder = orderRepository.save(order);

        // Record initial order status
        OrderStatusHistory history = new OrderStatusHistory(
                savedOrder.getId(),
                null,
                savedOrder.getStatus(),
                userId
        );

        orderStatusHistoryRepository.save(history);

        return OrderMapper.toOrderResponse(savedOrder);
    }

    public OrderResponse getOrderById(UUID orderId, UUID userId) {

        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        return OrderMapper.toOrderResponse(order);
    }

    public Page<OrderResponse> getOrdersByUserId(
            UUID userId,
            OrderStatus status,
            Pageable pageable
    ) {

        Page<Order> orders;

        if (status != null) {
            orders = orderRepository.findAllByUserIdAndStatus(
                    userId,
                    status,
                    pageable
            );
        } else {
            orders = orderRepository.findAllByUserId(userId, pageable);
        }

        return orders.map(OrderMapper::toOrderResponse);
    }

    @Transactional
    public OrderResponse cancelOrder(UUID orderId, UUID userId) {

        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new OrderCancellationNotAllowedException(orderId);
        }

        OrderStatus previousStatus = order.getStatus();

        order.setStatus(OrderStatus.CANCELLED);

        Order savedOrder = orderRepository.save(order);

        OrderStatusHistory history = new OrderStatusHistory(
                savedOrder.getId(),
                previousStatus,
                savedOrder.getStatus(),
                userId
        );

        orderStatusHistoryRepository.save(history);

        return OrderMapper.toOrderResponse(savedOrder);
    }


    @Transactional
    public OrderResponse updateOrderStatus(
            UUID orderId,
            OrderStatus newStatus,
            UUID adminUserId
    ) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        OrderStatus previousStatus = order.getStatus();

        if (!previousStatus.canTransitionTo(newStatus)) {
            throw new InvalidOrderStatusTransitionException(
                    orderId,
                    previousStatus,
                    newStatus
            );
        }

        order.setStatus(newStatus);

        Order savedOrder = orderRepository.save(order);

        OrderStatusHistory history = new OrderStatusHistory(
                savedOrder.getId(),
                previousStatus,
                savedOrder.getStatus(),
                adminUserId
        );

        orderStatusHistoryRepository.save(history);

        return OrderMapper.toOrderResponse(savedOrder);
    }


    public Page<OrderResponse> getAllOrders(
            OrderStatus status,
            Pageable pageable
    ) {
        Page<Order> orders;

        if (status != null) {
            orders = orderRepository.findAllByStatus(status, pageable);
        } else {
            orders = orderRepository.findAll(pageable);
        }

        return orders.map(OrderMapper::toOrderResponse);
    }


    public Page<OrderStatusHistoryResponse> getOrderStatusHistory(
            UUID orderId,
            UUID userId,
            Pageable pageable
    ) {
        orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        return orderStatusHistoryRepository
                .findAllByOrderId(orderId, pageable)
                .map(OrderMapper::toHistoryResponse);
    }



    public Page<OrderStatusHistoryResponse> getAdminOrderStatusHistory(
            UUID orderId,
            Pageable pageable
    ) {
        if (!orderRepository.existsById(orderId)) {
            throw new OrderNotFoundException(orderId);
        }

        return orderStatusHistoryRepository
                .findAllByOrderId(orderId, pageable)
                .map(OrderMapper::toHistoryResponse);
    }


}