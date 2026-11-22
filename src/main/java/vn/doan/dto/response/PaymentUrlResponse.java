package vn.doan.dto.response;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

public class PaymentUrlResponse {
    private String orderId;
    private String paymentUrl;
    private Instant expiredAt;
    private long expiredAtMs;
    private long remainingSeconds;
    private long totalAmount;
    private String paymentMethod;
    private String qrCodeUrl;

    public PaymentUrlResponse() {}

    public PaymentUrlResponse(String orderId, String paymentUrl, LocalDateTime expiredAt) {
        this(orderId, paymentUrl,
                expiredAt != null ? expiredAt.atZone(ZoneId.systemDefault()).toInstant() : null,
                0L, null, null);
    }

    public PaymentUrlResponse(String orderId, String paymentUrl, Instant expiredAt,
                              long totalAmount, String paymentMethod, String qrCodeUrl) {
        this.orderId = orderId;
        this.paymentUrl = paymentUrl;
        this.expiredAt = expiredAt;
        this.expiredAtMs = expiredAt != null ? expiredAt.toEpochMilli() : 0L;
        this.remainingSeconds = expiredAt != null
                ? Math.max(0L, java.time.Duration.between(Instant.now(), expiredAt).getSeconds())
                : 0L;
        this.totalAmount = totalAmount;
        this.paymentMethod = paymentMethod;
        this.qrCodeUrl = qrCodeUrl;
    }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public String getPaymentUrl() { return paymentUrl; }
    public void setPaymentUrl(String paymentUrl) { this.paymentUrl = paymentUrl; }

    public Instant getExpiredAt() { return expiredAt; }
    public void setExpiredAt(Instant expiredAt) {
        this.expiredAt = expiredAt;
        this.expiredAtMs = expiredAt != null ? expiredAt.toEpochMilli() : 0L;
        this.remainingSeconds = expiredAt != null
                ? Math.max(0L, java.time.Duration.between(Instant.now(), expiredAt).getSeconds())
                : 0L;
    }

    public long getExpiredAtMs() { return expiredAtMs; }
    public void setExpiredAtMs(long expiredAtMs) { this.expiredAtMs = expiredAtMs; }

    public long getRemainingSeconds() { return remainingSeconds; }
    public void setRemainingSeconds(long remainingSeconds) { this.remainingSeconds = remainingSeconds; }

    public long getTotalAmount() { return totalAmount; }
    public void setTotalAmount(long totalAmount) { this.totalAmount = totalAmount; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getQrCodeUrl() { return qrCodeUrl; }
    public void setQrCodeUrl(String qrCodeUrl) { this.qrCodeUrl = qrCodeUrl; }
}
