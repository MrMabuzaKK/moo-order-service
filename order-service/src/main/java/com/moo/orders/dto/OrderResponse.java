package com.moo.orders.dto;

import com.moo.orders.model.Order;
import com.moo.orders.model.OrderStatus;

import java.time.Instant;

public class OrderResponse {
    
    private String orderId;
    private String customerId;
    private String productId;
    private Integer quantity;
    private OrderStatus status;
    private Instant createdAt;
    
    public OrderResponse() {}
    
    public OrderResponse(Order order) {
        this.orderId = order.getOrderId();
        this.customerId = order.getCustomerId();
        this.productId = order.getProductId();
        this.quantity = order.getQuantity();
        this.status = order.getStatus();
        this.createdAt = order.getCreatedAt();
    }
    
    public String getOrderId() {
        return orderId;
    }
    
    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }
    
    public String getCustomerId() {
        return customerId;
    }
    
    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }
    
    public String getProductId() {
        return productId;
    }
    
    public void setProductId(String productId) {
        this.productId = productId;
    }
    
    public Integer getQuantity() {
        return quantity;
    }
    
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
    
    public OrderStatus getStatus() {
        return status;
    }
    
    public void setStatus(OrderStatus status) {
        this.status = status;
    }
    
    public Instant getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
