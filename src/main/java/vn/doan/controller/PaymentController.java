package vn.doan.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.doan.dto.request.PaymentCreateRequest;
import vn.doan.dto.response.PaymentUrlResponse;
import vn.doan.service.PaymentService;

import java.util.Map;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping
    public ResponseEntity<PaymentUrlResponse> createPayment(@RequestBody PaymentCreateRequest request) {
        PaymentUrlResponse response = paymentService.createPaymentUrl(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/mock-success")
    public ResponseEntity<?> mockSuccess(@RequestBody Map<String, String> payload) {
        String orderId = payload.get("orderId");
        if (orderId == null || orderId.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Thiếu orderId"));
        }

        boolean success = paymentService.confirmMockSuccess(orderId);
        if (success) {
            return ResponseEntity.ok(Map.of(
                "status", "SUCCESS",
                "message", "Thanh toán thành công (Mock)",
                "orderId", orderId
            ));
        } else {
            return ResponseEntity.badRequest().body(Map.of(
                "status", "FAILED",
                "message", "Không tìm thấy đơn hàng hoặc đơn đã xử lý trước đó"
            ));
        }
    }

    @GetMapping("/status/{orderId}")
    public ResponseEntity<?> getStatus(@PathVariable String orderId) {
        String status = paymentService.getPaymentStatusByOrderId(orderId);
        return ResponseEntity.ok(Map.of("orderId", orderId, "status", status));
    }
}