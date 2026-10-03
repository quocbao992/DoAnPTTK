package vn.doan.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import vn.doan.domain.Product;
import vn.doan.repository.ProductRepository;

class ProductServiceTest {
    private StubProductRepository productRepository;
    private ProductService productService;

    @BeforeEach
    void setUp() {
        productRepository = new StubProductRepository();
        productService = new ProductService(productRepository);
    }

    @Test
    void searchProductsByNameTrimsKeyword() {
        Product product = productOf("SP01", 100_000, 10);
        productRepository.products.add(product);

        List<Product> result = productService.searchProductsByName("  áo  ");

        assertEquals("áo", productRepository.lastKeyword);
        assertEquals(List.of(product), result);
    }

    @Test
    void searchProductsByNameRejectsBlankKeyword() {
        assertThrows(IllegalArgumentException.class, () -> productService.searchProductsByName("  "));
        assertEquals(0, productRepository.searchCount);
    }

    @Test
    void getProductsByPriceRangeRejectsInvalidRange() {
        assertThrows(IllegalArgumentException.class,
                () -> productService.getProductsByPriceRange(200_000, 100_000));
        assertEquals(0, productRepository.priceSearchCount);
    }

    @Test
    void createProductSavesValidProduct() {
        Product product = productOf("SP01", 100_000, 10);

        productService.createProduct(product);

        assertEquals(1, productRepository.saveCount);
        assertEquals(Optional.of(product), productRepository.findByID("SP01"));
    }

    @Test
    void getProductForPurchaseReturnsProductWithCurrentPrice() {
        Product product = productOf("SP01", 100_000, 10);
        productRepository.products.add(product);

        Product result = productService.getProductForPurchase("SP01", 3);

        assertEquals(100_000, result.getPrice());
        assertEquals(product, result);
    }

    @Test
    void getProductForPurchaseRejectsInsufficientStock() {
        Product product = productOf("SP01", 100_000, 2);
        productRepository.products.add(product);

        assertThrows(IllegalStateException.class,
                () -> productService.getProductForPurchase("SP01", 3));
    }

    @Test
    void createProductRejectsDuplicateId() {
        Product product = productOf("SP01", 100_000, 10);
        productRepository.products.add(product);

        assertThrows(IllegalArgumentException.class, () -> productService.createProduct(product));
        assertEquals(0, productRepository.saveCount);
    }

    @Test
    void createProductRejectsNegativeStock() {
        Product product = productOf("SP01", 100_000, -1);

        assertThrows(IllegalArgumentException.class, () -> productService.createProduct(product));
        assertEquals(0, productRepository.saveCount);
    }

    @Test
    void updateProductRejectsMissingProduct() {
        Product product = productOf("SP01", 100_000, 10);

        assertThrows(NoSuchElementException.class, () -> productService.updateProduct(product));
        assertEquals(0, productRepository.updateCount);
    }

    @Test
    void deleteProductDeletesExistingProduct() {
        Product product = productOf("SP01", 100_000, 10);
        productRepository.products.add(product);

        productService.deleteProduct("SP01");

        assertEquals(1, productRepository.deleteCount);
        assertEquals(Optional.empty(), productRepository.findByID("SP01"));
    }

    @Test
    void purchaseProductDecreasesStock() {
        Product product = productOf("SP01", 100_000, 10);
        productRepository.products.add(product);

        productService.purchaseProduct("SP01", 3);

        assertEquals(7, product.getStockQuantity());
    }

    @Test
    void purchaseProductRejectsInsufficientStock() {
        Product product = productOf("SP01", 100_000, 2);
        productRepository.products.add(product);

        assertThrows(IllegalStateException.class,
                () -> productService.purchaseProduct("SP01", 3));
        assertEquals(2, product.getStockQuantity());
    }

    private Product productOf(String id, long price, long stockQuantity) {
        return new Product(id, "Áo tập", price, stockQuantity, "Áo thể thao", null);
    }

    private static class StubProductRepository extends ProductRepository {
        private final List<Product> products = new ArrayList<>();
        private int searchCount;
        private int priceSearchCount;
        private int saveCount;
        private int updateCount;
        private int deleteCount;
        private String lastKeyword;

        @Override
        public Optional<Product> findByID(String id) {
            return products.stream().filter(p -> p.getId().equals(id)).findFirst();
        }

        @Override
        public List<Product> searchByName(String keyword) {
            searchCount++;
            lastKeyword = keyword;
            return products.stream()
                    .filter(p -> p.getName().toLowerCase().contains(keyword.toLowerCase()))
                    .toList();
        }

        @Override
        public List<Product> findByPriceRange(long min, long max) {
            priceSearchCount++;
            return products.stream()
                    .filter(p -> p.getPrice() >= min && p.getPrice() <= max)
                    .toList();
        }

        @Override
        public int save(Product product) {
            saveCount++;
            products.add(product);
            return 1;
        }

        @Override
        public int update(Product product) {
            updateCount++;
            return findByID(product.getId()).isPresent() ? 1 : 0;
        }

        @Override
        public int delete(String id) {
            deleteCount++;
            return products.removeIf(p -> p.getId().equals(id)) ? 1 : 0;
        }

        @Override
        public int decreaseStockIfAvailable(String id, long quantity) {
            Optional<Product> product = findByID(id);
            if (product.isEmpty() || !product.get().hasEnoughStock(quantity)) {
                return 0;
            }
            product.get().decreaseStock(quantity);
            return 1;
        }
    }
}
