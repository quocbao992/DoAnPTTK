package vn.doan.dto.response;

public class ProductResponse {
    private final String id;
    private final String name;
    private final long price;
    private final long stockQuantity;
    private final String description;
    private final String imageUrl;
    private final boolean status;

    public ProductResponse(String id, String name, long price, long stockQuantity,
            String description, String imageUrl, boolean status) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.description = description;
        this.imageUrl = imageUrl;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public long getPrice() {
        return price;
    }

    public long getStockQuantity() {
        return stockQuantity;
    }

    public String getDescription() {
        return description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public boolean isStatus() {
        return status;
    }
}
