package vn.doan.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import vn.doan.dto.request.ChangePasswordRequest;
import vn.doan.dto.request.UserLoginRequest;
import vn.doan.dto.request.UserRegisterRequest;
import vn.doan.dto.response.UserResponse;
import vn.doan.service.UserService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    private UserService userService;

    @GetMapping("/check-availability")
    public ResponseEntity<Map<String, Object>> checkAvailability(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String phone) {
        return ResponseEntity.ok(userService.checkAvailability(username, email, phone));
    }

    @PostMapping("/signup")
    public ResponseEntity<?> register(@Valid @RequestBody UserRegisterRequest userRequest) {
        if (userRequest.getUsername() == null || userRequest.getUsername().isBlank()
                || userRequest.getPassword() == null || userRequest.getPassword().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Tên đăng nhập và mật khẩu không được để trống!"));
        }
        UserResponse userResponse = userService.registerUser(userRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(userResponse);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody UserLoginRequest userLoginRequest, HttpServletRequest request) {
        boolean hasIdentifier = (userLoginRequest.getUsername() != null && !userLoginRequest.getUsername().isBlank())
                || (userLoginRequest.getEmail() != null && !userLoginRequest.getEmail().isBlank())
                || (userLoginRequest.getPhone() != null && !userLoginRequest.getPhone().isBlank());
        if (!hasIdentifier || userLoginRequest.getPassword() == null || userLoginRequest.getPassword().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Tên đăng nhập/email/số điện thoại và mật khẩu không được để trống!"));
        }
        UserResponse response = userService.login(userLoginRequest);
        HttpSession session = request.getSession(true);
        request.changeSessionId();
        session.setAttribute("CURRENT_USER_ID", response.getUserId());
        session.setAttribute("CURRENT_ROLE", response.getRole());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        // Phía server stateless không cần can thiệp logic dữ liệu
        session.invalidate();
        return ResponseEntity.ok(Map.of("message", "Đăng xuất thành công!"));
    }

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody ChangePasswordRequest req, HttpSession session) {
        String userId = (req != null && req.getUserId() != null && !req.getUserId().isBlank())
                ? req.getUserId()
                : (String) session.getAttribute("CURRENT_USER_ID");
        String currentPassword = req != null ? req.getCurrentPassword() : null;
        String newPassword = req != null ? req.getNewPassword() : null;
        String confirmPassword = req != null ? req.getConfirmPassword() : null;
        userService.changePasswordByUserId(userId, currentPassword, newPassword, confirmPassword);
        return ResponseEntity.ok(Map.of("message", "Đổi mật khẩu thành công!"));
    }
}
