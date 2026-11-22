package vn.doan.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import vn.doan.domain.Product;
@SuppressWarnings("null")
@Repository 
public class ProductRepository {
    @Autowired 
    private JdbcTemplate jdbc;
    
    private final RowMapper<Product> pRowMapper = (rs,rowNum) -> new Product(
        rs.getString("id"),
        rs.getString("name"),
        rs.getLong("price"),
        rs.getLong("stockQuantity"),
        rs.getString("description"),
        rs.getString("imageUrl"),
        rs.getBoolean("status")
    );

    public Optional<Product> findByID(String id) {
        String sql = "select * from product where id = ?";
        try {
            Product p = jdbc.queryForObject(sql,pRowMapper,id);
            return Optional.ofNullable(p);
        }
        catch(EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public Optional<Product> findActiveByID(String id) {
        String sql = "select * from product where id = ? and status = 1";
        try {
            Product product = jdbc.queryForObject(sql, pRowMapper, id);
            return Optional.ofNullable(product);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public List<Product> findAll() {
        String sql = "select * from product";
        return jdbc.query(sql,pRowMapper);
    }

    public List<Product> findAllActive() {
        String sql = "select * from product where status = 1";
        return jdbc.query(sql,pRowMapper);
    }

    public List<Product> searchByName(String keyword) {
        String sql = "select * from product where status = 1 and name like ?";
        return jdbc.query(sql, pRowMapper, "%" + keyword + "%");
    }


    public List<Product> findByPriceRange(long min, long max) {
        String sql = "select * from product where status = 1 and price between ? and ?";
        return jdbc.query(sql, pRowMapper,min,max);
    }

    public List<Product> findByStockQuantityGreaterThan(long min) {
        String sql = "select * from product where status = 1 and stockQuantity > ?";
        return jdbc.query(sql,pRowMapper,min);
    }

    public List<Product> findOutOfStock() {
        String sql = "select * from product where status = 1 and stockQuantity <= 0";
        return jdbc.query(sql,pRowMapper);
    }

    public int save(Product product) {
        String sql = """
            INSERT INTO product
                (id, name, price, stockQuantity, description, imageUrl, status)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        return jdbc.update(
            sql,
            product.getId(),
            product.getName(),
            product.getPrice(),
            product.getStockQuantity(),
            product.getDescription(),
            product.getImageUrl(),
            product.isStatus()
        );
    }

    public int update(Product p) {
        String sql = "update product set name = ?, price = ?, stockQuantity = ?, "
                + "description = ?, imageUrl = ?, status = ? where id = ?";
        return jdbc.update(sql, p.getName(), p.getPrice(), p.getStockQuantity(),
                p.getDescription(), p.getImageUrl(), p.isStatus(), p.getId());
    }

    public int deactivate(String id) {
        String sql = """
            UPDATE product
            SET status = 0
            WHERE id = ? AND status = 1
        """;

        return jdbc.update(sql, id);
    }

    public int decreaseStockIfAvailable(String id, long quantity) {
        String sql = "update product set stockQuantity = stockQuantity - ? "
                + "where id = ? and status = 1 and stockQuantity >= ?";
        return jdbc.update(sql, quantity, id, quantity);
    }

    public int increaseStock(String id, long quantity) {
    return jdbc.update("update product set stockQuantity = stockQuantity + ? where id = ?", quantity, id);
    }

    // Đếm tất cả sản phẩm đang hoạt động (status = 1)
    public long countActive() {
        String sql = "select count(*) from product where status = 1";
        Long count = jdbc.queryForObject(sql, Long.class);
        return count != null ? count : 0L;
    }

    // Đếm tất cả sản phẩm tạm dừng / ngừng bán (status = 0)
    public long countPaused() {
        String sql = "select count(*) from product where status = 0";
        Long count = jdbc.queryForObject(sql, Long.class);
        return count != null ? count : 0L;
    }

    // Đếm tổng tất cả sản phẩm trong hệ thống
    public long countAll() {
        String sql = "select count(*) from product";
        Long count = jdbc.queryForObject(sql, Long.class);
        return count != null ? count : 0L;
    }
}
