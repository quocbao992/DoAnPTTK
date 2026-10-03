package vn.doan.repository;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import vn.doan.domain.OrderItem;
@SuppressWarnings("null")

@Repository
public class OrderItemRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<OrderItem> orderItemRowMapper = (rs, rowNum) -> new OrderItem(
            rs.getString("id"),
            rs.getString("orderId"),
            rs.getString("packageId"),
            rs.getString("productId"),
            rs.getLong("quantity"),
            rs.getLong("price"));

    public int saveProductItem(OrderItem item) {
        String sql = "INSERT INTO order_items (id, orderId, packageId, productId, quantity, price) " +
                 "VALUES (?, ?, NULL, ?, ?, ?)";
        return jdbcTemplate.update(
                sql,
                item.getId(),
                item.getOrderId(),
                item.getProductId(),
                item.getQuantity(),
                item.getPrice()
        );
    }
    public int savePackage(OrderItem item) {
        String sql = "INSERT INTO order_items (id, orderId, packageId, productId, quantity, price) " +
                 "VALUES (?, ?, ?, NULL, 1, ?)";
        return jdbcTemplate.update(
                sql,
                item.getId(),
                item.getOrderId(),
                item.getPackageId(),
                item.getPrice()
        );
    }

    public int save(OrderItem item) {
        item.validate();
        String sql = "INSERT INTO order_items (id, orderId, packageId, productId, quantity, price) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        return jdbcTemplate.update(
                sql,
                item.getId(),
                item.getOrderId(),
                item.getPackageId(),
                item.getProductId(),
                item.getQuantity(),
                item.getPrice()
        );
    }

    public List<OrderItem> findByOrderId(String orderId) {
        String sql = "SELECT * FROM order_items WHERE orderId = ?";
        return jdbcTemplate.query(sql, orderItemRowMapper, orderId);
    }

    public OrderItem findById(String id) {
        String sql = "SELECT * FROM order_items WHERE id = ?";
        return jdbcTemplate.queryForObject(sql, orderItemRowMapper, id);
    }

    public int deleteByOrderId(String orderId) {
        String sql = "DELETE FROM order_items WHERE orderId = ?";
        return jdbcTemplate.update(sql, orderId);
    }

}
