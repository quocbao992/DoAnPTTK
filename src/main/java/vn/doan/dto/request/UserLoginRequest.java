package vn.doan.dto.request;

import jakarta.validation.constraints.Pattern;

public class UserLoginRequest {
    private String username;
    private String email;

    @Pattern(regexp = "^\\s*(|0\\d{9,10})\\s*$", message = "Số điện thoại phải bắt đầu bằng số 0 và gồm 10-11 chữ số!")
    private String phone;

    private String password;

    public UserLoginRequest() {}

    public UserLoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public UserLoginRequest(String username, String email, String phone, String password) {
        this.username = username;
        this.email = email;
        this.phone = phone;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
