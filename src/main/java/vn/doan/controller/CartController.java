package vn.doan.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.doan.domain.Cart;
import vn.doan.dto.CartItemRequest;
import vn.doan.service.CartService;


@RestController 
@RequestMapping("/api/cart") 
public class CartController {
    @Autowired 
    private CartService cartService;

    @GetMapping
    public ResponseEntity<?> getCurrentCart(){
        Cart currentCart = cartService.getCart();
        return ResponseEntity.ok(currentCart);
    }

    @PostMapping("/add-item")
    public ResponseEntity<?> addItemToCart(@RequestBody CartItemRequest item) {
        cartService.addItem(item);
        return ResponseEntity.ok(cartService.getCart());
    }

    @PutMapping("/update-quantity")
    public ResponseEntity<?> updateQuantity(@RequestBody CartItemRequest item) {
        cartService.updateQuantity(item.getId(), item.getQuantity());
        return ResponseEntity.ok(cartService.getCart());
    }
}
