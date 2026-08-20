package com.example.ordermanagement.service;

import com.example.ordermanagement.dto.OrderRequest;
import com.example.ordermanagement.dto.OrderResponse;
import com.example.ordermanagement.exception.InvalidOrderStateException;
import com.example.ordermanagement.exception.OrderNotFoundException;
import com.example.ordermanagement.model.Order;
import com.example.ordermanagement.model.OrderStatus;
import com.example.ordermanagement.repository.OrderRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public OrderResponse createOrder(OrderRequest request) {
        validateOrderRequest(request);

        Order order = new Order();
        order.setCustomerId(request.getCustomerId().trim());
        order.setProductName(request.getProductName().trim());
        order.setQuantity(request.getQuantity());
        order.setUnitPrice(request.getUnitPrice());
        order.setStatus(request.getStatus() != null ? request.getStatus() : OrderStatus.CREATED);
        order.setTotalPrice(calculateTotalPrice(order.getQuantity(), order.getUnitPrice()));

        Instant now = Instant.now();
        order.setCreatedAt(now);
        order.setUpdatedAt(now);

        Order savedOrder = orderRepository.save(order);
        return toResponse(savedOrder);
    }

    public OrderResponse findOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
        return toResponse(order);
    }

    public List<OrderResponse> findAllOrders() {
        return orderRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public OrderResponse updateOrder(Long id, OrderRequest request) {
        Order existingOrder = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));

        if (existingOrder.getStatus() == OrderStatus.CANCELLED) {
            throw new InvalidOrderStateException("Cancelled orders cannot be updated");
        }

        validateOrderRequest(request);

        existingOrder.setCustomerId(request.getCustomerId().trim());
        existingOrder.setProductName(request.getProductName().trim());
        existingOrder.setQuantity(request.getQuantity());
        existingOrder.setUnitPrice(request.getUnitPrice());
        existingOrder.setTotalPrice(calculateTotalPrice(existingOrder.getQuantity(), existingOrder.getUnitPrice()));

        existingOrder.setUpdatedAt(Instant.now());

        if (request.getStatus() != null) {
            validateStatusTransition(existingOrder.getStatus(), request.getStatus());
            existingOrder.setStatus(request.getStatus());
            existingOrder.setUpdatedAt(Instant.now());
        }

        return toResponse(orderRepository.save(existingOrder));
    }

    public void cancelOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new InvalidOrderStateException("Order is already cancelled");
        }

        order.setStatus(OrderStatus.CANCELLED);
        order.setUpdatedAt(Instant.now());
        orderRepository.save(order);
    }

    private void validateOrderRequest(OrderRequest request) {
        if (request == null) {
            throw new InvalidOrderStateException("Order request is required");
        }

        if (StringUtils.isBlank(request.getCustomerId())) {
            throw new InvalidOrderStateException("customerId must not be blank");
        }

        if (StringUtils.isBlank(request.getProductName())) {
            throw new InvalidOrderStateException("productName must not be blank");
        }

        if (request.getQuantity() == null || request.getQuantity() <= 0) {
            throw new InvalidOrderStateException("quantity must be greater than zero");
        }

        if (request.getUnitPrice() == null || request.getUnitPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidOrderStateException("unitPrice must be positive");
        }
    }

    private void validateStatusTransition(OrderStatus currentStatus, OrderStatus nextStatus) {
        if (currentStatus == OrderStatus.CANCELLED && nextStatus != OrderStatus.CANCELLED) {
            throw new InvalidOrderStateException("A cancelled order cannot transition back to a non-cancelled state");
        }

        if (currentStatus == OrderStatus.CONFIRMED && nextStatus == OrderStatus.CREATED) {
            throw new InvalidOrderStateException("A confirmed order cannot be set back to created");
        }
    }

    private BigDecimal calculateTotalPrice(Integer quantity, BigDecimal unitPrice) {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    private OrderResponse toResponse(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getCustomerId(),
                order.getProductName(),
                order.getQuantity(),
                order.getUnitPrice(),
                order.getTotalPrice(),
                order.getStatus(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }
}
