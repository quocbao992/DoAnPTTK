package vn.doan.controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

import jakarta.validation.Valid;
import vn.doan.domain.Customer;
import vn.doan.dto.request.ChangePasswordRequest;
import vn.doan.dto.request.CustomerUpdateProfileRequest;
import vn.doan.dto.response.CustomerProfileResponse;
import vn.doan.repository.CustomerRepo;
import vn.doan.service.CustomerService;

@RestController
@RequestMapping("/api/customer")
public class CustomerController {
    @Autowired
    private CustomerService customerService;
    @Autowired
    private CustomerRepo customerRepo;
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(
            @SessionAttribute(value = "CURRENT_USER_ID", required = false) String userId) {
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Vui lòng đăng nhập để thực hiện thao tác này!"));
        }
        CustomerProfileResponse cusProfile = customerService.getProfile(userId);
        return ResponseEntity.ok(cusProfile);
    }

    @GetMapping("/profile/{userId}")
    public ResponseEntity<?> getProfileByUserId(@PathVariable("userId") String userId) {
        CustomerProfileResponse cusProfile = customerService.getProfile(userId);
        return ResponseEntity.ok(cusProfile);
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(
            @SessionAttribute(value = "CURRENT_USER_ID", required = false) String userId,
            @Valid @RequestBody CustomerUpdateProfileRequest update) {
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Vui lòng đăng nhập để thực hiện thao tác này!"));
        }
        CustomerProfileResponse response = customerService.updateProfile(userId, update);
        return ResponseEntity.ok(Map.of(
                "message", "Cập nhật hồ sơ thành công!",
                "data", response));
    }

    @PutMapping("/change-password")
    public ResponseEntity<?> changePassword(@SessionAttribute(value = "CURRENT_USER_ID", required = false) String userId, @RequestBody ChangePasswordRequest request){
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Vui lòng đăng nhập để thực hiện thao tác này!"));
        }
        userService.changePassword(userId, request);
        return ResponseEntity.ok(Map.of(
            "message", "Thay doi mat khau thanh cong!"
        ));
    }

    @GetMapping("/admin/all")
    public ResponseEntity<?> getCustomerList() {
        List<Customer> list = customerService.getAllCustomerList();
        return ResponseEntity.ok(list);
    }

    @GetMapping("/admin/{id}")
    public ResponseEntity<?> getCustomerDetails(@PathVariable("id") String userId) {
        Optional<Customer> customer = customerService.getCustomerById(userId);
        return ResponseEntity.ok(customer);
    }

    @DeleteMapping("/admin/{id}")
    public ResponseEntity<?> deleteCustomer(@PathVariable("id") String userId) {
        Optional<Customer> customer = customerRepo.findByUserId(userId);
        customerService.removeCustomer(customer);
        return ResponseEntity.ok(Map.of("message", "Xoa thanh cong hoi vien voi UserID: " + userId));
    }
}
