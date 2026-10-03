package vn.doan.repository;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import vn.doan.domain.Order_Items;
@SuppressWarnings("null")

@Repository
public class OrderItemRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<Order_Items> orderItemRowMapper = (rs, rowNum) -> {
        Order_Items item = new Order_Items();
        item.setId(rs.getString("id"));
        item.setOrderId(rs.getString("order_id"));
        item.setPackageId(rs.getString("package_id"));
        item.setProductId(rs.getString("product_id"));
        item.setQuantity(rs.getLong("quantity"));
        item.setPrice(rs.getLong("price"));
        return item;
    };

    public int saveProductItem(Order_Items item) {
        String sql = "INSERT INTO order_items (id, order_id, package_id, product_id, quantity, price) " +
                     "VALUES (?, ?, Null, ?, ?, ?)";
        return jdbcTemplate.update(
                sql,
                item.getId(),
                item.getOrderId(),
                item.getProductId(),
                item.getQuantity(),
                item.getPrice()
        );
    }
    public int savePackage(Order_Items item) {
        String sql = "INSERT INTO order_items (id, order_id, package_id, product_id, quantity, price) " +
                     "VALUES (?, ?, ?, NUll, 1, ?)";
        return jdbcTemplate.update(
                sql,
                item.getId(),
                item.getOrderId(),
                item.getPackageId(),
                item.getPrice()
        );
    }

    public List<Order_Items> findByOrderId(String orderId) {
        String sql = "SELECT * FROM order_items WHERE order_id = ?";
        return jdbcTemplate.query(sql, orderItemRowMapper, orderId);
    }

    public Order_Items findById(String id) {
        String sql = "SELECT * FROM order_items WHERE id = ?";
        return jdbcTemplate.queryForObject(sql, orderItemRowMapper, id);
    }

    public int deleteByOrderId(String orderId) {
        String sql = "DELETE FROM order_items WHERE order_id = ?";
        return jdbcTemplate.update(sql, orderId);
    }
}