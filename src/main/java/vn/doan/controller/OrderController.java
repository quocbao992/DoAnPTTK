package vn.doan.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.doan.domain.Order;
import vn.doan.domain.OrderItem;
import vn.doan.dto.request.OrderRequest;
import vn.doan.dto.response.OrderItemResponse;
import vn.doan.dto.response.OrderResponse;
import vn.doan.service.OrderService;
import vn.doan.domain.enums.OrderStatus; 
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    // 1. API Tạo đơn hàng mới (POST /api/orders/checkout)
    @PostMapping("/checkout")
    public ResponseEntity<?> createOrder(@RequestBody OrderRequest request) {
        try {
            if (request.getCustomerId() == null || request.getCustomerId().isBlank()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Mã khách hàng không được để trống!"));
            }
            if (request.getItems() == null || request.getItems().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Giỏ hàng không được để trống!"));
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

            List<OrderItemResponse> itemResponses = order.getItems().stream()
                    .map(i -> new OrderItemResponse(i.getId(), i.getPackageId(), i.getProductId(), i.getQuantity(), i.getPrice()))
                    .collect(Collectors.toList());

            OrderResponse responseDto = new OrderResponse(
                    order.getId(),
                    order.getCustomerId(),
                    order.getTotalAmount(),
                    order.getStatus(),
                    order.getCreatedAt(),
                    itemResponses
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // 2. API Xem chi tiết đơn hàng (GET /api/orders/{id})
    @GetMapping("/{id}")
    public ResponseEntity<?> getOrderDetails(@PathVariable String id) {
        try {
            Order order = orderService.getOrderDetails(id);

            List<OrderItemResponse> itemResponses = order.getItems().stream()
                    .map(i -> new OrderItemResponse(i.getId(), i.getPackageId(), i.getProductId(), i.getQuantity(), i.getPrice()))
                    .collect(Collectors.toList());

            OrderResponse responseDto = new OrderResponse(
                    order.getId(),
                    order.getCustomerId(),
                    order.getTotalAmount(),
                    order.getStatus(),
                    order.getCreatedAt(),
                    itemResponses
            );

            return ResponseEntity.ok(responseDto);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    // 3. API Hủy đơn hàng (PUT /api/orders/{id}/cancel)
    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelOrder(@PathVariable String id, @RequestBody(required = false) Map<String, String> body) {
        try {
            String reason = (body != null) ? body.getOrDefault("reason", "Không có lý do") : "Không có lý do";
            orderService.cancelOrder(id, reason);
            
            return ResponseEntity.ok(Map.of("message", "Hủy đơn hàng thành công và đã hoàn trả kho!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
// xem toan bo ds hoa don cho admin

    @GetMapping("/admin/all")
    public ResponseEntity<?> getAllOrders() {
        try {
            List<Order> orders = orderService.getAllOrders(); 

            List<OrderResponse> responseList = new ArrayList<>();
            for (Order order : orders) {
                List<OrderItemResponse> itemResponses = order.getItems().stream()
                        .map(i -> new OrderItemResponse(i.getId(), i.getPackageId(), i.getProductId(), i.getQuantity(), i.getPrice()))
                        .collect(Collectors.toList());

                responseList.add(new OrderResponse(
                        order.getId(),
                        order.getCustomerId(),
                        order.getTotalAmount(),
                        order.getStatus(),
                        order.getCreatedAt(),
                        itemResponses
                ));
            }

            return ResponseEntity.ok(responseList);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
// xem danh sach don mua cua customer
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<?> getOrdersByCustomer(@PathVariable String customerId) {
        try {
            List<Order> orders = orderService.getOrdersByCustomer(customerId);

            List<OrderResponse> responseList = new ArrayList<>();
            for (Order order : orders) {
                List<OrderItemResponse> itemResponses = order.getItems().stream()
                        .map(i -> new OrderItemResponse(i.getId(), i.getPackageId(), i.getProductId(), i.getQuantity(), i.getPrice()))
                        .collect(Collectors.toList());

                responseList.add(new OrderResponse(
                        order.getId(),
                        order.getCustomerId(),
                        order.getTotalAmount(),
                        order.getStatus(),
                        order.getCreatedAt(),
                        itemResponses
                ));
            }

            return ResponseEntity.ok(responseList);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    @PutMapping("/admin/{id}/status")
    public ResponseEntity<?> updateOrderStatus(@PathVariable String id, @RequestBody Map<String, String> body) {
      try {
    String newStatus = body.get("status");
    if (newStatus == null || newStatus.isBlank()) {
        return ResponseEntity.badRequest().body(Map.of("error", "Trạng thái mới không được để trống"));
    }

    // Chuyển đổi String từ JSON sang kiểu Enum OrderStatus (dùng .toUpperCase() để tránh lỗi do gõ hoa/thường)
    OrderStatus statusEnum = OrderStatus.valueOf(newStatus.toUpperCase());

    // Truyền kiểu Enum vào Service
    orderService.updateOrderStatus(id, statusEnum);

    return ResponseEntity.ok(Map.of("message", "Cập nhật trạng thái đơn hàng thành công"));
} catch (IllegalArgumentException e) {
    // Bắt lỗi nếu client truyền linh tinh một trạng thái không tồn tại trong Enum
    return ResponseEntity.badRequest().body(Map.of("error", "Trạng thái không hợp lệ: " + e.getMessage()));
} catch (Exception e) {
    return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
}
    }
}