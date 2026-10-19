package vn.doan.dto.request;

import java.time.LocalDate;

public class CustomerUpdateProfileRequest {
    private String name;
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
