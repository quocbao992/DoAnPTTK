package vn.doan.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    @GetMapping("/admin/summary")
    public ResponseEntity<?> getProductSummary(HttpSession session) {
        String role = (String) session.getAttribute("CURRENT_USER_ROLE");
        if (role == null || !"ADMIN".equalsIgnoreCase(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Bạn không có quyền truy cập!"));
        }

        try {
            Map<String, Object> summary = Map.of(
                "totalSold", 0L,
                "totalActive", 0L,
                "totalPaused", 0L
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
            List<Map<String, Object>> productStats = List.of(
                Map.of(
                    "status", "ACTIVE",
                    "count", 0L
                ),
                Map.of(
                    "status", "PAUSED",
                    "count", 0L
                ),
                Map.of(
                    "status", "SOLD",
                    "count", 0L
                )
            );
            return ResponseEntity.ok(productStats);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}