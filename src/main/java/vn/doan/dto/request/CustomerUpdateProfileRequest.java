package vn.doan.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.Pattern;

public class CustomerUpdateProfileRequest {
    @Pattern(regexp = "^[\\p{L}\\p{M}\\s]+$", message = "Họ và tên không được chứa chữ số hoặc ký tự đặc biệt!")
    private String name;

    @Pattern(regexp = "^\\s*(|0\\d{9,10})\\s*$", message = "Số điện thoại phải bắt đầu bằng số 0 và gồm 10-11 chữ số!")
    private String phone;
    private String displayName;
    private String address;
    private LocalDate dateOfBirth;
    private boolean gender;

    public CustomerUpdateProfileRequest(){}
    
    public CustomerUpdateProfileRequest(String name, String phone, String displayName, String address, LocalDate dateOfBirth,
            boolean gender) {
        this.name = name;
        this.phone = phone;
        this.displayName = displayName;
        this.address = address;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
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

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public boolean isGender() {
        return gender;
    }

    public void setGender(boolean gender) {
        this.gender = gender;
    }
    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }
    
    
}
