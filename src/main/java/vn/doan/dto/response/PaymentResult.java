package vn.doan.dto.response;

import vn.doan.domain.enums.PaymentStatus;

public class PaymentResult{
    private PaymentStatus status;
    private String message;
    private String orderId;

    public PaymentResult(PaymentStatus status, String message, String orderId){
        this.status = status;
        this.message = message;
        this.orderId = orderId;
    }

<<<<<<< HEAD
    public boolean isSuccess() {
        return success;
=======
    public PaymentStatus getStatus() {
        return status;
>>>>>>> f25ffcd27baec36a8f5a0fe8e936c7eea2d2fd95
    }

    public String getMessage(){
        return message;
    }

    public String getOrderId(){
        return orderId;
    }
}
