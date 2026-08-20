package com.example.ordermanagement.controller;

import com.example.ordermanagement.dto.OrderRequest;
import com.example.ordermanagement.model.OrderStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OrderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createOrderShouldReturnCreatedOrder() throws Exception {
        OrderRequest request = new OrderRequest();
        request.setCustomerId("CUST-900");
        request.setProductName("Tablet");
        request.setQuantity(1);
        request.setUnitPrice(new java.math.BigDecimal("350.00"));

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerId").value("CUST-900"))
                .andExpect(jsonPath("$.totalPrice").value(350.00))
                .andExpect(jsonPath("$.status").value(OrderStatus.CREATED.name()));
    }

    @Test
    void getOrderByIdShouldReturnOrder() throws Exception {
        OrderRequest request = new OrderRequest();
        request.setCustomerId("CUST-901");
        request.setProductName("Laptop");
        request.setQuantity(1);
        request.setUnitPrice(new java.math.BigDecimal("1200.00"));

        String responseBody = mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long id = objectMapper.readTree(responseBody).get("id").asLong();

        mockMvc.perform(get("/api/orders/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));
    }

    @Test
    void updateOrderShouldChangeFieldsAndStatus() throws Exception {
        OrderRequest request = new OrderRequest();
        request.setCustomerId("CUST-902");
        request.setProductName("Monitor");
        request.setQuantity(2);
        request.setUnitPrice(new java.math.BigDecimal("200.00"));

        String responseBody = mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long id = objectMapper.readTree(responseBody).get("id").asLong();

        OrderRequest updateRequest = new OrderRequest();
        updateRequest.setCustomerId("CUST-902");
        updateRequest.setProductName("Gaming Monitor");
        updateRequest.setQuantity(1);
        updateRequest.setUnitPrice(new java.math.BigDecimal("450.00"));

        mockMvc.perform(put("/api/orders/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productName").value("Gaming Monitor"))
                .andExpect(jsonPath("$.totalPrice").value(450.00));
    }

    @Test
    void cancelOrderShouldReturnNoContent() throws Exception {
        OrderRequest request = new OrderRequest();
        request.setCustomerId("CUST-903");
        request.setProductName("Keyboard");
        request.setQuantity(1);
        request.setUnitPrice(new java.math.BigDecimal("40.00"));

        String responseBody = mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long id = objectMapper.readTree(responseBody).get("id").asLong();

        mockMvc.perform(delete("/api/orders/{id}", id))
                .andExpect(status().isNoContent());
    }

    @Test
    void invalidOrderShouldReturnBadRequest() throws Exception {
        OrderRequest request = new OrderRequest();
        request.setCustomerId("");
        request.setProductName("Phone");
        request.setQuantity(1);
        request.setUnitPrice(new java.math.BigDecimal("100.00"));

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }
}
