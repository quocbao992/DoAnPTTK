package vn.doan.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;
import vn.doan.service.ProductService; // Import ProductService của bạn

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    @Autowired
    private ProductService productService; // 1. Tiêm ProductService vào Controller

    @GetMapping("/admin/summary")
    public ResponseEntity<?> getProductSummary(HttpSession session) {
        String role = (String) session.getAttribute("CURRENT_USER_ROLE");
        if (role == null || !"ADMIN".equalsIgnoreCase(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Bạn không có quyền truy cập!"));
        }

        try {
            // 2. Lấy số liệu thực tế
            long activeCount = productService.countActive();
            long pausedCount = productService.countPaused();
            long soldCount = 0L; // Bổ sung hàm đếm sold từ OrderService nếu cần

            Map<String, Object> summary = Map.of(
                "totalSold", soldCount,
                "totalActive", activeCount,
                "totalPaused", pausedCount
            );
            return ResponseEntity.ok(summary);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/admin/products")
    public ResponseEntity<?> getProductAnalytics(HttpSession session) {
        String role = (String) session.getAttribute("CURRENT_USER_ROLE");
        if (role == null || !"ADMIN".equalsIgnoreCase(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Bạn không có quyền truy cập!"));
        }

        try {
            // 3. Truyền số liệu thực tế vào mảng thống kê
            long activeCount = productService.countActive();
            long pausedCount = productService.countPaused();
            long soldCount = 0L;

            List<Map<String, Object>> productStats = List.of(
                Map.of(
                    "status", "ACTIVE",
                    "count", activeCount
                ),
                Map.of(
                    "status", "PAUSED",
                    "count", pausedCount
                ),
                Map.of(
                    "status", "SOLD",
                    "count", soldCount
                )
            );
            return ResponseEntity.ok(productStats);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}