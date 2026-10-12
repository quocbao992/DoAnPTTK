package vn.doan.repository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import vn.doan.domain.Order; 
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import vn.doan.domain.enums.OrderStatus;

@SuppressWarnings("null")
@Repository
public class OrderRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private OrderItemRepository orderItemRepository;

    private final RowMapper<Order> orderRowMapper = (rs, rowNum) -> {
        Order order = new Order();
        order.setId(rs.getString("id")); 
        order.setCustomerId(rs.getString("customerId")); 
        order.setTotalAmount(rs.getLong("totalAmount"));
        String statusStr = rs.getString("status");
        if (statusStr != null) {
            order.setStatus(OrderStatus.valueOf(statusStr));
        }
        
        Timestamp createdAt = rs.getTimestamp("createdAt"); 
        if (createdAt != null) {
            order.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        return order;
    };

    @Transactional
    public int save(Order order) {
        order.validate();
        String sql = "INSERT INTO orders (id, customerId, totalAmount, status, createdAt) VALUES (?, ?, ?, ?, ?)";
        int inserted = jdbcTemplate.update(sql,
                order.getId(),
                order.getCustomerId(),
                order.getTotalAmount(),
                order.getStatus().name(),
                order.getCreatedAt() != null ? Timestamp.valueOf(order.getCreatedAt()) : null
        );
        for (var item : order.getItems()) {
            orderItemRepository.save(item);
        }
        return inserted;
    }

    public Order findById(String id) {
        String sql = "SELECT * FROM orders WHERE id = ?";
        List<Order> orders = jdbcTemplate.query(sql, orderRowMapper, id);
        if (orders.isEmpty()) {
            return null;
        }

        Order order = orders.get(0);
        order.restoreItems(orderItemRepository.findByOrderId(id));
        return order;
    }

    public List<Order> findByCustomerId(String customerId) {
        String sql = "SELECT * FROM orders WHERE customerId = ? ORDER BY createdAt DESC";
        return restoreItems(jdbcTemplate.query(sql, orderRowMapper, customerId));
    }

    public List<Order> findByStatus(String status) {
        String sql = "SELECT * FROM orders WHERE status = ?";
        return restoreItems(jdbcTemplate.query(sql, orderRowMapper, status));
    }

    public List<Order> findOrdersByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        String sql = "SELECT * FROM orders WHERE createdAt BETWEEN ? AND ?";
        return restoreItems(jdbcTemplate.query(
                sql, orderRowMapper, Timestamp.valueOf(startDate), Timestamp.valueOf(endDate)));
    }
    public List<Order> findByUserId(String userId){
         String sql = "SELECT o.* FROM orders o JOIN customer c ON o.customerId = c.id " +
                 "WHERE c.userId = ? ORDER BY o.createdAt DESC";
        return restoreItems(jdbcTemplate.query(sql, orderRowMapper, userId));
    }

    private List<Order> restoreItems(List<Order> orders) {
        for (Order order : orders) {
            order.restoreItems(orderItemRepository.findByOrderId(order.getId()));
        }
        return orders;
    }
    //Tim don hang theo id cua cus
    public List<Map<String, Object>> findOrdersByCustomerId(String customerId) {
       String sql = "SELECT id, totalAmount, status, createdAt FROM orders " +
             "WHERE customerId = ? ORDER BY createdAt DESC";
        return jdbcTemplate.queryForList(sql, customerId);
    }
    // Lay chi tiet don hang tu id 1 don hang
    public List<Map<String, Object>> findOrderItemsByOrderId(String orderId) {
        String sql = "SELECT oi.id, oi.quantity, oi.price, " +
                     "COALESCE(p.name, pkg.name) AS itemName, " +
                     "CASE WHEN oi.productId IS NOT NULL THEN 'PRODUCT' ELSE 'PACKAGE' END AS itemType " +
                     "FROM order_items oi " +
                     "LEFT JOIN product p ON oi.productId = p.id " +
                     "LEFT JOIN package pkg ON oi.packageId = pkg.id " +
                     "WHERE oi.orderId = ?";
        return jdbcTemplate.queryForList(sql, orderId);
    }

    public void updateTotalAmount(String orderId, long finalTotalAmount){
        String sql = "UPDATE orders SET totalAmount = ? WHERE id = ?";
        jdbcTemplate.update(sql, finalTotalAmount, orderId);
    }
    // Câu lệnh cập nhật trạng thái đơn hàng theo ID xuống database
    public void updateOrderStatus(String orderId, OrderStatus status) {
        jdbcTemplate.update("UPDATE orders SET status = ? WHERE id = ?", status.name(), orderId);
    }
    public List<Order> findAll() {
    String sql = "SELECT * FROM orders ORDER BY createdAt DESC";
    return restoreItems(jdbcTemplate.query(sql, orderRowMapper));
}
}
