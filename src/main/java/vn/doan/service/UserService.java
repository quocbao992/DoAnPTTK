package vn.doan.service;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Optional;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.doan.domain.Customer;
import vn.doan.domain.User;
<<<<<<< Updated upstream
import vn.doan.dto.request.UserLoginRequest;
import vn.doan.dto.request.UserRegisterRequest;
import vn.doan.dto.response.UserResponse;


=======
import vn.doan.repository.CustomerRepo;
import vn.doan.repository.UserRepo;
>>>>>>> Stashed changes

@Service 
public class UserService {
    private final UserRepo userRepo;
    private final CustomerRepo customerRepo;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepo userRepo, CustomerRepo customerRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.customerRepo = customerRepo;
        this.passwordEncoder = passwordEncoder;
    }
    
    @Transactional
    public UserResponse registerUser(UserRegisterRequest userRequest) {

        if (userRepo.existsByUsername(userRequest.getUsername())) {
            throw new RuntimeException("Tên đăng nhập đã tồn tại!");
        }
        
        if (userRequest.getEmail() != null && !userRequest.getEmail().trim().isEmpty()) {
            if (userRepo.existsByEmail(userRequest.getEmail())) {
                throw new RuntimeException("Email đã tồn tại!");
            }
        }

        if (userRequest.getPhone() != null && !userRequest.getPhone().trim().isEmpty()) {
            if (customerRepo.existsByPhone(userRequest.getPhone())) {
                throw new RuntimeException("Số điện thoại đã tồn tại!");
            }
        }
        
        // Tạo 2 đối tượng, gán các thuộc tính rồi lưu xuống DB
        User newUser = new User();

        String generatedUserId = "US"+UUID.randomUUID().toString().substring(0,8);

        newUser.setId(generatedUserId);
        newUser.setUsername(userRequest.getUsername());
        newUser.setHashPassword(passwordEncoder.encode(userRequest.getPassword()));

        newUser.setRole("CUSTOMER"); 
        newUser.setEmail(userRequest.getEmail());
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
        User user = userRepo.findByUsername(userLoginRequest.getUsername()).orElseThrow(() -> new RuntimeException("Tài khoản hoặc mật khẩu không chính xác!"));

        // Kiểm tra mật khẩu
        boolean isPasswordMatch = passwordEncoder.matches(userLoginRequest.getPasswork(), user.getHashPassword());
        if(!isPasswordMatch) {
            throw new RuntimeException("Tài khoản hoặc mật khẩu không chính xác!");
        }
        Optional<Customer> cus = customerRepo.findByUserId(user.getId());

        return new UserResponse(user.getId(), user.getUsername(), cus.get().getName(), user.getRole());
    }

    public void changePassword(User currentUser, String presentPassword, String newPassword, String newPasswordConfirm) {
        if (currentUser == null) {
            throw new IllegalArgumentException("Người dùng hiện tại không được để trống!");
        }
        validateNewPassword(newPassword, newPasswordConfirm);

        boolean isPasswordMatch = passwordEncoder.matches(presentPassword, currentUser.getHashPassword());
        if(!isPasswordMatch) {
            throw new RuntimeException("Mật khẩu hiện tại không chính xác!");
        }
        // Băm mật khẩu mới
        String encodedPassword = passwordEncoder.encode(newPassword);

        userRepo.updatePassword(currentUser.getId(), encodedPassword);

        currentUser.setHashPassword(encodedPassword);

    }

    public String recoverUsernameByEmail(String email) {
        validateEmail(email);

        Optional<User> account = userRepo.findByEmail(email.trim());
        if (account.isEmpty()) {
            throw new RuntimeException("Không tìm thấy tài khoản phù hợp với email đã cung cấp!");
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
                .orElseThrow(() -> new RuntimeException("Thông tin xác minh tài khoản không chính xác!"));
        if (account.getEmail() == null || !account.getEmail().equalsIgnoreCase(email.trim())) {
            throw new RuntimeException("Thông tin xác minh tài khoản không chính xác!");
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
