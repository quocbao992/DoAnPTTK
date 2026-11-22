package vn.doan.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.doan.domain.Customer;
import vn.doan.domain.Package;
import vn.doan.domain.Subscription;
import vn.doan.domain.Order;
import vn.doan.domain.OrderItem;
import vn.doan.domain.enums.SubscriptionStatus;
import vn.doan.repository.CustomerRepo;
import vn.doan.repository.OrderItemRepository;
import vn.doan.repository.OrderRepository;
import vn.doan.repository.PackageRepository;
import vn.doan.repository.SubscriptionRepository;
import vn.doan.dto.response.SubscriptionResponse;

@Service
public class SubscriptionService {

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private CustomerRepo customerRepo;

    @Autowired
    private PackageRepository packageRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Transactional
    public Subscription activateSubscription(String customerId, String packageId) {
        Customer customer = customerRepo.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer không tồn tại với id: " + customerId));

        Package pkg = packageRepository.findById(packageId)
                .orElseThrow(() -> new RuntimeException("Package không tồn tại với id: " + packageId));

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime endDate = pkg.calculateEndDate(now);

        Subscription subscription = new Subscription();
        subscription.setId(UUID.randomUUID().toString());
        subscription.setCustomerId(customer.getId());
        subscription.setPackageId(pkg.getId());
        subscription.setStartDate(now);
        subscription.setEndDate(endDate);
        subscription.setStatus(SubscriptionStatus.ACTIVE);

        subscriptionRepository.save(subscription);

        return subscription;
    }

    @Transactional
    public Subscription renewSubscription(String subscriptionId, long additionalDays) {
        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new NoSuchElementException("Subscription khong ton tai: " + subscriptionId));
            subscription.renew(additionalDays);
            subscriptionRepository.update(subscription);      
        return subscription;
    }

    @Transactional
    public void activateSubscriptionByOrderId(String orderId) {
        Order order = orderRepository.findById(orderId);
        if (order == null) {
            return;
        }
        activateSubscriptionForOrder(order);
    }

    @Transactional
    public void activateSubscriptionForOrder(Order order) {
        if (order == null) {
            return;
        }
        List<OrderItem> items = order.getItems();
        if ((items == null || items.isEmpty()) && orderItemRepository != null) {
            items = orderItemRepository.findByOrderId(order.getId());
        }
        if (items == null) {
            return;
        }
        for (OrderItem item : items) {
            if (item.getPackageId() != null && !item.getPackageId().isBlank()) {
                subscriptionRepository.saveSubscriptionForPackage(order.getCustomerId(), item.getPackageId());
            }
        }
    }

    @Scheduled(cron = "0 0 0 * * ?")
    @Transactional
    public void refreshSubscriptionStatuses() {
        for (Subscription s : subscriptionRepository.findExpiredActiveSubscriptions()) {
            s.expire();
            subscriptionRepository.update(s);
        }
        for (Subscription s : subscriptionRepository.findQueuedReadyToStart()) {
            s.setStatus(SubscriptionStatus.ACTIVE);
            subscriptionRepository.update(s);
        }
    }


    public List<SubscriptionResponse> transSubscriptionToSubResponse(String userId){
        // 1. Lấy danh sách entity từ repository
        List<Subscription> subscriptions = subscriptionRepository.findByUserId(userId);

        // 2. Tạo danh sách DTO rỗng
        List<SubscriptionResponse> subResponses = new ArrayList<>();

        // 3. Duyệt for-each và thêm vào danh sách
        for (Subscription sub : subscriptions) {
            Package p = packageRepository.findById(sub.getPackageId()).orElse(null);
            String packageName = (p != null) ? p.getName() : "Gói tập không xác định";
            long price = (p != null) ? p.getPrice() : 0L;

            subResponses.add(new SubscriptionResponse(
                sub.getId(),
                packageName,
                sub.getStartDate(), 
                sub.getEndDate(),
                sub.getStatus(),
                price
            ));
        }
        return subResponses;
    }
    
}           