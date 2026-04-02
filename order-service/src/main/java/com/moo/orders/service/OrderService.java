package com.moo.orders.service;

import com.moo.orders.client.InventoryClient;
import com.moo.orders.dto.CreateOrderRequest;
import com.moo.orders.dto.OrderResponse;
import com.moo.orders.exception.OrderNotFoundException;
import com.moo.orders.model.Order;
import com.moo.orders.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;
    
    public OrderService(OrderRepository orderRepository, InventoryClient inventoryClient) {
        this.orderRepository = orderRepository;
        this.inventoryClient = inventoryClient;
    }
    
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        inventoryClient.checkProduct(request.getProductId());
        
        inventoryClient.reserveStock(request.getProductId(), request.getQuantity());
        
        Order order = new Order(
            request.getCustomerId(),
            request.getProductId(),
            request.getQuantity()
        );
        
        Order savedOrder = orderRepository.save(order);
        
        return new OrderResponse(savedOrder);
    }
    
    public OrderResponse getOrder(String orderId) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderId));
        
        return new OrderResponse(order);
    }
}
