package com.moo.orders.dto;

public class ReserveStockResponse {
    
    private boolean reserved;
    private Integer remaining;
    private String reason;
    
    public ReserveStockResponse() {}
    
    public boolean isReserved() {
        return reserved;
    }
    
    public void setReserved(boolean reserved) {
        this.reserved = reserved;
    }
    
    public Integer getRemaining() {
        return remaining;
    }
    
    public void setRemaining(Integer remaining) {
        this.remaining = remaining;
    }
    
    public String getReason() {
        return reason;
    }
    
    public void setReason(String reason) {
        this.reason = reason;
    }
}
