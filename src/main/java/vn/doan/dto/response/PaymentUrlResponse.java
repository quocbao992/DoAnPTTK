package vn.doan.dto.response;

public class PaymentUrlResponse {
    private String orderId;
    private String paymentUrl;

    public PaymentUrlResponse() {}

    public PaymentUrlResponse(String orderId, String paymentUrl) {
        this.orderId = orderId;
        this.paymentUrl = paymentUrl;
    }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public String getPaymentUrl() { return paymentUrl; }
    public void setPaymentUrl(String paymentUrl) { this.paymentUrl = paymentUrl; }
}