package vn.doan.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class UserRegisterRequest {
    private String username;
    private String password;

    @NotBlank(message = "Họ và tên không được để trống!")
    @Pattern(regexp = "^[\\p{L}\\p{M}\\s]+$", message = "Họ và tên không được chứa chữ số hoặc ký tự đặc biệt!")
    private String name;

    @Pattern(regexp = "^\\s*(|0\\d{9,10})\\s*$", message = "Số điện thoại phải bắt đầu bằng số 0 và gồm 10-11 chữ số!")
    private String phone;

    private String email;
    private boolean gender;
    private String address;
    private String dateOfBirth;

    public UserRegisterRequest() {}

    public UserRegisterRequest(String username, String password, String name, String phone, String email, boolean gender, String address, String dateOfBirth) {
        this.username = username;
        this.password = password;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.gender = gender;
        this.address = address;
        this.dateOfBirth = dateOfBirth;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean getGender() {
        return gender;
    }

    public void setGender(boolean gender) {
        this.gender = gender;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }
}
