package vn.doan.service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.doan.domain.Product;
import vn.doan.dto.request.ProductRequest;
import vn.doan.dto.response.ProductResponse;
import vn.doan.repository.ProductRepository;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Optional<Product> getProductById(String id) {
        validateId(id);
        return productRepository.findByID(id);
    }

    public List<Product> searchProductsByName(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            throw new IllegalArgumentException("Từ khóa tìm kiếm không được để trống.");
        }
        return productRepository.searchByName(keyword.trim());
    }

    public List<Product> getProductsByPriceRange(long min, long max) {
        if (min < 0 || max < 0) {
            throw new IllegalArgumentException("Giá sản phẩm không được âm.");
        }
        if (min > max) {
            throw new IllegalArgumentException("Giá tối thiểu không được lớn hơn giá tối đa.");
        }
        return productRepository.findByPriceRange(min, max);
    }

    public List<Product> getProductsWithStockGreaterThan(long min) {
        if (min < 0) {
            throw new IllegalArgumentException("Số lượng tồn kho tối thiểu không được âm.");
        }
        return productRepository.findByStockQuantityGreaterThan(min);
    }

    public List<Product> getOutOfStockProducts() {
        return productRepository.findOutOfStock();
    }

    
    public Product getProductForPurchase(String id, long quantity) {
        validateId(id);
        if (quantity <= 0) {
            throw new IllegalArgumentException("Số lượng mua phải lớn hơn 0.");
        }

        Product product = productRepository.findByID(id)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy sản phẩm có mã: " + id));
        if (product.getStockQuantity() < quantity) {
            throw new IllegalStateException(
                    "Sản phẩm " + id + " không đủ tồn kho. Hiện còn: " + product.getStockQuantity());
        }
        return product;
    }
    @Transactional
    public void purchaseProduct(String productId, long quantity) {
        validateId(productId);
        if (quantity <= 0) {
            throw new IllegalArgumentException("Số lượng mua phải lớn hơn 0.");
        }

        int updatedRows = productRepository.decreaseStockIfAvailable(productId, quantity);
        if (updatedRows == 0) {
            Product product = productRepository.findByID(productId)
                    .orElseThrow(() -> new NoSuchElementException("Không tìm thấy sản phẩm có mã: " + productId));
            throw new IllegalStateException(
                    "Sản phẩm " + productId + " không đủ tồn kho. Hiện còn: " + product.getStockQuantity());
        }
    }

    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Thông tin sản phẩm không được để trống.");
        }
        String generatedId = "PROD_" + UUID.randomUUID().toString().substring(0, 8);
        Product product = new Product(
            generatedId,
            request.getName(),
            request.getPrice(),
            request.getStockQuantity(),
            request.getDescription(),
            request.getImageUrl()
        );
        validateProduct(product);
        if (productRepository.findByID(product.getId()).isPresent()) {
            throw new IllegalArgumentException("Mã sản phẩm đã tồn tại: " + product.getId());
        }

        productRepository.save(product);
        return new ProductResponse(product);
    }


    @Transactional
    public ProductResponse updateProduct(String id, ProductRequest request) {
        validateId(id);
        if (request == null) {
            throw new IllegalArgumentException("Thông tin sản phẩm không được để trống.");
        }
        Product product = productRepository.findByID(id)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy sản phẩm có mã: " + id));

        product.setName(request.getName());
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setDescription(request.getDescription());
        product.setImageUrl(request.getImageUrl());

        validateProduct(product);
        productRepository.update(product);

        return new ProductResponse(product);
    }

    @Transactional
    public void updateProduct(Product product) {
        validateProduct(product);
        if (productRepository.findByID(product.getId()).isEmpty()) {
            throw new NoSuchElementException("Không tìm thấy sản phẩm có mã: " + product.getId());
        }
        productRepository.update(product);
    }

    @Transactional
    public void deleteProduct(String id) {
        validateId(id);
        if (productRepository.findByID(id).isEmpty()) {
            throw new NoSuchElementException("Không tìm thấy sản phẩm có mã: " + id);
        }
        productRepository.delete(id);
    }

    private void validateProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Thông tin sản phẩm không được để trống.");
        }
        product.validate();
    }

    private void validateId(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Mã sản phẩm không được để trống.");
        }
    }

    @Transactional
    public void restoreStock(String productId, long quantity) {
        validateId(productId);
        if (quantity <= 0) throw new IllegalArgumentException("So luong hoan kho phai lon hon 0.");
        productRepository.increaseStock(productId, quantity);
    }
}
