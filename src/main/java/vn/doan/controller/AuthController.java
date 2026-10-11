package vn.doan.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import vn.doan.service.UserService;
import vn.doan.dto.request.UserLoginRequest;
import vn.doan.dto.request.UserRegisterRequest;
import vn.doan.dto.response.UserResponse;



@RestController 
@RequestMapping("/api/auth") 
public class AuthController {
    @Autowired
    private UserService userService; 

    @PostMapping("/signup")
    public ResponseEntity<?> register(@RequestBody UserRegisterRequest userRequest) {
        if (userRequest.getUsername() == null || userRequest.getPassword() == null) {
            return ResponseEntity.badRequest().body(Map.of("message","Ten dang nhap va mat khau khong duoc de trong!"));
        }
        UserResponse userResponse = userService.registerUser(userRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(userResponse);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody UserLoginRequest userLoginRequest, HttpServletRequest request){
        if (userLoginRequest.getPasswork() == null || userLoginRequest.getUsername() == null){
            return ResponseEntity.badRequest().body(Map.of("message", "Ten dang nhap va mat khau khong duoc de trong!"));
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
        
}
