package vn.doan.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.doan.domain.Cart;

@RestController 
@RequestMapping("/api/cart") 
public class CartController {
    @Autowired 
    private Cart cart;
    
    @GetMapping("/{customerId}")
    public ResponseEntity<?> getCurrentCart(@PathVariable String customerId){
        cart.getItems();
    }
}
