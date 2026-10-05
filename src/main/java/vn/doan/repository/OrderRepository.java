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
        order.setStatus(rs.getString("status"));
        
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
                order.getStatus(),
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
        String sql="SELECT * FROM orders WHERE userId = ?";
        return restoreItems(jdbcTemplate.query(sql, orderRowMapper, userId));
    }

    private List<Order> restoreItems(List<Order> orders) {
        for (Order order : orders) {
            order.restoreItems(orderItemRepository.findByOrderId(order.getId()));
        }
        return orders;
    }
}
