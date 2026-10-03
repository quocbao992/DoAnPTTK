package vn.doan.domain; // hoặc vn.doan.dto tùy cấu trúc dự án của bạn

import java.io.Serializable;

public class CartItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;           // Mã định danh món hàng (packageId hoặc productId)
    private String name;         // Tên hiển thị (Tên gói tập hoặc tên sản phẩm)
    private String imageUrl;     // Ảnh đại diện
    private long price;          // Đơn giá tại thời điểm thêm vào giỏ
    private int quantity;        // Số lượng (với gói tập luôn là 1)
    private boolean isPackage;   // true nếu là Gói tập, false nếu là Sản phẩm

    public CartItem() {
    }

    public CartItem(String id, String name, String imageUrl, long price, int quantity, boolean isPackage) {
        this.id = id;
        this.name = name;
        this.imageUrl = imageUrl;
        this.price = price;
        this.quantity = quantity;
        this.isPackage = isPackage;
    }

    // Thành tiền của món này = đơn giá x số lượng
    public long getSubTotal() {
        return this.price * this.quantity;
    }

    // Getter & Setter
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

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public long getPrice() {
        return price;
    }

    public void setPrice(long price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public boolean isPackage() {
        return isPackage;
    }

    public void setPackage(boolean aPackage) {
        isPackage = aPackage;
    }
}