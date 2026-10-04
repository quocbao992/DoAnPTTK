package vn.doan.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.doan.domain.Order;
import vn.doan.domain.OrderItem;
import vn.doan.repository.OrderItemRepository;
import vn.doan.repository.OrderRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private OrderItemRepository orderItemRepository;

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

         for (OrderItem item : order.getItems()) {
         orderItemRepository.save(item);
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
    return orderItemRepository.findByOrderId(orderId);
}
}