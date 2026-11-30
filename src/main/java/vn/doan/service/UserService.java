package vn.doan.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.doan.config.UnauthorizedException;
import vn.doan.domain.Customer;
import vn.doan.domain.User;
import vn.doan.dto.request.ChangePasswordRequest;
import vn.doan.dto.request.UserLoginRequest;
import vn.doan.dto.request.UserRegisterRequest;
import vn.doan.dto.response.UserResponse;
import vn.doan.repository.CustomerRepo;
import vn.doan.repository.UserRepo;
import vn.doan.util.ValidationUtils;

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
        if (userRequest == null) {
            throw new IllegalArgumentException("Thông tin đăng ký không được để trống!");
        }
        if (userRequest.getUsername() == null || userRequest.getUsername().isBlank()) {
            throw new IllegalArgumentException("Tên đăng nhập không được để trống!");
        }
        if (userRequest.getPassword() == null || userRequest.getPassword().isBlank()) {
            throw new IllegalArgumentException("Mật khẩu không được để trống!");
        }

        String username = userRequest.getUsername().trim();
        String validName = ValidationUtils.validateFullName(userRequest.getName());

        String validEmail = null;
        if (userRequest.getEmail() != null && !userRequest.getEmail().trim().isEmpty()) {
            validEmail = userRequest.getEmail().trim();
        }

        String validPhone = null;
        if (userRequest.getPhone() != null && !userRequest.getPhone().isEmpty()) {
            validPhone = ValidationUtils.validatePhone(userRequest.getPhone());
        }

        if (userRepo.existsByUsername(username)) {
            throw new RuntimeException("Tên đăng nhập đã tồn tại!");
        }

        if (validEmail != null && userRepo.existsByEmail(validEmail)) {
            throw new RuntimeException("Email đã tồn tại!");
        }

        if (validPhone != null && customerRepo.existsByPhone(validPhone)) {
            throw new RuntimeException("Số điện thoại đã tồn tại!");
        }

        // Tạo 2 đối tượng, gán các thuộc tính rồi lưu xuống DB
        User newUser = new User();
        String generatedUserId = "US" + UUID.randomUUID().toString().substring(0, 8);

        newUser.setId(generatedUserId);
        newUser.setUsername(username);
        newUser.setHashPassword(passwordEncoder.encode(userRequest.getPassword()));
        newUser.setRole("CUSTOMER");
        newUser.setEmail(validEmail);
        newUser.setAvatarUrl(null);
        newUser.setCreatedAt(LocalDateTime.now());
        newUser.setUpdatedAt(null);

        Customer cus = new Customer();
        String generatedCusId = "CUS" + UUID.randomUUID().toString().substring(0, 8);
        cus.setId(generatedCusId);
        cus.setUserId(generatedUserId);
        cus.setName(validName);
        cus.setDateOfBirth(parseDateOfBirth(userRequest.getDateOfBirth()));
        cus.setGender(userRequest.getGender());
        cus.setAddress(userRequest.getAddress());
        cus.setPhone(validPhone);

        // Lưu vào DB

        userRepo.save(newUser);
        customerRepo.save(cus);

        return new UserResponse(
                newUser.getId(),
                newUser.getUsername(),
                cus.getName(),
                newUser.getRole());
    }

    public Map<String, Object> checkAvailability(String username, String email, String phone) {
        if (username != null && !username.isBlank() && userRepo.existsByUsername(username.trim())) {
            return Map.of(
                    "available", false,
                    "field", "username",
                    "message", "Tên đăng nhập đã tồn tại."
            );
        }
        if (email != null && !email.isBlank() && userRepo.existsByEmail(email.trim())) {
            return Map.of(
                    "available", false,
                    "field", "email",
                    "message", "Email đã được sử dụng."
            );
        }
        if (phone != null && !phone.isBlank() && customerRepo.existsByPhone(phone.trim())) {
            return Map.of(
                    "available", false,
                    "field", "phone",
                    "message", "Số điện thoại đã được sử dụng."
            );
        }
        return Map.of("available", true);
    }

    public UserResponse login(UserLoginRequest userLoginRequest) {
        if (userLoginRequest == null) {
            throw new IllegalArgumentException("Thông tin đăng nhập không được để trống!");
        }
        if (userLoginRequest.getPassword() == null || userLoginRequest.getPassword().isBlank()) {
            throw new IllegalArgumentException("Mật khẩu không được để trống!");
        }

        Optional<User> userOpt;
        if (userLoginRequest.getPhone() != null && !userLoginRequest.getPhone().isBlank()) {
            String validPhone = ValidationUtils.validatePhone(userLoginRequest.getPhone());
            userOpt = customerRepo.findByPhone(validPhone)
                    .flatMap(cus -> userRepo.findById(cus.getUserId()));
        } else if (userLoginRequest.getEmail() != null && !userLoginRequest.getEmail().isBlank()) {
            String email = userLoginRequest.getEmail().trim();
            userOpt = userRepo.findByEmail(email);
        } else if (userLoginRequest.getUsername() != null && !userLoginRequest.getUsername().isBlank()) {
            String identifier = userLoginRequest.getUsername().trim();
            if (identifier.contains("@")) {
                userOpt = userRepo.findByEmail(identifier);
                if (userOpt.isEmpty()) {
                    userOpt = userRepo.findByUsername(identifier);
                }
            } else if (ValidationUtils.looksLikePhoneNumber(identifier)) {
                String validPhone = ValidationUtils.validatePhone(identifier);
                userOpt = customerRepo.findByPhone(validPhone)
                        .flatMap(cus -> userRepo.findById(cus.getUserId()));
            } else {
                userOpt = userRepo.findByUsername(identifier);
            }
        } else {
            throw new IllegalArgumentException("Vui lòng nhập tên đăng nhập, email hoặc số điện thoại!");
        }

        User user = userOpt.orElseThrow(
                () -> new UnauthorizedException("Tài khoản, email hoặc mật khẩu không chính xác!"));

        // Kiểm tra mật khẩu
        boolean isPasswordMatch = user.getHashPassword() != null
                && passwordEncoder.matches(userLoginRequest.getPassword(), user.getHashPassword());
        if (!isPasswordMatch) {
            throw new UnauthorizedException("Tài khoản, email hoặc mật khẩu không chính xác!");
        }

        Optional<Customer> cus = customerRepo.findByUserId(user.getId());
        String name = cus.isPresent() ? cus.get().getName() : user.getUsername();

        return new UserResponse(user.getId(), user.getUsername(), name, user.getRole());
    }

    public void changePassword(User currentUser, String presentPassword, String newPassword,
            String newPasswordConfirm) {
        if (currentUser == null) {
            throw new IllegalArgumentException("Người dùng hiện tại không được để trống!");
        }
        validateNewPassword(newPassword, newPasswordConfirm);

        boolean isPasswordMatch = passwordEncoder.matches(presentPassword, currentUser.getHashPassword());
        if (!isPasswordMatch) {
            throw new RuntimeException("Mật khẩu hiện tại không chính xác!");
        }
        // Băm mật khẩu mới
        String encodedPassword = passwordEncoder.encode(request.getNewPassword());

        userRepo.updatePassword(currentUser.getId(), encodedPassword);
        currentUser.setHashPassword(encodedPassword);
    }

    @Transactional
    public void changePasswordByUserId(String userId, String currentPassword, String newPassword, String confirmPassword) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("Thiếu thông tin tài khoản!");
        }
        if (currentPassword == null || currentPassword.isBlank()) {
            throw new IllegalArgumentException("Mật khẩu hiện tại không được để trống!");
        }
        if (newPassword == null || newPassword.isBlank() || newPassword.length() < 6) {
            throw new IllegalArgumentException("Mật khẩu mới phải có ít nhất 6 ký tự!");
        }
        if (confirmPassword != null && !newPassword.equals(confirmPassword)) {
            throw new IllegalArgumentException("Mật khẩu xác nhận không khớp!");
        }
        if (newPassword.equals(currentPassword)) {
            throw new IllegalArgumentException("Mật khẩu mới phải khác mật khẩu hiện tại!");
        }

        User user = userRepo.findById(userId.trim())
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy tài khoản!"));
        if (user.getHashPassword() == null || !passwordEncoder.matches(currentPassword, user.getHashPassword())) {
            throw new IllegalArgumentException("Mật khẩu hiện tại không chính xác!");
        }

        String encodedPassword = passwordEncoder.encode(newPassword);
        userRepo.updatePassword(user.getId(), encodedPassword);
        user.setHashPassword(encodedPassword);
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
}
