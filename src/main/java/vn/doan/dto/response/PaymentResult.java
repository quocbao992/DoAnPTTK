package vn.doan.dto.response;

public class PaymentResult{
    private boolean success;
    private String message;
    private String orderId;

    public PaymentResult(boolean success, String message, String orderId){
        this.success = success;
        this.message = message;
        this.orderId = orderId;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage(){
        return message;
    }

    public String getOrderId(){
        return orderId;
    }
}