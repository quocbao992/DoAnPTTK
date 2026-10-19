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
     * Khách bấm mua -> tạo giao dich PENDING và trả về thông tin checkout và ảnh QR
     */
    @PostMapping
    public ResponseEntity<?> createPayment(@RequestBody PaymentCreateRequest request) {
        Map<String, Object> responseData = paymentService.initiatePayment(request);
        return ResponseEntity.ok(responseData);
    }

    /**
     * Nút giả lập xác nhận thanh toán -> trên frontend gọi API này
     */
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
                "message", "Không tìm thấy đơn hàng hoặc đơn đã thanh toán trước đó"
            ));
        }
    }

    // Tra cứu trạng thái đơn hàng (để Frontend check nếu cần)
    @GetMapping("/status/{orderId}")
    public ResponseEntity<?> getStatus(@PathVariable String orderId) {
        String status = paymentService.getPaymentStatusByOrderId(orderId);
        return ResponseEntity.ok(Map.of("orderId", orderId, "status", status));
    }
}
