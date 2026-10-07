package vn.doan.service;

import java.time.LocalDateTime;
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
import vn.doan.repository.OrderItemRepository;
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
    private OrderItemRepository orderItemRepository;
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
        String generatedOrderId = "ORD_"+UUID.randomUUID().toString().substring(0,8);
        Order newOrder = new Order();
        newOrder.setId(generatedOrderId);
        newOrder.setCustomerId(cus.getId());
        newOrder.setTotalAmount(0);
        newOrder.setStatus(OrderStatus.COMPLETED);
        newOrder.setCreatedAt(LocalDateTime.now());
        
        orderRepo.save(newOrder);

        //Tin total Amout
        long finalTotalAmount = 0L;

        
        for (CartItem item : cart.getItems()) {
            OrderItem newOrderItem = new OrderItem();
            String newOrderItemId = "ORDITEM_"+UUID.randomUUID().toString().substring(0, 8);
            newOrderItem.setId(newOrderItemId);
            newOrderItem.setOrderId(generatedOrderId); // Gán đúng ID của Order vừa tạo
            newOrderItem.setPrice(item.getPrice());

            if (item.isPackage()) {
                newOrderItem.setPackageId(item.getId());
                orderItemRepository.savePackage(newOrderItem);
                subRepo.saveSubscriptionForPackage(cus.getId(), item.getId());

                finalTotalAmount += item.getSubTotal();
                    
            }
            else {
                newOrderItem.setProductId(item.getId()); // Gán đúng vào ProductId
                newOrderItem.setQuantity(item.getQuantity());
                orderItemRepository.saveProductItem(newOrderItem);

                productService.getProductForPurchase(item.getId(), item.getQuantity());

                // Nhân với số lượng thực tế
                finalTotalAmount += item.getSubTotal();
            }
        }

        orderRepo.updateTotalAmount(generatedOrderId, finalTotalAmount);
        

        return generatedOrderId;
    }

}
