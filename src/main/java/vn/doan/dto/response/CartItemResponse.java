package vn.doan.dto.response;

public class CartItemResponse {
    private String itemId;
    private String productId;
    private String productName;
    private long unitPrice;
    private int quantity;
    private long subTotal; // unitPrice * quantity

    public CartItemResponse() {}

    public CartItemResponse(String itemId, String productId, String productName, long unitPrice, int quantity) {
        this.itemId = itemId;
        this.productId = productId;
        this.productName = productName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.subTotal = unitPrice * quantity;
    }

    public String getItemId() { return itemId; }
    public String getProductId() { return productId; }
    public String getProductName() { return productName; }
    public long getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }
    public long getSubTotal() { return subTotal; }
}