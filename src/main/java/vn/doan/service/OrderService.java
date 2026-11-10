package vn.doan.service;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.doan.domain.Cart;
import vn.doan.domain.CartItem;
import vn.doan.domain.Customer;
import vn.doan.domain.Order;
import vn.doan.domain.OrderItem;
import vn.doan.domain.enums.OrderStatus;
import vn.doan.repository.CustomerRepo;
import vn.doan.repository.OrderRepository;
import vn.doan.repository.SubscriptionRepository;


@Service 
public class OrderService {
    @Autowired
    private CustomerRepo cusRepo;
    @Autowired
    private OrderRepository orderRepo;
    @Autowired 
    private SubscriptionRepository subRepo;
    @Autowired 
    private ProductService productService;

    @Transactional 
    public String createOrderFromCart(String userId, Cart cart, String paymentMethod){
        if(cart == null || cart.getItems().isEmpty()) {
            throw new IllegalArgumentException("Gio Hang cua ban dang trong!");            
        }
        // Lay thong tin khach hang 
        Customer cus = cusRepo.findByUserId(userId)
        .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin khách hàng!"));
       

        //Gan thong tin vao Order
        String generatedOrderId = "ORD_" + UUID.randomUUID().toString().substring(0, 8);
        Order newOrder = new Order();
        newOrder.setId(generatedOrderId);
        newOrder.setCustomerId(cus.getId());
        newOrder.setCreatedAt(LocalDateTime.now());
        newOrder.setStatus(OrderStatus.PENDING);

        for (CartItem item : cart.getItems()) {
            OrderItem newOrderItem = new OrderItem();
            String newOrderItemId = "ORDITEM_" + UUID.randomUUID().toString().substring(0, 8);
            newOrderItem.setId(newOrderItemId);
            newOrderItem.setOrderId(generatedOrderId);
            newOrderItem.setPrice(item.getPrice());

            if (item.isPackage()) {
                newOrderItem.setPackageId(item.getId());
                newOrderItem.setQuantity(1);
                newOrder.addItem(newOrderItem);
                subRepo.saveSubscriptionForPackage(cus.getId(), item.getId());
            } else {
                newOrderItem.setProductId(item.getId());
                newOrderItem.setQuantity(item.getQuantity());
                newOrder.addItem(newOrderItem);
                productService.getProductForPurchase(item.getId(), item.getQuantity());
            }
        }

        newOrder.setStatus(OrderStatus.COMPLETED);
        orderRepo.save(newOrder);

        return generatedOrderId;
    }
  @Transactional
    public void updateOrderStatus(String orderId, OrderStatus newStatus) {
      
        Order order = orderRepo.findById(orderId);
        if (order == null) {
            throw new RuntimeException("Không tìm thấy đơn hàng với mã: " + orderId);
        }

        if (newStatus == null) {
            throw new IllegalArgumentException("Trạng thái mới không được để trống!");
        }
        orderRepo.updateOrderStatus(orderId, newStatus);
    }
    @Transactional
    public Order createOrder(String customerId, List<OrderItem> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Danh sách sản phẩm không được để trống!");
        }

        // Đảm bảo customerId hợp lệ trong bảng customer (tránh lỗi Foreign Key constraint fk_orders_customer)
        String validCustomerId = customerId;
        if (cusRepo != null && customerId != null) {
            var cusByUserId = cusRepo.findByUserId(customerId);
            if (cusByUserId.isPresent()) {
                validCustomerId = cusByUserId.get().getId();
            } else {
                var cusById = cusRepo.findById(customerId);
                if (cusById.isEmpty()) {
                    String newCusId = "CUS_" + UUID.randomUUID().toString().substring(0, 8);
                    Customer newCus = new Customer();
                    newCus.setId(newCusId);
                    newCus.setUserId(customerId);
                    newCus.setName("Khách hàng " + customerId);
                    newCus.setGender(true);
                    cusRepo.save(newCus);
                    validCustomerId = newCusId;
                }
            }
        }

        String generatedOrderId = "ORD_" + UUID.randomUUID().toString().substring(0, 8);
        Order newOrder = new Order();
        newOrder.setId(generatedOrderId);
        newOrder.setCustomerId(validCustomerId);
        newOrder.setStatus(OrderStatus.PENDING);
        newOrder.setCreatedAt(LocalDateTime.now());

        long finalTotalAmount = 0L;
        for (OrderItem item : items) {
            String newOrderItemId = "ORDITEM_" + UUID.randomUUID().toString().substring(0, 8);
            item.setId(newOrderItemId);
            item.setOrderId(generatedOrderId);
            newOrder.addItem(item);
            finalTotalAmount += item.getPrice() * item.getQuantity();
        }

        newOrder.setTotalAmount(finalTotalAmount);
        orderRepo.save(newOrder);

        return newOrder;
    }

    public Order getOrderDetails(String id) {
        Order order = orderRepo.findById(id);
        if (order == null) {
            throw new RuntimeException("Không tìm thấy đơn hàng với mã: " + id);
        }
        return order;
    }

    @Transactional
    public void cancelOrder(String id, String reason) {
        Order order = orderRepo.findById(id);
        if (order == null) {
            throw new RuntimeException("Không tìm thấy đơn hàng với mã: " + id);
        }
         orderRepo.updateOrderStatus(id, OrderStatus.CANCELLED);
    }

    public List<Order> getAllOrders() {
        return orderRepo.findAll();
    }

    public List<Order> getOrdersByCustomer(String customerId) {
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("Mã khách hàng không được để trống!");
        }
        List<Order> list = orderRepo.findByCustomerId(customerId);
        if (list == null || list.isEmpty()) {
            list = orderRepo.findByUserId(customerId);
        }
        return list != null ? list : Collections.emptyList();
    }

}