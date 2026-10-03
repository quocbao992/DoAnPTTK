package vn.doan.domain;

import java.time.LocalDateTime;
import java.util.Set;

public class Payment {
    private static final Set<String> VALID_METHODS = Set.of("CASH", "BANK_TRANSFER", "CARD");
    private static final Set<String> VALID_STATUSES = Set.of("PENDING", "PAID", "FAILED", "REFUNDED");

    private String id;
    private String orderId;
    private long totalAmount;
    private String paymentMethod;
    private String paymentStatus;
    private LocalDateTime paymentDate;
    
    public Payment() {
    }

    public Payment(String id, String orderId, long totalAmount, String paymentMethod, String paymentStatus,
            LocalDateTime paymentDate) {
        this.id = id;
        this.orderId = orderId;
        this.totalAmount = totalAmount;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
        this.paymentDate = paymentDate;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public long getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(long totalAmount) {
        if (totalAmount < 0) {
            throw new IllegalArgumentException("Số tiền thanh toán không được âm");
        }
        this.totalAmount = totalAmount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        if (paymentMethod == null || !VALID_METHODS.contains(paymentMethod)) {
            throw new IllegalArgumentException("Phương thức thanh toán không hợp lệ: " + paymentMethod);
        }
        this.paymentMethod = paymentMethod;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        if (paymentStatus == null || !VALID_STATUSES.contains(paymentStatus)) {
            throw new IllegalArgumentException("Trạng thái thanh toán không hợp lệ: " + paymentStatus);
        }
        this.paymentStatus = paymentStatus;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }
        
    public boolean isPending() {
        return "PENDING".equals(paymentStatus);
    }

    public boolean isPaid() {
        return "PAID".equals(paymentStatus);
    }

    public void markPaid(LocalDateTime paidAt) {
        if (paidAt == null) {
            throw new IllegalArgumentException("Thời gian thanh toán không được để trống");
        }

        if (!isPending()) {
            throw new IllegalStateException(
                    "Giao dịch không còn ở trạng thái chờ"
            );
        }

        paymentStatus = "PAID";
        paymentDate = paidAt;
    }

    public void markFailed() {
        if (!isPending()) {
            throw new IllegalStateException(
                    "Giao dịch không còn ở trạng thái chờ"
            );
        }

        paymentStatus = "FAILED";
    }

    public void validate() {
        requireText(id, "Mã thanh toán không được để trống");
        requireText(orderId, "Mã đơn hàng không được để trống");
        if (totalAmount < 0) {
            throw new IllegalStateException("Số tiền thanh toán không được âm");
        }
        if (paymentMethod == null || !VALID_METHODS.contains(paymentMethod)) {
            throw new IllegalStateException("Phương thức thanh toán không hợp lệ: " + paymentMethod);
        }
        if (paymentStatus == null || !VALID_STATUSES.contains(paymentStatus)) {
            throw new IllegalStateException("Trạng thái thanh toán không hợp lệ: " + paymentStatus);
        }
        if (("PAID".equals(paymentStatus) || "REFUNDED".equals(paymentStatus)) && paymentDate == null) {
            throw new IllegalStateException("Thanh toán thành công phải có thời gian thanh toán");
        }
    }

    private static void requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(message);
        }
    }
}
