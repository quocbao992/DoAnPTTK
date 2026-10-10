package vn.doan.service;


import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.doan.domain.CartItem;
import vn.doan.domain.Customer;
import vn.doan.domain.Subscription;
import vn.doan.repository.CustomerRepo;
import vn.doan.repository.OrderRepository;
import vn.doan.repository.SubscriptionRepository;

@Service 
public class CustomerService {
    @Autowired 
    private CustomerRepo cusRepo;
    @Autowired 
    private SubscriptionRepository subRepo;
    @Autowired
    private OrderRepository orderRepo;

    //===== Chuc nang danh cho ADMIN=====

    public List<Customer> getAllCustomerList() {
        return cusRepo.findAllCustomers();
    }

    public Optional<Customer> getCustomerById(String id){
        return cusRepo.findById(id);
    }

    @Transactional 
    public void updateCustomer(Customer cus){
        cusRepo.update(cus);
    }

    @Transactional 
    public void addCustomer(Customer cus){
        cusRepo.save(cus);
    }
    
    @Transactional 
    public void removeCustomer(Customer cus) {
        cusRepo.delete(cus.getId());
    }

    //===== Chuc nang danh cho Cus =====


    public List<Map<String, Object>> getCustomerSubscriptions(String userId){
        Optional<Customer> customerCurrent = cusRepo.findByUserId(userId);
        if (customerCurrent.isEmpty()) {
            return Collections.emptyList();
        }

        String customerId = customerCurrent.get().getId();
        return subRepo.findSubscriptionsWithPackageByCustomerId(customerId);
    }

    public List<Map<String, Object>> getCustomerOrderHistory(String userId){
         Optional<Customer> customerCurrent = cusRepo.findByUserId(userId);
        if (customerCurrent.isEmpty()) {
            return Collections.emptyList();
        }

        String customerId = customerCurrent.get().getId();
        return orderRepo.findOrdersByCustomerId(customerId);
    }
    //Xem chi tiet don hang tu 1 don hang
     public List<Map<String, Object>> getOrderItemfromOrder(String orderId){
        return orderRepo.findOrderItemsByOrderId(orderId);
    }

    @Transactional 
    public void updateProfile(String userId, String newName, java.time.LocalDate newDateOfBirth, boolean newGender, String newAddress, String newPhone ) {
        // Tim profile Cus dua tren userId
        Customer currentCus = cusRepo.findByUserId(userId).orElseThrow(()-> new RuntimeException("Khong tim thay thong tin khach hang!"));

        // Kiem tra xem sdt update moi co bi trung hay k
        if (newPhone != null && !newPhone.equals(currentCus.getPhone())) {
            if (cusRepo.existsByPhone(newPhone)) {
                throw new RuntimeException("So dien thoai da duoc su dung! ");
            }
        }

        // cap nhat thong tin moi
        currentCus.setName(newName);
        currentCus.setDateOfBirth(newDateOfBirth);
        currentCus.setGender(newGender);
        currentCus.setAddress(newAddress);
        currentCus.setPhone(newPhone);

        //Luu lai
        cusRepo.update(currentCus);
    }

    public List<Subscription> getExipiringSubscriptions(String userId, int days) {
        Optional<Customer> currentCus = cusRepo.findByUserId(userId);
        if (currentCus.isEmpty()) {
            return Collections.emptyList();
        }
        return subRepo.findExpiringSubscriptions(days);
    }

    
    

}
