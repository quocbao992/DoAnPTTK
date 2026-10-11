package vn.doan.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import vn.doan.dto.request.PaymentCallbackDTO;
import vn.doan.dto.request.PaymentCreateRequest;
import vn.doan.dto.response.PaymentResult;
import vn.doan.dto.response.PaymentUrlResponse;
import vn.doan.service.PaymentService;
import vn.doan.domain.Payment;
import vn.doan.domain.enums.PaymentStatus;

import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;


    /**
     * API Tạo link thanh toán
     */
    @PostMapping("/create-url")
    public ResponseEntity<?> createPaymentUrl(@RequestBody PaymentCreateRequest request) {
        if (request.getOrderId() == null || request.getOrderId().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Mã đơn hàng không được để trống"));
        }
        if (request.getPaymentMethod() == null || request.getPaymentMethod().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Phương thức thanh toán không được để trống"));
        }

        String paymentUrl = paymentService.createPaymentUrl(request.getOrderId(), request.getPaymentMethod());
        PaymentUrlResponse response = new PaymentUrlResponse(request.getOrderId(), paymentUrl);
        return ResponseEntity.ok(response);
    }

    /**
     * API tiếp nhận kết quả webhook từ cổng thanh toán
     */
    @PostMapping("/callback")
    public ResponseEntity<?> handlePaymentCallback(@RequestBody PaymentCallbackDTO callbackData) {
        if (callbackData.getOrderId() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Dữ liệu callback không hợp lệ"));
        }

        PaymentResult result = paymentService.handlePaymentCallback(callbackData);
        if (result.getStatus() == PaymentStatus.SUCCESS) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }

    // Tra cứu trạng thái thanh toán để Frontend tự reload
    @GetMapping("/status/{orderId}")
    public ResponseEntity<?> getPaymentStatus(@PathVariable String orderId) {
        List<Payment> payments = paymentService.findByOrderId(orderId);
        if (payments.isEmpty()) {
            return ResponseEntity.ok(Map.of("orderId", orderId, "status", "PENDING"));
        }

        // Lấy bản ghi thanh toán mới nhất
        Payment latest = payments.get(payments.size() - 1);
        return ResponseEntity.ok(Map.of("orderId", orderId, "status", latest.getPaymentStatus()));
    }
}
