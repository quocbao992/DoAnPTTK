package vn.doan.dto.request;

public class PaymentCreateRequest {
    private String orderId;
    private String paymentMethod;

    public PaymentCreateRequest() {}

    public PaymentCreateRequest(String orderId, String paymentMethod) {
        this.orderId = orderId;
        this.paymentMethod = paymentMethod;
    }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
}