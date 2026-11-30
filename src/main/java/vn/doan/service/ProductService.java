package vn.doan.service;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.doan.config.InsufficientStockException;
import vn.doan.domain.Product;
import vn.doan.dto.request.ProductRequest;
import vn.doan.dto.response.ProductResponse;
import vn.doan.repository.ProductRepository;
import vn.doan.util.ValidationUtils;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {
        return convertProductsToResponses(productRepository.findAll());
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getAllActiveProducts() {
        return convertProductsToResponses(productRepository.findAllActive());
    }

    @Transactional(readOnly = true)
    public ProductResponse getProductById(String id) {
        validateId(id);
        Product product = productRepository.findActiveByID(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Không tìm thấy sản phẩm đang hoạt động có mã: " + id));
        return convertProductToResponse(product);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> searchProductsByName(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            throw new IllegalArgumentException("Từ khóa tìm kiếm không được để trống.");
        }
        String normalizedKeyword = ValidationUtils.normalizeVietnamese(keyword);
        List<Product> activeProducts = productRepository.findAllActive();
        List<Product> matched = new ArrayList<>();
        for (Product product : activeProducts) {
            String normalizedName = ValidationUtils.normalizeVietnamese(product.getName());
            if (normalizedName.contains(normalizedKeyword)) {
                matched.add(product);
            }
        }
        return convertProductsToResponses(matched);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsByPriceRange(long min, long max) {
        if (min < 0 || max < 0) {
            throw new IllegalArgumentException("Giá sản phẩm không được âm.");
        }
        if (min > max) {
            throw new IllegalArgumentException("Giá tối thiểu không được lớn hơn giá tối đa.");
        }
        return convertProductsToResponses(productRepository.findByPriceRange(min, max));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsWithStockGreaterThan(long min) {
        if (min < 0) {
            throw new IllegalArgumentException("Số lượng tồn kho tối thiểu không được âm.");
        }
        return convertProductsToResponses(productRepository.findByStockQuantityGreaterThan(min));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getOutOfStockProducts() {
        return convertProductsToResponses(productRepository.findOutOfStock());
    }

    @Transactional(readOnly = true)
    public Product getProductForPurchase(String id, long quantity) {
        validateId(id);
        if (quantity <= 0) {
            throw new IllegalArgumentException("Số lượng mua phải lớn hơn 0.");
        }

        Product product = productRepository.findActiveByID(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Không tìm thấy sản phẩm đang hoạt động có mã: " + id));
        if (product.getStockQuantity() < quantity) {
            throw new InsufficientStockException(
                    product.getId(),
                    product.getName(),
                    quantity,
                    product.getStockQuantity());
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
            throw new InsufficientStockException(
                    product.getId(),
                    product.getName(),
                    quantity,
                    product.getStockQuantity());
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
                request.getImageUrl(),
                true
        );
        validateProduct(product);
        if (productRepository.findByID(product.getId()).isPresent()) {
            throw new IllegalArgumentException("Mã sản phẩm đã tồn tại: " + product.getId());
        }

        productRepository.save(product);
        return convertProductToResponse(product);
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
        if (request.getStatus() != null) {
            if (Boolean.TRUE.equals(request.getStatus())) {
                product.activate();
            } else {
                product.deactivate();
            }
        }

        validateProduct(product);
        productRepository.update(product);

        return convertProductToResponse(product);
    }

    @Transactional
    public void deleteProduct(String id) {
        validateId(id);
        int updatedRows = productRepository.deactivate(id);
        if (updatedRows == 0) {
            throw new NoSuchElementException(
                    "Không tìm thấy sản phẩm hoặc sản phẩm đã ngừng bán: " + id);
        }
    }

    private ProductResponse convertProductToResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getStockQuantity(),
                product.getDescription(),
                product.getImageUrl(),
                product.isStatus());
    }

    private List<ProductResponse> convertProductsToResponses(List<Product> products) {
        List<ProductResponse> responses = new ArrayList<>();
        for (Product product : products) {
            responses.add(convertProductToResponse(product));
        }
        return responses;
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

    @Transactional(readOnly = true)
    public long countActive() {
        return productRepository.countActive();
    }

    @Transactional(readOnly = true)
    public long countPaused() {
        return productRepository.countPaused();
    }

    @Transactional(readOnly = true)
    public long countAll() {
        return productRepository.countAll();
    }
}
