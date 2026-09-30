package vn.doan.domain;

public class Product {
    private String id;
    private String name;
    private long pice;
    private long stockQuantity;
    private String description;
    private String imageUrl;

    public Product() {
    }

    public Product(String id, String name, long pice, long stockQuantity, String description, String imageUrl) {
        this.id = id;
        this.name = name;
        this.pice = pice;
        this.stockQuantity = stockQuantity;
        this.description = description;
        this.imageUrl = imageUrl;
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

    public long getPice() {
        return pice;
    }

    public void setPice(long pice) {
        this.pice = pice;
    }

    public long getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(long stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    
}
