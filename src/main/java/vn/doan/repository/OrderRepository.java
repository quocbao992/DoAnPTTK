package vn.doan.repository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import vn.doan.domain.Order; 
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
@SuppressWarnings("null")
@Repository
public class OrderRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<Order> orderRowMapper = (rs, rowNum) -> {
        Order order = new Order();
        order.setId(rs.getString("id")); 
        order.setCustomerId(rs.getString("customerId")); 
        order.setTotalAmount(rs.getLong("totalAmount"));
        order.setStatus(rs.getString("status"));
        
        Timestamp createdAt = rs.getTimestamp("createdAt"); 
        if (createdAt != null) {
            order.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        return order;
    };

    public int save(Order order) {
        String sql = "INSERT INTO orders (id, customerId, totalAmount, status, createdAt) VALUES (?, ?, ?, ?, ?)";
        return jdbcTemplate.update(sql,
                order.getId(),
                order.getCustomerId(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getCreatedAt() != null ? Timestamp.valueOf(order.getCreatedAt()) : null
        );
    }

    public Order findById(String id) {
        String sql = "SELECT * FROM orders WHERE id = ?";
        List<Order> orders = jdbcTemplate.query(sql, orderRowMapper, id);
        return orders.isEmpty() ? null : orders.get(0);
    }

    public List<Order> findByCustomerId(String customerId) {
    
        String sql = "SELECT * FROM orders WHERE customerId = ? ORDER BY createdAt DESC";
        return jdbcTemplate.query(sql, orderRowMapper, customerId);
    }

    public List<Order> findByStatus(String status) {
        String sql = "SELECT * FROM orders WHERE status = ?";
        return jdbcTemplate.query(sql, orderRowMapper, status);
    }

    public List<Order> findOrdersByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        String sql = "SELECT * FROM orders WHERE createdAt BETWEEN ? AND ?";
        return jdbcTemplate.query(sql, orderRowMapper, Timestamp.valueOf(startDate), Timestamp.valueOf(endDate));
    }
}
