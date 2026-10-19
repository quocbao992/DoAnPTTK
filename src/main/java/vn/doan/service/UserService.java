package vn.doan.service;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.doan.repository.CustomerRepo;
import vn.doan.repository.UserRepo;
import vn.doan.config.ValidationException;
import vn.doan.domain.Customer;
import vn.doan.domain.User;
import vn.doan.dto.request.ChangePasswordRequest;
import vn.doan.dto.request.UserLoginRequest;
import vn.doan.dto.request.UserRegisterRequest;
import vn.doan.dto.response.UserResponse;



@Service 
public class UserService {
    private final UserRepo userRepo;
    private final CustomerRepo customerRepo;
    private final PasswordEncoder passwordEncoder;
    Map<String, String> errors = new HashMap<>();

    public UserService(UserRepo userRepo, CustomerRepo customerRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.customerRepo = customerRepo;
        this.passwordEncoder = passwordEncoder;
    }


    
    
    @Transactional
    public UserResponse registerUser(UserRegisterRequest userRequest) {

        if (userRepo.existsByUsername(userRequest.getUsername())) {
            errors.put("username", "Tên đăng nhập đã tồn tại");
        }
        
        if (userRequest.getEmail() != null && !userRequest.getEmail().trim().isEmpty()) {
            if (userRepo.existsByEmail(userRequest.getEmail())) {
                errors.put("email", "Email đã được sử dụng");
            }
        }

        if (userRequest.getPhone() != null && !userRequest.getPhone().trim().isEmpty()) {
            if (customerRepo.existsByPhone(userRequest.getPhone())) {
                errors.put("phone", "Số điện thoại đã được sử dụng");
            }
        }

        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
            
        // Tạo 2 đối tượng, gán các thuộc tính rồi lưu xuống DB
        User newUser = new User();

        String generatedUserId = "US"+UUID.randomUUID().toString().substring(0,8);

        newUser.setId(generatedUserId);
        newUser.setUsername(userRequest.getUsername());
        newUser.setHashPassword(passwordEncoder.encode(userRequest.getPassword()));

        newUser.setRole("CUSTOMER"); 
        newUser.setEmail(userRequest.getEmail());
        newUser.setDisplayName(null);
        newUser.setAvatarUrl(null);
        newUser.setCreatedAt(LocalDateTime.now());
        newUser.setUpdatedAt(null);

        
      
        Customer cus = new Customer();
        String generatedCusId = "CUS"+UUID.randomUUID().toString().substring(0,8);
        cus.setId(generatedCusId);
        cus.setUserId(generatedUserId);
        cus.setName(userRequest.getName());
        cus.setDateOfBirth(parseDateOfBirth(null));
        cus.setGender(userRequest.getGender());
        cus.setAddress(null);
        cus.setPhone(userRequest.getPhone());
        
        // Lưu vào DB

        userRepo.save(newUser);
        customerRepo.save(cus);

        return new UserResponse(
            newUser.getId(),
            newUser.getUsername(),
            cus.getName(),
            newUser.getRole()
        );
    }

    public UserResponse login(UserLoginRequest userLoginRequest) {
        User user = userRepo.findByUsername(userLoginRequest.getUsername()).orElseThrow(() -> new IllegalArgumentException("Tài khoản hoặc mật khẩu không chính xác!"));

        // Kiểm tra mật khẩu
        boolean isPasswordMatch = passwordEncoder.matches(userLoginRequest.getPassword(), user.getHashPassword());
        if(!isPasswordMatch) {
            throw new IllegalArgumentException("Tài khoản hoặc mật khẩu không chính xác!");
        }
        Optional<Customer> cus = customerRepo.findByUserId(user.getId());

        return new UserResponse(user.getId(), user.getUsername(), cus.get().getName(), user.getRole());
    }

    public void changePassword(String userId, ChangePasswordRequest request) {
        Optional<User> currentUser = userRepo.findById(userId);

        validateNewPassword(request.getNewPassword(), request.getConfirmPassword());

        boolean isPasswordMatch = passwordEncoder.matches(request.getPresentPassword(), currentUser.get().getHashPassword());
        if(!isPasswordMatch) {
            throw new IllegalArgumentException("Mật khẩu hiện tại không chính xác!");
        }
        // Băm mật khẩu mới
        String encodedPassword = passwordEncoder.encode(request.getNewPassword());

        userRepo.updatePassword(currentUser.get().getId(), encodedPassword);

        currentUser.get().setHashPassword(encodedPassword);

    }

    public String recoverUsernameByEmail(String email) {
        validateEmail(email);

        Optional<User> account = userRepo.findByEmail(email.trim());
        if (account.isEmpty()) {
            throw new IllegalArgumentException("Không tìm thấy tài khoản phù hợp với email đã cung cấp!");
        }

        return account.get().getUsername();
    }

    @Transactional
    public void resetForgottenPassword(String username, String email, String newPassword,
            String newPasswordConfirm) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Tên đăng nhập không được để trống!");
        }
        validateEmail(email);
        validateNewPassword(newPassword, newPasswordConfirm);

        User account = userRepo.findByUsername(username.trim())
                .orElseThrow(() -> new IllegalArgumentException("Thông tin xác minh tài khoản không chính xác!"));
        if (account.getEmail() == null || !account.getEmail().equalsIgnoreCase(email.trim())) {
            throw new IllegalArgumentException("Thông tin xác minh tài khoản không chính xác!");
        }

        String encodedPassword = passwordEncoder.encode(newPassword);
        userRepo.updatePassword(account.getId(), encodedPassword);
        account.setHashPassword(encodedPassword);
    }

    public void validateNewPassword(String password, String passwordConfirm) {
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Mật khẩu mới không được để trống!");
        }
        if (!password.equals(passwordConfirm)) {
            throw new IllegalArgumentException("Mật khẩu xác nhận không khớp!");
        }
    }

    private void validateEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email không được để trống!");
        }
    }

    private LocalDate parseDateOfBirth(String dateOfBirth) {
        if (dateOfBirth == null || dateOfBirth.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(dateOfBirth.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Ngày sinh phải có định dạng yyyy-MM-dd!", e);
        }
    }

    public void getProfileById(UserLoginRequest request){
        
    }
}
