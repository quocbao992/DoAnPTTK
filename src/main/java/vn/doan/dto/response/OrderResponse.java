package vn.doan.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public class OrderResponse {
    private String id;
    private String customerId;
    private long totalAmount;
    private String status;
    private LocalDateTime createdAt;
    private List<OrderItemResponse> items;

    public OrderResponse(String id, String customerId, long totalAmount, String status, LocalDateTime createdAt, List<OrderItemResponse> items) {
        this.id = id;
        this.customerId = customerId;
        this.totalAmount = totalAmount;
        this.status = status;
        this.createdAt = createdAt;
        this.items = items;
    }

    public String getId() { return id; }
    public String getCustomerId() { return customerId; }
    public long getTotalAmount() { return totalAmount; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public List<OrderItemResponse> getItems() { return items; }
    
}