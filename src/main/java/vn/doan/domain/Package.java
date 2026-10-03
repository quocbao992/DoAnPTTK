package vn.doan.domain;

public class Package {
    private String name;
    private String description;
    private String id;
    private long durationInDays;
    private boolean status;
    private Long price;


    public Package() {
    }

    public Package(String id, String name, String description, long durationInDays, boolean status, long price) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.durationInDays = durationInDays;
        this.status = status;
        this.price =  price;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public long getDurationInDays() {
        return durationInDays;
    }

    public void setDurationInDays(long durationInDays) {
        this.durationInDays = durationInDays;
    }

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public Long getPrice() {
        return price;
    }

    public void setPrice(Long price) {
        this.price = price;
    }
    
}
