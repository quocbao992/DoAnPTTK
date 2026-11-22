package vn.doan.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

import vn.doan.dto.request.ProductRequest;
import vn.doan.dto.response.ProductResponse;
import vn.doan.service.ProductService;

@RestController
@RequestMapping("/api/product")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // cho admin
    @GetMapping("/admin")
    public ResponseEntity<List<ProductResponse>> getAllProduct() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    // cho khach hang
    @GetMapping
    public ResponseEntity<List<ProductResponse>> getAllActiveProduct() {
        return ResponseEntity.ok(productService.getAllActiveProducts());
    }

    @GetMapping("/{productId}")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable String productId) {
        return ResponseEntity.ok(productService.getProductById(productId));
    }

    @GetMapping("/search/{name}")
    public ResponseEntity<List<ProductResponse>> getProductByName(@PathVariable String name) {
        return ResponseEntity.ok(productService.searchProductsByName(name));
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProductResponse>> searchProductByQuery(@RequestParam String name) {
        return ResponseEntity.ok(productService.searchProductsByName(name));
    }

    @GetMapping("/stock/{min}")
    public ResponseEntity<List<ProductResponse>> getProductWithStock(@PathVariable long min) {
        return ResponseEntity.ok(productService.getProductsWithStockGreaterThan(min));
    }

    @PostMapping("/create")
    public ResponseEntity<ProductResponse> createProduct(@RequestBody ProductRequest request) {
        ProductResponse response = productService.createProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/admin/update/{productId}")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable String productId,
            @RequestBody ProductRequest request) {
        return ResponseEntity.ok(productService.updateProduct(productId, request));
    }

    @DeleteMapping("/admin/delete/{productId}")
    public ResponseEntity<Map<String, String>> deleteProduct(@PathVariable String productId) {
        productService.deleteProduct(productId);
        return ResponseEntity.ok(Map.of("message", "Ngừng bán sản phẩm thành công!"));
    }
}
