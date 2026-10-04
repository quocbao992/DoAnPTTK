package vn.doan.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.doan.domain.Order;
import vn.doan.domain.OrderItem;
import vn.doan.repository.OrderRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate; 

    private final RowMapper<OrderItem> orderItemRowMapper = (rs, rowNum) -> {
        OrderItem item = new OrderItem();
        item.setId(rs.getString("id"));
        item.setOrderId(rs.getString("orderId"));
        item.setPackageId(rs.getString("packageId"));
        item.setProductId(rs.getString("productId"));
        item.setQuantity(rs.getLong("quantity"));
        item.setPrice(rs.getLong("price"));
        return item;
    };

    @Transactional
    public Order createOrder(String customerId, List<OrderItem> inputItems) {
        String orderId = "ORD_" + UUID.randomUUID().toString().substring(0, 8);

        Order order = new Order();
        order.setId(orderId);
        order.setCustomerId(customerId);
        order.setStatus("PENDING");
        order.setCreatedAt(LocalDateTime.now());

        if (inputItems != null) {
            for (OrderItem rawItem : inputItems) {
                OrderItem item = new OrderItem();
                item.setId("ITEM_" + UUID.randomUUID().toString().substring(0, 8));
                item.setOrderId(orderId);
                item.setPackageId(rawItem.getPackageId());
                item.setProductId(rawItem.getProductId());
                item.setQuantity(rawItem.getQuantity());
                item.setPrice(rawItem.getPrice());

                order.addItem(item);
            }
        }

        order.validate();
        
        orderRepository.save(order);

        String sqlItem = "INSERT INTO order_items (id, orderId, packageId, productId, quantity, price) VALUES (?, ?, ?, ?, ?, ?)";
        for (OrderItem item : order.getItems()) {
            jdbcTemplate.update(sqlItem,
                    item.getId(),
                    order.getId(),
                    item.getPackageId(),
                    item.getProductId(),
                    item.getQuantity(),
                    item.getPrice()
            );
        }

        return order;
    }

    @Transactional
    public void cancelOrder(String orderId, String reason) {
        Order order = getOrderDetails(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Không tìm thấy đơn hàng có mã: " + orderId);
        }
        order.cancel();
    }

    public Order getOrderDetails(String orderId) {
        Order order = orderRepository.findById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Không tìm thấy thông tin đơn hàng!");
        }
        
        List<OrderItem> items = findItemsByOrderId(orderId);
        order.restoreItems(items);
        
        return order;
    }
    private List<OrderItem> findItemsByOrderId(String orderId) {
        String sql = "SELECT * FROM order_items WHERE orderId = ?";
        return jdbcTemplate.query(sql, orderItemRowMapper, orderId);
    }
}