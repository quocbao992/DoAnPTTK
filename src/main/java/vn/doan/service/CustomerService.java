package vn.doan.service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.doan.domain.Customer;
import vn.doan.domain.Subscription;
import vn.doan.domain.User;
import vn.doan.dto.request.CustomerUpdateProfileRequest;
import vn.doan.dto.response.CustomerProfileResponse;
import vn.doan.dto.response.SubscriptionResponse;
import vn.doan.repository.CustomerRepo;
import vn.doan.repository.OrderRepository;
import vn.doan.repository.SubscriptionRepository;
import vn.doan.repository.UserRepo;
import vn.doan.util.ValidationUtils;

@Service
public class CustomerService {
    @Autowired
    private CustomerRepo cusRepo;
    @Autowired
    private SubscriptionRepository subRepo;
    @Autowired
    private OrderRepository orderRepo;
    @Autowired
    private UserRepo userRepo;
    @Autowired
    private SubscriptionService subscriptionService;

    //===== Chuc nang danh cho ADMIN=====

    public List<Customer> getAllCustomerList() {
        return cusRepo.findAllCustomers();
    }

    public Optional<Customer> getCustomerById(String id) {
        return cusRepo.findById(id);
    }

    @Transactional
    public void updateCustomer(Customer cus) {
        if (cus == null) {
            throw new IllegalArgumentException("Thông tin khách hàng không được để trống!");
        }
        cus.setName(ValidationUtils.validateFullName(cus.getName()));
        if (cus.getPhone() != null && !cus.getPhone().isBlank()) {
            cus.setPhone(ValidationUtils.validatePhone(cus.getPhone()));
        }
        cusRepo.update(cus);
    }

    @Transactional
    public void addCustomer(Customer cus) {
        if (cus == null) {
            throw new IllegalArgumentException("Thông tin khách hàng không được để trống!");
        }
        cus.setName(ValidationUtils.validateFullName(cus.getName()));
        if (cus.getPhone() != null && !cus.getPhone().isBlank()) {
            cus.setPhone(ValidationUtils.validatePhone(cus.getPhone()));
        }
        cusRepo.save(cus);
    }

    @Transactional
    public void removeCustomer(Optional<Customer> cus) {
        cusRepo.delete(cus.get().getId());
    }

    //===== Chuc nang danh cho Cus =====

    public List<Map<String, Object>> getCustomerSubscriptions(String userId) {
        Optional<Customer> customerCurrent = cusRepo.findByUserId(userId);
        if (customerCurrent.isEmpty()) {
            return Collections.emptyList();
        }

        String customerId = customerCurrent.get().getId();
        return subRepo.findSubscriptionsWithPackageByCustomerId(customerId);
    }

    public List<Map<String, Object>> getCustomerOrderHistory(String userId) {
        Optional<Customer> customerCurrent = cusRepo.findByUserId(userId);
        if (customerCurrent.isEmpty()) {
            return Collections.emptyList();
        }

        String customerId = customerCurrent.get().getId();
        return orderRepo.findOrdersByCustomerId(customerId);
    }

    //Xem chi tiet don hang tu 1 don hang
    public List<Map<String, Object>> getOrderItemfromOrder(String orderId) {
        return orderRepo.findOrderItemsByOrderId(orderId);
    }

    public List<Subscription> getExipiringSubscriptions(String userId, int days) {
        Optional<Customer> currentCus = cusRepo.findByUserId(userId);
        if (currentCus.isEmpty()) {
            return Collections.emptyList();
        }
        return subRepo.findExpiringSubscriptions(days);
    }

    @Transactional
    public CustomerProfileResponse updateProfile(String userId, CustomerUpdateProfileRequest update) {
        if (update == null) {
            throw new IllegalArgumentException("Thông tin cập nhật không được để trống!");
        }
        // Tim profile Cus dua tren userId
        Customer currentCus = cusRepo.findByUserId(userId).orElseThrow(()-> new IllegalArgumentException("Khong tim thay thong tin khach hang!"));
        // cap nhat thong tin moi
        if (update.getPhone() != null && !update.getPhone().isEmpty()) {
            String validPhone = ValidationUtils.validatePhone(update.getPhone());
            if (!validPhone.equals(currentCus.getPhone())) {
                if (cusRepo.existsByPhone(validPhone)) {
                    throw new IllegalArgumentException("Số điện thoại đã được sử dụng!");
                }
                currentCus.setPhone(validPhone);
            }
        }
        currentCus.setPhone(update.getPhone());

        // 3. Cập nhật các thông tin khác (chỉ cập nhật nếu có dữ liệu mới)
        if (update.getName() != null) {
            String validName = ValidationUtils.validateFullName(update.getName());
            currentCus.setName(validName);
        }
        if (update.getAddress() != null) {
            currentCus.setAddress(update.getAddress());
        }
        if (update.getDateOfBirth() != null) {
            currentCus.setDateOfBirth(update.getDateOfBirth());
        }

        currentCus.setGender(update.isGender());
        //Luu lai
        cusRepo.update(currentCus);

        return getProfile(userId);
    }

    public CustomerProfileResponse getProfile(String userId) {
        Customer currentCustomer = cusRepo.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Khong tim thay khach khang voi userID" + userId));

        User currentUser = userRepo.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Khong tim thay User co Id" + userId));

        List<SubscriptionResponse> responses = subscriptionService.transSubscriptionToSubResponse(userId);
        return new CustomerProfileResponse(
                currentCustomer.getId(),
                currentCustomer.getName(),
                currentCustomer.getPhone(),
                currentCustomer.getAddress(),
                currentCustomer.getDateOfBirth(),
                currentCustomer.isGender(),
                currentUser.getUsername(),
                responses
        );
    }
}
