package com.moo.orders.client;

import com.moo.orders.dto.InventoryProductResponse;
import com.moo.orders.dto.ReserveStockRequest;
import com.moo.orders.dto.ReserveStockResponse;
import com.moo.orders.exception.InsufficientStockException;
import com.moo.orders.exception.InventoryServiceException;
import com.moo.orders.exception.ProductNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

@Component
public class InventoryClient {
    
    private final RestTemplate restTemplate;
    private final String inventoryServiceUrl;
    
    public InventoryClient(RestTemplate restTemplate, 
                          @Value("${inventory.service.url}") String inventoryServiceUrl) {
        this.restTemplate = restTemplate;
        this.inventoryServiceUrl = inventoryServiceUrl;
    }
    
    public InventoryProductResponse checkProduct(String productId) {
        try {
            String url = inventoryServiceUrl + "/inventory/" + productId;
            return restTemplate.getForObject(url, InventoryProductResponse.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ProductNotFoundException("Product not found: " + productId);
        } catch (ResourceAccessException e) {
            throw new InventoryServiceException("Inventory service is unreachable or timed out");
        } catch (Exception e) {
            throw new InventoryServiceException("Error communicating with inventory service: " + e.getMessage());
        }
    }
    
    public ReserveStockResponse reserveStock(String productId, Integer quantity) {
        try {
            String url = inventoryServiceUrl + "/inventory/" + productId + "/reserve";
            ReserveStockRequest request = new ReserveStockRequest(quantity);
            ReserveStockResponse response = restTemplate.postForObject(url, request, ReserveStockResponse.class);
            
            if (response != null && !response.isReserved()) {
                throw new InsufficientStockException(
                    response.getReason() != null ? response.getReason() : "Insufficient stock"
                );
            }
            
            return response;
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.CONFLICT) {
                throw new InsufficientStockException("Insufficient stock for product: " + productId);
            } else if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new ProductNotFoundException("Product not found: " + productId);
            }
            throw new InventoryServiceException("Error reserving stock: " + e.getMessage());
        } catch (ResourceAccessException e) {
            throw new InventoryServiceException("Inventory service is unreachable or timed out");
        } catch (InsufficientStockException | ProductNotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new InventoryServiceException("Error communicating with inventory service: " + e.getMessage());
        }
    }
}
