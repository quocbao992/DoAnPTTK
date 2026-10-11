package vn.doan.dto.response;

import java.util.Collections;
import java.util.List;

@SuppressWarnings("null")

public class CartResponse {
    private String customerId;
    private List<CartItemResponse> items;
    private long totalAmount;

    public CartResponse(String customerId, List<CartItemResponse> items) {
    this.customerId = customerId;
    this.items = (items != null) ? items : Collections.emptyList();
    this.totalAmount = this.items.stream().mapToLong(CartItemResponse::getSubTotal).sum();
}

    public String getCustomerId() { return customerId; }
    public List<CartItemResponse> getItems() { return items; }
    public long getTotalAmount() { return totalAmount; }
}