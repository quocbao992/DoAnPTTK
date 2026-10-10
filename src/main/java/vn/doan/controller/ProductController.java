package vn.doan.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import vn.doan.dto.request.ProductRequest;
import vn.doan.service.ProductService;

@RestController
@RequestMapping("/api/product")
public class ProductController {
    @Autowired 
    private ProductService productService;

    @GetMapping
    public ResponseEntity<?> getAllProduct() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    @GetMapping("/{productid}")
    public ResponseEntity<?> getProductById(@PathVariable String productid) {
        return ResponseEntity.ok(productService.getProductById(productid));
    }

    @GetMapping("/search/{name}")
    public ResponseEntity<?> getProductByName(@PathVariable String name) {
        return ResponseEntity.ok(productService.searchProductsByName(name));
    }

    @GetMapping("/stock/{min}")
    public ResponseEntity<?> getProductWithStock(@PathVariable long min) {
        return ResponseEntity.ok(productService.getProductsWithStockGreaterThan(min));
    }

    @PostMapping("/create")
    public ResponseEntity<Map<String,String>> createProduct(@RequestBody  ProductRequest pdrequest) {
        productService.createProduct(pdrequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message","Nhập sản phẩm thành công!"));
    }

    @PutMapping("/update/{productid}")
    public ResponseEntity<Map<String,String>> updateProduct(@PathVariable String productid,@RequestBody ProductRequest request) {
        productService.updateProduct(productid, request);
        return ResponseEntity.ok(Map.of("message", "Cập nhật thông tin sản phẩm thành công!"));
    }



    
}
