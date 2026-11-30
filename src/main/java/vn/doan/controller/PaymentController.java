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

    @PostMapping("/retry/{orderId}")
    public ResponseEntity<PaymentUrlResponse> retryPayment(
            @PathVariable String orderId,
            @RequestBody(required = false) Map<String, String> payload) {
        String paymentMethod = payload != null ? payload.get("paymentMethod") : null;
        PaymentUrlResponse response = paymentService.retryPayment(orderId, paymentMethod);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/confirm/{orderId}")
    public ResponseEntity<?> confirmPayment(
            @PathVariable String orderId,
            @RequestBody(required = false) Map<String, String> payload) {
        paymentService.confirmPayment(orderId);
        return ResponseEntity.ok(Map.of(
                "status", "SUCCESS",
                "message", "Thanh toán thành công! Đơn hàng và gói tập của bạn đã được kích hoạt.",
                "orderId", orderId
        ));
    }

    @PostMapping("/mock-success")
    public ResponseEntity<?> mockSuccess(@RequestBody Map<String, String> payload) {
        String orderId = payload.get("orderId");
        if (orderId == null || orderId.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Thiếu orderId"));
        }

        paymentService.confirmPayment(orderId);
        return ResponseEntity.ok(Map.of(
            "status", "SUCCESS",
            "message", "Thanh toán thành công! Đơn hàng và gói tập của bạn đã được kích hoạt.",
            "orderId", orderId
        ));
    }

    @GetMapping("/status/{orderId}")
    public ResponseEntity<?> getStatus(@PathVariable String orderId) {
        String status = paymentService.getPaymentStatusByOrderId(orderId);
        return ResponseEntity.ok(Map.of("orderId", orderId, "status", status));
    }
}
