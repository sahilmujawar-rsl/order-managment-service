package com.example.ordermanagement.service;

import com.example.ordermanagement.dto.OrderRequest;
import com.example.ordermanagement.dto.OrderResponse;
import com.example.ordermanagement.exception.InvalidOrderStateException;
import com.example.ordermanagement.exception.OrderNotFoundException;
import com.example.ordermanagement.model.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class OrderServiceTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("DELETE FROM orders");
    }

    @Test
    void createOrderShouldCalculateTotalPriceAndSetStatus() {
        OrderRequest request = new OrderRequest();
        request.setCustomerId("CUST-100");
        request.setProductName("Phone");
        request.setQuantity(2);
        request.setUnitPrice(new BigDecimal("500.00"));

        OrderResponse response = orderService.createOrder(request);

        assertNotNull(response.getId());
        assertEquals(new BigDecimal("1000.00"), response.getTotalPrice());
        assertEquals(OrderStatus.CREATED, response.getStatus());
    }

    @Test
    void findOrderByIdShouldReturnSavedOrder() {
        OrderRequest request = new OrderRequest();
        request.setCustomerId("CUST-200");
        request.setProductName("Monitor");
        request.setQuantity(1);
        request.setUnitPrice(new BigDecimal("450.00"));

        OrderResponse created = orderService.createOrder(request);

        OrderResponse found = orderService.findOrderById(created.getId());

        assertEquals(created.getId(), found.getId());
        assertEquals("Monitor", found.getProductName());
    }

    @Test
    void updateOrderShouldUpdateFieldsAndRecalculateTotal() {
        OrderRequest createRequest = new OrderRequest();
        createRequest.setCustomerId("CUST-300");
        createRequest.setProductName("Keyboard");
        createRequest.setQuantity(1);
        createRequest.setUnitPrice(new BigDecimal("30.00"));

        OrderResponse created = orderService.createOrder(createRequest);

        OrderRequest updateRequest = new OrderRequest();
        updateRequest.setCustomerId("CUST-300");
        updateRequest.setProductName("Mechanical Keyboard");
        updateRequest.setQuantity(2);
        updateRequest.setUnitPrice(new BigDecimal("50.00"));

        OrderResponse updated = orderService.updateOrder(created.getId(), updateRequest);

        assertEquals("Mechanical Keyboard", updated.getProductName());
        assertEquals(new BigDecimal("100.00"), updated.getTotalPrice());
    }

    @Test
    void cancelOrderShouldSetCancelledStatus() {
        OrderRequest request = new OrderRequest();
        request.setCustomerId("CUST-400");
        request.setProductName("Headset");
        request.setQuantity(1);
        request.setUnitPrice(new BigDecimal("80.00"));

        OrderResponse created = orderService.createOrder(request);

        orderService.cancelOrder(created.getId());

        OrderResponse cancelled = orderService.findOrderById(created.getId());
        assertEquals(OrderStatus.CANCELLED, cancelled.getStatus());
    }

    @Test
    void findOrderByIdShouldThrowWhenIdDoesNotExist() {
        assertThrows(OrderNotFoundException.class, () -> orderService.findOrderById(99L));
    }

    @Test
    void createOrderShouldRejectBlankValues() {
        OrderRequest request = new OrderRequest();
        request.setCustomerId(" ");
        request.setProductName("Tablet");
        request.setQuantity(1);
        request.setUnitPrice(new BigDecimal("200.00"));

        assertThrows(InvalidOrderStateException.class, () -> orderService.createOrder(request));
    }

    @Test
    void cancelOrderShouldRejectDuplicateCancellation() {
        OrderRequest request = new OrderRequest();
        request.setCustomerId("CUST-500");
        request.setProductName("Mouse");
        request.setQuantity(2);
        request.setUnitPrice(new BigDecimal("25.00"));

        OrderResponse created = orderService.createOrder(request);
        orderService.cancelOrder(created.getId());

        assertThrows(InvalidOrderStateException.class, () -> orderService.cancelOrder(created.getId()));
    }

    @Test
    void orderStatusTransitionShouldPreventRollbackFromCancelledToConfirmed() {
        OrderRequest request = new OrderRequest();
        request.setCustomerId("CUST-600");
        request.setProductName("Camera");
        request.setQuantity(1);
        request.setUnitPrice(new BigDecimal("900.00"));

        OrderResponse created = orderService.createOrder(request);
        orderService.cancelOrder(created.getId());

        OrderRequest updateRequest = new OrderRequest();
        updateRequest.setCustomerId("CUST-600");
        updateRequest.setProductName("Camera");
        updateRequest.setQuantity(1);
        updateRequest.setUnitPrice(new BigDecimal("900.00"));
        updateRequest.setStatus(OrderStatus.CONFIRMED);

        assertThrows(InvalidOrderStateException.class, () -> orderService.updateOrder(created.getId(), updateRequest));
    }

    @Test
    void findAllOrdersShouldReturnAllCreatedAndCancelledOrders() {
        OrderRequest first = new OrderRequest();
        first.setCustomerId("CUST-700");
        first.setProductName("Router");
        first.setQuantity(1);
        first.setUnitPrice(new BigDecimal("100.00"));

        OrderRequest second = new OrderRequest();
        second.setCustomerId("CUST-701");
        second.setProductName("Printer");
        second.setQuantity(2);
        second.setUnitPrice(new BigDecimal("50.00"));

        orderService.createOrder(first);
        orderService.createOrder(second);

        List<OrderResponse> orders = orderService.findAllOrders();

        assertEquals(2, orders.size());
    }
}
