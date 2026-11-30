package vn.doan.service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.doan.domain.Cart;
import vn.doan.domain.CartItem;
import vn.doan.domain.Customer;
import vn.doan.domain.Order;
import vn.doan.domain.OrderItem;
import vn.doan.domain.enums.OrderStatus;
import vn.doan.domain.enums.PaymentStatus;
import vn.doan.repository.CartRepository;
import vn.doan.repository.CustomerRepo;
import vn.doan.repository.OrderRepository;
import vn.doan.repository.PaymentRepository;
import vn.doan.repository.SubscriptionRepository;
import vn.doan.repository.UserRepo;

@Service
public class OrderService {
    public static final int PENDING_TIMEOUT_MINUTES = 5;

    @Autowired
    private CustomerRepo cusRepo;
    @Autowired
    private OrderRepository orderRepo;
    @Autowired
    private SubscriptionRepository subRepo;
    @Autowired
    private ProductService productService;
    @Autowired(required = false)
    private UserRepo userRepo;
    @Autowired(required = false)
    private SubscriptionService subscriptionService;
    @Autowired(required = false)
    private InvoiceService invoiceService;
    @Autowired(required = false)
    private PaymentRepository paymentRepository;
    @Autowired(required = false)
    private CartRepository cartRepository;

    @Scheduled(initialDelay = 10000, fixedDelay = 10000)
    @Transactional
    public void expireStalePendingOrders() {
        try {
            List<Order> pendingOrders = orderRepo.findByStatus(OrderStatus.PENDING.name());
            if (pendingOrders != null) {
                for (Order order : pendingOrders) {
                    expireIfNeeded(order);
                }
            }
        } catch (Exception ignored) {
        }
    }

    public boolean isOrderExpired(Order order) {
        if (order == null || order.getStatus() != OrderStatus.PENDING || order.getCreatedAt() == null) {
            return false;
        }
        return !order.getCreatedAt().plusMinutes(PENDING_TIMEOUT_MINUTES).isAfter(LocalDateTime.now());
    }

    public Instant getOrderExpiredAt(Order order) {
        if (order == null || order.getCreatedAt() == null) {
            return null;
        }
        return order.getCreatedAt()
                .plusMinutes(PENDING_TIMEOUT_MINUTES)
                .atZone(ZoneId.systemDefault())
                .toInstant();
    }

    @Transactional
    public boolean expireIfNeeded(Order order) {
        if (!isOrderExpired(order)) {
            return false;
        }
        orderRepo.updateOrderStatus(order.getId(), OrderStatus.CANCELLED);
        order.setStatus(OrderStatus.CANCELLED);
        if (paymentRepository != null) {
            try {
                paymentRepository.updatePendingStatus(order.getId(), PaymentStatus.EXPIRED);
            } catch (Exception ignored) {
            }
        }
        return true;
    }

    @Transactional
    public String createOrderFromCart(String userId, Cart cart, String paymentMethod) {
        if (cart == null || cart.getItems().isEmpty()) {
            throw new IllegalArgumentException("Giỏ hàng của bạn đang trống!");
        }
        // Lay thong tin khach hang 
        Customer cus = cusRepo.findByUserId(userId)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy thông tin khách hàng!"));

        //Gan thong tin vao Order
        String generatedOrderId = "ORD_" + UUID.randomUUID().toString().substring(0, 8);
        Order newOrder = new Order();
        newOrder.setId(generatedOrderId);
        newOrder.setCustomerId(cus.getId());
        newOrder.setCreatedAt(LocalDateTime.now());
        newOrder.setStatus(OrderStatus.PENDING);

        Map<String, Long> productQuantities = new LinkedHashMap<>();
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
                productQuantities.merge(item.getId(), (long) item.getQuantity(), Long::sum);
            }
        }

        for (Map.Entry<String, Long> entry : productQuantities.entrySet()) {
            productService.purchaseProduct(entry.getKey(), entry.getValue());
        }

        newOrder.setStatus(OrderStatus.COMPLETED);
        orderRepo.save(newOrder);

        return generatedOrderId;
    }

    @Transactional
    public void updateOrderStatus(String orderId, OrderStatus newStatus) {
        Order order = orderRepo.findById(orderId);
        if (order == null) {
            throw new NoSuchElementException("Không tìm thấy đơn hàng với mã: " + orderId);
        }

        if (newStatus == null) {
            throw new IllegalArgumentException("Trạng thái mới không được để trống!");
        }

        if (expireIfNeeded(order) && newStatus == OrderStatus.COMPLETED) {
            throw new IllegalStateException("Đơn hàng đã quá hạn thanh toán 5 phút và đã tự động bị hủy.");
        }

        OrderStatus currentStatus = order.getStatus();
        if (currentStatus == newStatus) {
            return;
        }

        if (newStatus == OrderStatus.COMPLETED && currentStatus != OrderStatus.COMPLETED) {
            if (currentStatus == OrderStatus.CANCELLED) {
                throw new IllegalStateException("Không thể hoàn tất đơn hàng đã bị hủy!");
            }
            deductStockForOrderItems(order.getItems());
            orderRepo.updateOrderStatus(orderId, OrderStatus.COMPLETED);
            if (paymentRepository != null) {
                try {
                    paymentRepository.updatePendingStatus(orderId, PaymentStatus.SUCCESS);
                } catch (Exception ignored) {
                }
            }
            if (subscriptionService != null) {
                subscriptionService.activateSubscriptionForOrder(order);
            }
            if (invoiceService != null) {
                invoiceService.createInvoice(orderId);
            }
            return;
        }

        if (newStatus == OrderStatus.CANCELLED && currentStatus == OrderStatus.COMPLETED) {
            restoreStockForOrderItems(order.getItems());
        }

        orderRepo.updateOrderStatus(orderId, newStatus);
    }

    @Transactional
    public Order createOrder(String customerId, List<OrderItem> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Danh sách sản phẩm không được để trống!");
        }

        Map<String, Long> productQuantities = new LinkedHashMap<>();
        for (OrderItem item : items) {
            if (item == null) {
                throw new IllegalArgumentException("Món hàng không được để trống!");
            }
            if (item.getQuantity() <= 0) {
                throw new IllegalArgumentException("Số lượng sản phẩm phải lớn hơn 0!");
            }
            if (item.isProduct()) {
                productQuantities.merge(item.getProductId(), item.getQuantity(), Long::sum);
            }
        }
        for (Map.Entry<String, Long> entry : productQuantities.entrySet()) {
            productService.getProductForPurchase(entry.getKey(), entry.getValue());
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
                    if (userRepo != null && userRepo.findById(customerId).isEmpty()) {
                        throw new NoSuchElementException("Không tìm thấy khách hàng với mã: " + customerId);
                    }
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
            String newOrderItemId = "ORDITEM_" +UUID.randomUUID().toString().substring(0, 8);
            item.setId(newOrderItemId);
            item.setOrderId(generatedOrderId);
            newOrder.addItem(item);
            finalTotalAmount += item.getPrice() * item.getQuantity();
        }

        newOrder.setTotalAmount(finalTotalAmount);
        orderRepo.save(newOrder);
        if (cartRepository != null) {
            cartRepository.clearCart(validCustomerId);
        }

        return newOrder;
    }

    @Transactional
    public Order getOrderDetails(String id) {
        Order order = orderRepo.findById(id);
        if (order == null) {
            throw new NoSuchElementException("Không tìm thấy đơn hàng với mã: " + id);
        }
        expireIfNeeded(order);
        return order;
    }

    @Transactional
    public void cancelOrder(String id, String reason) {
        Order order = orderRepo.findById(id);
        if (order == null) {
            throw new NoSuchElementException("Không tìm thấy đơn hàng với mã: " + id);
        }
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Đơn hàng đã được hủy trước đó!");
        }
        if (order.getStatus() == OrderStatus.COMPLETED) {
            restoreStockForOrderItems(order.getItems());
        }
        orderRepo.updateOrderStatus(id, OrderStatus.CANCELLED);
    }

    public void deductStockForOrderItems(List<OrderItem> items) {
        if (items == null || items.isEmpty()) {
            return;
        }
        Map<String, Long> productQuantities = new LinkedHashMap<>();
        for (OrderItem item : items) {
            if (item != null && item.isProduct()) {
                productQuantities.merge(item.getProductId(), item.getQuantity(), Long::sum);
            }
        }
        for (Map.Entry<String, Long> entry : productQuantities.entrySet()) {
            productService.purchaseProduct(entry.getKey(), entry.getValue());
        }
    }

    private void restoreStockForOrderItems(List<OrderItem> items) {
        if (items == null || items.isEmpty()) {
            return;
        }
        Map<String, Long> productQuantities = new LinkedHashMap<>();
        for (OrderItem item : items) {
            if (item != null && item.isProduct()) {
                productQuantities.merge(item.getProductId(), item.getQuantity(), Long::sum);
            }
        }
        for (Map.Entry<String, Long> entry : productQuantities.entrySet()) {
            productService.restoreStock(entry.getKey(), entry.getValue());
        }
    }

    @Transactional
    public List<Order> getAllOrders() {
        List<Order> orders = orderRepo.findAll();
        if (orders != null) {
            for (Order order : orders) {
                expireIfNeeded(order);
            }
        }
        return orders != null ? orders : Collections.emptyList();
    }

    @Transactional
    public List<Order> getOrdersByCustomer(String customerId) {
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("Mã khách hàng không được để trống!");
        }
        List<Order> list = orderRepo.findByCustomerId(customerId);
        if (list == null || list.isEmpty()) {
            list = orderRepo.findByUserId(customerId);
        }
        if (list != null) {
            for (Order order : list) {
                expireIfNeeded(order);
            }
            return list;
        }
        return Collections.emptyList();
    }

} 
