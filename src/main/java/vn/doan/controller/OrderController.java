package vn.doan.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.doan.domain.Invoices;
import vn.doan.domain.Order;
import vn.doan.domain.OrderItem;
import vn.doan.domain.Payment;
import vn.doan.domain.enums.OrderStatus;
import vn.doan.dto.request.OrderRequest;
import vn.doan.dto.response.OrderItemResponse;
import vn.doan.dto.response.OrderResponse;
import vn.doan.dto.response.PaymentUrlResponse;
import vn.doan.repository.InvoicesRepository;
import vn.doan.repository.PaymentRepository;
import vn.doan.service.OrderService;
import vn.doan.service.PaymentService;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired(required = false)
    private PaymentRepository paymentRepository;

    @Autowired(required = false)
    private InvoicesRepository invoicesRepository;

    @Autowired(required = false)
    private PaymentService paymentService;

    // 1. API Tạo đơn hàng mới (POST /api/orders/checkout)
    @PostMapping("/checkout")
    public ResponseEntity<?> createOrder(@RequestBody OrderRequest request) {
        if (request.getCustomerId() == null || request.getCustomerId().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "Mã khách hàng không được để trống!",
                    "error", "Mã khách hàng không được để trống!"));
        }
        if (request.getItems() == null || request.getItems().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "Giỏ hàng không được để trống!",
                    "error", "Giỏ hàng không được để trống!"));
        }

        List<OrderItem> domainItems = new ArrayList<>();
        for (var itemReq : request.getItems()) {
            OrderItem item = new OrderItem();
            item.setPackageId(itemReq.getPackageId());
            item.setProductId(itemReq.getProductId());
            item.setQuantity(itemReq.getQuantity());
            item.setPrice(itemReq.getPrice());
            domainItems.add(item);
        }

        Order order = orderService.createOrder(request.getCustomerId(), domainItems);
        return ResponseEntity.status(HttpStatus.CREATED).body(toOrderResponse(order));
    }

    // 2. API Xem chi tiết đơn hàng (GET /api/orders/{id})
    @GetMapping("/{id}")
    public ResponseEntity<?> getOrderDetails(@PathVariable String id) {
        Order order = orderService.getOrderDetails(id);
        return ResponseEntity.ok(toOrderResponse(order));
    }

    @PostMapping("/{id}/retry-payment")
    public ResponseEntity<PaymentUrlResponse> retryOrderPayment(
            @PathVariable String id,
            @RequestBody(required = false) Map<String, String> body) {
        String method = body != null ? body.get("paymentMethod") : null;
        return ResponseEntity.ok(paymentService.retryPayment(id, method));
    }

    // 3. API Hủy đơn hàng (PUT /api/orders/{id}/cancel)
    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelOrder(@PathVariable String id, @RequestBody(required = false) Map<String, String> body) {
        String reason = (body != null) ? body.getOrDefault("reason", "Không có lý do") : "Không có lý do";
        orderService.cancelOrder(id, reason);
        return ResponseEntity.ok(Map.of("message", "Hủy đơn hàng thành công và đã hoàn trả kho!"));
    }

// xem toan bo ds hoa don cho admin

    @GetMapping("/admin/all")
    public ResponseEntity<?> getAllOrders() {
        List<Order> orders = orderService.getAllOrders();
        List<OrderResponse> responseList = orders.stream()
                .map(this::toOrderResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseList);
    }

// xem danh sach don mua cua customer
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<?> getOrdersByCustomer(@PathVariable String customerId) {
        List<Order> orders = orderService.getOrdersByCustomer(customerId);
        List<OrderResponse> responseList = orders.stream()
                .map(this::toOrderResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseList);
    }

    @PutMapping("/admin/{id}/status")
    public ResponseEntity<?> updateOrderStatus(@PathVariable String id, @RequestBody Map<String, String> body) {
        try {
            String newStatus = body.get("status");
            if (newStatus == null || newStatus.isBlank()) {
                return ResponseEntity.badRequest().body(Map.of(
                        "message", "Trạng thái mới không được để trống",
                        "error", "Trạng thái mới không được để trống"));
            }

            // Chuyển đổi String từ JSON sang kiểu Enum OrderStatus (dùng .toUpperCase() để tránh lỗi do gõ hoa/thường)
            OrderStatus statusEnum = OrderStatus.valueOf(newStatus.toUpperCase());
            // Truyền kiểu Enum vào Service
            orderService.updateOrderStatus(id, statusEnum);
            return ResponseEntity.ok(Map.of("message", "Cập nhật trạng thái đơn hàng thành công"));
        } catch (IllegalArgumentException e) {
            // Bắt lỗi nếu client truyền linh tinh một trạng thái không tồn tại trong Enum
            String msg = "Trạng thái không hợp lệ: " + e.getMessage();
            return ResponseEntity.badRequest().body(Map.of("message", msg, "error", msg));
        }
    }

    private OrderResponse toOrderResponse(Order order) {
        List<OrderItemResponse> itemResponses = order.getItems().stream()
                .map(i -> new OrderItemResponse(i.getId(), i.getPackageId(), i.getProductId(), i.getQuantity(), i.getPrice()))
                .collect(Collectors.toList());

        boolean paid = order.getStatus() == OrderStatus.COMPLETED;
        String paymentStatus = paid ? "SUCCESS" : (order.getStatus() == OrderStatus.CANCELLED ? "CANCELLED" : "PENDING");

        if (!paid && paymentRepository != null) {
            try {
                List<Payment> payments = paymentRepository.findByOrderId(order.getId());
                if (!payments.isEmpty()) {
                    Payment latest = payments.get(payments.size() - 1);
                    if (latest.getPaymentStatus() != null) {
                        paymentStatus = latest.getPaymentStatus().name();
                    }
                }
            } catch (Exception ignored) {}
        }

        long totalPaid = paid ? order.getTotalAmount() : 0L;
        String invoiceNumber = null;
        if (paid && invoicesRepository != null) {
            try {
                Optional<Invoices> invOpt = invoicesRepository.findByOrderId(order.getId());
                if (invOpt.isPresent()) {
                    Invoices inv = invOpt.get();
                    invoiceNumber = inv.getInvoiceNumber();
                    totalPaid = inv.getTotalPaid();
                }
            } catch (Exception ignored) {}
        }

        Instant expiredAt = null;
        long expiredAtMs = 0L;
        long remainingSeconds = 0L;
        if (order.getStatus() == OrderStatus.PENDING && order.getCreatedAt() != null) {
            expiredAt = orderService.getOrderExpiredAt(order);
            if (expiredAt != null) {
                expiredAtMs = expiredAt.toEpochMilli();
                remainingSeconds = Math.max(0L, Duration.between(Instant.now(), expiredAt).getSeconds());
            }
        }

        return new OrderResponse(
                order.getId(),
                order.getCustomerId(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getCreatedAt(),
                itemResponses,
                paymentStatus,
                paid,
                totalPaid,
                invoiceNumber,
                expiredAt,
                expiredAtMs,
                remainingSeconds
        );
    }
}
