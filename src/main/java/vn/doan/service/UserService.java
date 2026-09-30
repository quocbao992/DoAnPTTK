package vn.doan.service;


import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import vn.doan.repository.CustomerRepo;
import vn.doan.repository.UserRepo;
import vn.doan.domain.Customer;
import vn.doan.domain.User;

@Service 
public class UserService {
    @Autowired 
    private UserRepo userRepo;
    @Autowired 
    private CustomerRepo customerRepo;
    @Autowired 
    private PasswordEncoder passwordEncoder;
    @Autowired 
    private User user;
    
    public void registerUser(String username, String password, String pwConfirm, String name, String dateOfBirth, String phone, String email, boolean gender, String address) {
        if (password == null || !password.equals(pwConfirm)) {
            throw new RuntimeException("Mat khau khong trung khop!");
        }

        if (userRepo.existsByUsername(username)) {
            throw new RuntimeException("Ten dang nhap da ton tai!"); 
        }
        
        if (email != null && !email.trim().isEmpty()) {
            if (userRepo.existsByEmail(email)) {
                throw new RuntimeException("Email da ton tai!");
            }
        }

        if (phone != null && !phone.trim().isEmpty()) {
            if (customerRepo.existsByPhone(phone)) {
                throw new RuntimeException("So dien thoat da ton tai!");
            }
        }
        
        // Tao 2 doi tuong va luu cac thuoc tinh vao cac doi tuong sau do luu xuong DB
        User newUser = new User();

        String generatedUserId = UUID.randomUUID().toString();

        newUser.setId(generatedUserId);
        newUser.setUsername(username);
        newUser.setHashPassword(passwordEncoder.encode(password));

        newUser.setRole("CUSTOMER"); 
        newUser.setEmail(email);
        newUser.setAvatarUrl(null);
        newUser.setCreatedAt(LocalDateTime.now());
        newUser.setUpdatedAt(null);

        
      
        Customer cus = new Customer();
        String generatedCusId = UUID.randomUUID().toString();
        cus.setId(generatedCusId);
        cus.setName(name);
        cus.setDateOfBirth(null);
        cus.setGender(gender);
        cus.setAddress(address);
        cus.setPhone(phone);
        
        //Luu ve DB

        userRepo.save(newUser);
        customerRepo.save(cus);

    }

    public User login(String username, String password) {
        user = userRepo.findByUsername(username).orElseThrow(() -> new RuntimeException("Tai khoan hoac mat khau khong chinh xac!"));

        // Kiem tra mat khau
        boolean isPasswordMatch = passwordEncoder.matches(password, user.getHashPassword());
        if(!isPasswordMatch) {
            throw new RuntimeException("Tai khoan hoac mat khau khong chinh xac!");
        }
        return user;
    }

    public void changePassword(User currentUser, String presentPassword, String newPassword, String newPasswordConfirm) {
        // Kiem tra null
        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new RuntimeException("Mật khẩu mới không được để trống!");
        }

        
        if (!newPassword.equals(newPasswordConfirm)) {
            throw new RuntimeException("Mat khau xac nhan khong khop!");
        }

        boolean isPasswordMatch = passwordEncoder.matches(presentPassword, currentUser.getHashPassword());
        if(!isPasswordMatch) {
            throw new RuntimeException("Mat khau hien tai khong chinh xac!");
        }
        // Bam mat khau moi
        String encodedPassword = passwordEncoder.encode(newPassword);

        userRepo.updatePassword(currentUser.getId(), encodedPassword);

        currentUser.setHashPassword(encodedPassword);

    }
}
