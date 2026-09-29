package domain;

@Entity

public class Order_Items {
    @Column
    private String id;
    private String orderId;
    private String packageId;
    private String productId;
    private long quantity;
    private long price;
    
    public Order_Items() {
    }

    public Order_Items(String id, String orderId, String packageId, String productId, long quantity, long price) {
        this.id = id;
        this.orderId = orderId;
        this.packageId = packageId;
        this.productId = productId;
        this.quantity = quantity;
        this.price = price;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getPackageId() {
        return packageId;
    }

    public void setPackageId(String packageId) {
        this.packageId = packageId;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public long getQuantity() {
        return quantity;
    }

    public void setQuantity(long quantity) {
        this.quantity = quantity;
    }

    public long getPrice() {
        return price;
    }

    public void setPrice(long price) {
        this.price = price;
    }

    
}