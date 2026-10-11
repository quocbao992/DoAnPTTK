package vn.doan.dto.response;

public class OrderItemResponse {
    private String id;
    private String packageId;
    private String productId;
    private long quantity;
    private long price;

    public OrderItemResponse(String id, String packageId, String productId, long quantity, long price) {
        this.id = id;
        this.packageId = packageId;
        this.productId = productId;
        this.quantity = quantity;
        this.price = price;
    }

    public String getId() { return id; }
    public String getPackageId() { return packageId; }
    public String getProductId() { return productId; }
    public long getQuantity() { return quantity; }
    public long getPrice() { return price; }
}