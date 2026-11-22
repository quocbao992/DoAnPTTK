package vn.doan.dto.response;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import vn.doan.domain.enums.OrderStatus;

public class OrderResponse {
    private String id;
    private String customerId;
    private long totalAmount;
    private OrderStatus status;
    private LocalDateTime createdAt;
    private List<OrderItemResponse> items;
    private String paymentStatus;
    private boolean paid;
    private long totalPaid;
    private String invoiceNumber;
    private Instant expiredAt;
    private long expiredAtMs;
    private long remainingSeconds;

    public OrderResponse(String id, String customerId, long totalAmount, OrderStatus status, LocalDateTime createdAt, List<OrderItemResponse> items) {
        this(id, customerId, totalAmount, status, createdAt, items,
                status == OrderStatus.COMPLETED ? "SUCCESS" : "PENDING",
                status == OrderStatus.COMPLETED,
                status == OrderStatus.COMPLETED ? totalAmount : 0L,
                null,
                null,
                0L,
                0L);
    }

    public OrderResponse(String id, String customerId, long totalAmount, OrderStatus status, LocalDateTime createdAt,
                         List<OrderItemResponse> items, String paymentStatus, boolean paid, long totalPaid, String invoiceNumber) {
        this(id, customerId, totalAmount, status, createdAt, items, paymentStatus, paid, totalPaid, invoiceNumber, null, 0L, 0L);
    }

    public OrderResponse(String id, String customerId, long totalAmount, OrderStatus status, LocalDateTime createdAt,
                         List<OrderItemResponse> items, String paymentStatus, boolean paid, long totalPaid,
                         String invoiceNumber, Instant expiredAt, long expiredAtMs, long remainingSeconds) {
        this.id = id;
        this.customerId = customerId;
        this.totalAmount = totalAmount;
        this.status = status;
        this.createdAt = createdAt;
        this.items = items;
        this.paymentStatus = paymentStatus;
        this.paid = paid;
        this.totalPaid = totalPaid;
        this.invoiceNumber = invoiceNumber;
        this.expiredAt = expiredAt;
        this.expiredAtMs = expiredAtMs;
        this.remainingSeconds = remainingSeconds;
    }

    public String getId() { return id; }
    public String getCustomerId() { return customerId; }
    public long getTotalAmount() { return totalAmount; }
    public OrderStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public List<OrderItemResponse> getItems() { return items; }
    public String getPaymentStatus() { return paymentStatus; }
    public boolean isPaid() { return paid; }
    public long getTotalPaid() { return totalPaid; }
    public String getInvoiceNumber() { return invoiceNumber; }
    public Instant getExpiredAt() { return expiredAt; }
    public long getExpiredAtMs() { return expiredAtMs; }
    public long getRemainingSeconds() { return remainingSeconds; }
}
