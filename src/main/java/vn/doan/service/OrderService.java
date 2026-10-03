package vn.doan.service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.doan.domain.Cart;
import vn.doan.domain.CartItem;
import vn.doan.domain.Customer;
import vn.doan.domain.Order;
import vn.doan.domain.Package;
import vn.doan.repository.CustomerRepo;
import vn.doan.repository.OrderRepository;
import vn.doan.repository.PackageRepository;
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
    private JdbcTemplate jdbcTemplate;
    @Autowired 
    private PackageRepository packageRepo;

    @Transactional 
    public String createOrderFromCart(String userId, Cart cart, String paymentMethod){
        if(cart == null || cart.getItems().isEmpty()) {
            throw new IllegalArgumentException("Gio Hang cua ban dang trong!");            
        }
        // Lay thong tin khach hang 
        Optional<Customer> cus = cusRepo.findByUserId(userId);

        //Gan thong tin vao Order
        String generatedOrderId = UUID.randomUUID().toString();
        Order newOrder = new Order();
        newOrder.setId(generatedOrderId);
        newOrder.setCustomerId(cus.get().getId());
        newOrder.setTotalAmount(0);
        newOrder.setStatus("COMPLETED");
        newOrder.setCreatedAt(LocalDateTime.now());
        
        orderRepo.save(newOrder);

        //Tin total Amout
        long finalTotalAmount = 0L;

        for (CartItem item : cart.getItems()) {
            if (item.isPackage()) {
                finalTotalAmount += item.getPrice();
            }
            else {
                finalTotalAmount +=item.getPrice();
            }
        }

        orderRepo.updateTotalAmount(generatedOrderId, finalTotalAmount);
        

        return generatedOrderId;
    }

}
