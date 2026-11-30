package vn.doan.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import vn.doan.domain.Cart;
import vn.doan.dto.request.CartItemRequest;
import vn.doan.service.CartService;

@RestController
@RequestMapping("/api/cart")
public class CartController {
    @Autowired
    private CartService cartService;

    private String resolveUserOrCustomerId(String explicitCustomerId, HttpServletRequest request) {
        if (explicitCustomerId != null && !explicitCustomerId.isBlank()) {
            return explicitCustomerId.trim();
        }
        if (request != null) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                Object uid = session.getAttribute("CURRENT_USER_ID");
                if (uid != null && !uid.toString().isBlank()) {
                    return uid.toString().trim();
                }
            }
            String auth = request.getHeader("Authorization");
            if (auth != null && auth.startsWith("Bearer SESSION_")) {
                String uid = auth.substring("Bearer SESSION_".length()).trim();
                if (!uid.isBlank()) {
                    return uid;
                }
            }
        }
        return null;
    }

    @GetMapping
    public ResponseEntity<?> getCurrentCart(
            @RequestParam(required = false) String customerId,
            HttpServletRequest request) {
        Cart currentCart = cartService.getCart(resolveUserOrCustomerId(customerId, request));
        return ResponseEntity.ok(currentCart);
    }

    @PostMapping("/add-item")
    public ResponseEntity<?> addItemToCart(
            @RequestParam(required = false) String customerId,
            @RequestBody CartItemRequest item,
            HttpServletRequest request) {
        String resolvedId = resolveUserOrCustomerId(
                customerId != null && !customerId.isBlank() ? customerId : (item != null ? item.getCustomerId() : null),
                request
        );
        cartService.addItem(resolvedId, item);
        return ResponseEntity.ok(cartService.getCart(resolvedId));
    }

    @PutMapping("/update-quantity")
    public ResponseEntity<?> updateQuantity(
            @RequestParam(required = false) String customerId,
            @RequestBody CartItemRequest item,
            HttpServletRequest request) {
        String resolvedId = resolveUserOrCustomerId(
                customerId != null && !customerId.isBlank() ? customerId : (item != null ? item.getCustomerId() : null),
                request
        );
        cartService.updateQuantity(resolvedId, item.getId(), item.getQuantity(), item.isPackage());
        return ResponseEntity.ok(cartService.getCart(resolvedId));
    }

    @DeleteMapping("/item")
    public ResponseEntity<?> removeItem(
            @RequestParam(required = false) String customerId,
            @RequestParam String id,
            @RequestParam boolean isPackage,
            HttpServletRequest request) {
        String resolvedId = resolveUserOrCustomerId(customerId, request);
        cartService.removeItem(resolvedId, id, isPackage);
        return ResponseEntity.ok(cartService.getCart(resolvedId));
    }

    @DeleteMapping
    public ResponseEntity<?> clear(
            @RequestParam(required = false) String customerId,
            HttpServletRequest request) {
        String resolvedId = resolveUserOrCustomerId(customerId, request);
        cartService.clear(resolvedId);
        return ResponseEntity.ok(cartService.getCart(resolvedId));
    }
}
