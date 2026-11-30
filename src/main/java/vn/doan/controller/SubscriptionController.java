package vn.doan.controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

import vn.doan.domain.Customer;
import vn.doan.dto.response.SubscriptionResponse;
import vn.doan.repository.CustomerRepo;
import vn.doan.service.SubscriptionService;

@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {

    @Autowired
    private SubscriptionService subscriptionService;

    @Autowired
    private CustomerRepo customerRepo;

    @GetMapping("/my-subscriptions")
    public ResponseEntity<?> getMySubscriptions(
            @SessionAttribute(value = "CURRENT_USER_ID", required = false) String userId) {
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Vui lòng đăng nhập để thực hiện thao tác này!"));
        }
        List<SubscriptionResponse> list = subscriptionService.transSubscriptionToSubResponse(userId);
        return ResponseEntity.ok(list);
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<SubscriptionResponse>> getByCustomer(@PathVariable String customerId) {
        String userId = customerId;
        Optional<Customer> byCustomerId = customerRepo.findById(customerId);
        if (byCustomerId.isPresent()) {
            userId = byCustomerId.get().getUserId();
        }
        return ResponseEntity.ok(subscriptionService.transSubscriptionToSubResponse(userId));
    }
}
