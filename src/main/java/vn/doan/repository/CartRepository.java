package vn.doan.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import jakarta.annotation.PostConstruct;
import vn.doan.domain.CartItem;
import vn.doan.domain.Package;
import vn.doan.domain.Product;

@SuppressWarnings("null")
@Repository
public class CartRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<CartItem> cartItemRowMapper = (rs, rowNum) -> {
        String packageId = rs.getString("packageId");
        String productId = rs.getString("productId");
        int quantity = rs.getInt("quantity");

        if (packageId != null) {
            Package pkg = new Package(
                    packageId,
                    rs.getString("pkgName"),
                    rs.getString("pkgDescription"),
                    rs.getLong("durationInDays"),
                    rs.getLong("pkgPrice"),
                    rs.getBoolean("pkgStatus")
            );
            return new CartItem(pkg);
        }

        Product product = new Product(
                productId,
                rs.getString("prodName"),
                rs.getLong("prodPrice"),
                rs.getLong("stockQuantity"),
                rs.getString("prodDescription"),
                rs.getString("imageUrl"),
                rs.getBoolean("prodStatus")
        );
        return new CartItem(product, quantity);
    };

    @PostConstruct
    public void ensureTablesExist() {
        if (jdbcTemplate == null) {
            return;
        }
        try {
            jdbcTemplate.execute(
                    "IF OBJECT_ID(N'dbo.cart', N'U') IS NULL " +
                    "BEGIN " +
                    "CREATE TABLE dbo.cart (" +
                    "id NVARCHAR(50) NOT NULL PRIMARY KEY, " +
                    "customerId NVARCHAR(50) NOT NULL UNIQUE, " +
                    "createdAt DATETIME2 NOT NULL DEFAULT SYSUTCDATETIME(), " +
                    "updatedAt DATETIME2 NOT NULL DEFAULT SYSUTCDATETIME(), " +
                    "CONSTRAINT fk_cart_customer FOREIGN KEY (customerId) REFERENCES dbo.customer(id) ON DELETE CASCADE" +
                    ") END"
            );
            jdbcTemplate.execute(
                    "IF OBJECT_ID(N'dbo.cart_items', N'U') IS NULL " +
                    "BEGIN " +
                    "CREATE TABLE dbo.cart_items (" +
                    "id NVARCHAR(50) NOT NULL PRIMARY KEY, " +
                    "cartId NVARCHAR(50) NOT NULL, " +
                    "packageId NVARCHAR(50) NULL, " +
                    "productId NVARCHAR(50) NULL, " +
                    "quantity BIGINT NOT NULL DEFAULT 1, " +
                    "CONSTRAINT fk_cart_items_cart FOREIGN KEY (cartId) REFERENCES dbo.cart(id) ON DELETE CASCADE, " +
                    "CONSTRAINT fk_cart_items_package FOREIGN KEY (packageId) REFERENCES dbo.package(id), " +
                    "CONSTRAINT fk_cart_items_product FOREIGN KEY (productId) REFERENCES dbo.product(id), " +
                    "CONSTRAINT ck_cart_items_quantity CHECK (quantity > 0)" +
                    ") END"
            );
        } catch (Exception ignored) {
        }
    }

    public Optional<String> findCartIdByCustomerId(String customerId) {
        try {
            String id = jdbcTemplate.queryForObject(
                    "SELECT id FROM cart WHERE customerId = ?",
                    String.class,
                    customerId
            );
            return Optional.ofNullable(id);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public String getOrCreateCartId(String customerId) {
        Optional<String> existing = findCartIdByCustomerId(customerId);
        if (existing.isPresent()) {
            return existing.get();
        }
        String cartId = "CART_" + UUID.randomUUID().toString().substring(0, 8);
        jdbcTemplate.update(
                "INSERT INTO cart (id, customerId) VALUES (?, ?)",
                cartId,
                customerId
        );
        return cartId;
    }

    public List<CartItem> findItemsByCustomerId(String customerId) {
        String sql = "SELECT ci.id, ci.packageId, ci.productId, ci.quantity, " +
                "p.name AS prodName, p.price AS prodPrice, p.stockQuantity, p.description AS prodDescription, p.imageUrl, p.status AS prodStatus, " +
                "pkg.name AS pkgName, pkg.description AS pkgDescription, pkg.durationInDays, pkg.price AS pkgPrice, pkg.status AS pkgStatus " +
                "FROM cart_items ci " +
                "JOIN cart c ON ci.cartId = c.id " +
                "LEFT JOIN product p ON ci.productId = p.id " +
                "LEFT JOIN package pkg ON ci.packageId = pkg.id " +
                "WHERE c.customerId = ?";
        return jdbcTemplate.query(sql, cartItemRowMapper, customerId);
    }

    public Optional<Integer> findProductQuantity(String cartId, String productId) {
        try {
            Integer qty = jdbcTemplate.queryForObject(
                    "SELECT quantity FROM cart_items WHERE cartId = ? AND productId = ?",
                    Integer.class,
                    cartId,
                    productId
            );
            return Optional.ofNullable(qty);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public boolean existsPackageInCart(String cartId, String packageId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM cart_items WHERE cartId = ? AND packageId = ?",
                Integer.class,
                cartId,
                packageId
        );
        return count != null && count > 0;
    }

    public void addPackageItem(String cartId, String packageId) {
        String itemId = "CI_" + UUID.randomUUID().toString().substring(0, 8);
        jdbcTemplate.update(
                "INSERT INTO cart_items (id, cartId, packageId, productId, quantity) VALUES (?, ?, ?, NULL, 1)",
                itemId,
                cartId,
                packageId
        );
        touchCart(cartId);
    }

    public void addOrUpdateProductItem(String cartId, String productId, int quantity) {
        Optional<Integer> existing = findProductQuantity(cartId, productId);
        if (existing.isPresent()) {
            jdbcTemplate.update(
                    "UPDATE cart_items SET quantity = ? WHERE cartId = ? AND productId = ?",
                    quantity,
                    cartId,
                    productId
            );
        } else {
            String itemId = "CI_" + UUID.randomUUID().toString().substring(0, 8);
            jdbcTemplate.update(
                    "INSERT INTO cart_items (id, cartId, packageId, productId, quantity) VALUES (?, ?, NULL, ?, ?)",
                    itemId,
                    cartId,
                    productId,
                    quantity
            );
        }
        touchCart(cartId);
    }

    public int updateProductQuantity(String cartId, String productId, int quantity) {
        int rows = jdbcTemplate.update(
                "UPDATE cart_items SET quantity = ? WHERE cartId = ? AND productId = ?",
                quantity,
                cartId,
                productId
        );
        if (rows > 0) {
            touchCart(cartId);
        }
        return rows;
    }

    public void removeItem(String cartId, String itemId, boolean isPackage) {
        if (isPackage) {
            jdbcTemplate.update(
                    "DELETE FROM cart_items WHERE cartId = ? AND packageId = ?",
                    cartId,
                    itemId
            );
        } else {
            jdbcTemplate.update(
                    "DELETE FROM cart_items WHERE cartId = ? AND productId = ?",
                    cartId,
                    itemId
            );
        }
        touchCart(cartId);
    }

    public void clearCart(String customerId) {
        Optional<String> cartId = findCartIdByCustomerId(customerId);
        if (cartId.isPresent()) {
            jdbcTemplate.update("DELETE FROM cart_items WHERE cartId = ?", cartId.get());
            touchCart(cartId.get());
        }
    }

    private void touchCart(String cartId) {
        try {
            jdbcTemplate.update("UPDATE cart SET updatedAt = SYSUTCDATETIME() WHERE id = ?", cartId);
        } catch (Exception ignored) {
        }
    }
}
