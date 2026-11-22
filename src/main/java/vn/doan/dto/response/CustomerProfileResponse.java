package vn.doan.dto.response;

import java.time.LocalDate;
import java.util.List;

public class CustomerProfileResponse {
    private String id;
    private String name;
    private String phone;
    private String address;
    private LocalDate dateOfBirth;
    private boolean gender;
    private String username;
    //Them Subscpit

    private List<SubscriptionResponse> subscriptionList;

    public CustomerProfileResponse(){}
    
    public CustomerProfileResponse(String id, String name, String phone, String address, LocalDate dateOfBirth,
            boolean gender, String username, List<SubscriptionResponse> subscriptionList) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.username = username;
        this.subscriptionList = subscriptionList;
    }
    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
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
    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }
    public List<SubscriptionResponse> getSubscriptions() 
    { return subscriptionList; }

    public List<SubscriptionResponse> getSubscriptionList() {
        return subscriptionList;
    }
    
}
