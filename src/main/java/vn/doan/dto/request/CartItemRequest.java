package vn.doan.dto.request;
import com.fasterxml.jackson.annotation.JsonProperty;

public class CartItemRequest {
    private String id;       // ID của Package hoặc Product
    private int quantity = 1;
    private boolean isPackage; // true nếu là Package, false nếu là Product
    private String customerId;

    public CartItemRequest() {}

    public CartItemRequest(String id, int quantity, boolean isPackage) {
        this.id = id;
        this.quantity = quantity;
        this.isPackage = isPackage;
    }

    public String getCustomerId() {
        return customerId;
    }
    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }

    public int getQuantity() {
        return quantity;
    }
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
    @JsonProperty("isPackage")
    public boolean isPackage() {
        return isPackage;
    }
    @JsonProperty("isPackage")
    public void setPackage(boolean isPackage) {
        this.isPackage = isPackage;
    }
}