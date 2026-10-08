package vn.doan.domain;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Package implements Serializable{
    private static final long serialVersionUID = 1L;
    private String name;
    private String description;
    private String id;
    private long durationInDays;
    private long price;
    private boolean status;
    


    public Package() {
    }

    public Package(String id, String name, String description, long durationInDays, boolean status) {
        this(id, name, description, durationInDays, 0, status);
    }

    public Package(String id, String name, String description, long durationInDays, long price, boolean status) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.durationInDays = durationInDays;
        this.price = price;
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
        if (durationInDays <= 0) {
            throw new IllegalArgumentException("Thời hạn gói phải lớn hơn 0 ngày");
        }
        this.durationInDays = durationInDays;
    }

    public long getPrice() {
        return price;
    }

    public void setPrice(long price) {
        if (price < 0) {
            throw new IllegalArgumentException("Giá gói tập không được âm");
        }
        this.price = price;
    }

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public boolean isActive() {
        return status;
    }

    public void activate() {
        status = true;
    }

    public void deactivate() {
        status = false;
    }

    public LocalDateTime calculateEndDate(LocalDateTime startDate) {
        if (startDate == null) {
            throw new IllegalArgumentException("Ngày bắt đầu không được để trống");
        }

        if (durationInDays <= 0) {
            throw new IllegalStateException("Thời hạn gói phải lớn hơn 0 ngày");
        }

        return startDate.plusDays(durationInDays);
    }

    public void validate() {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Mã gói không được để trống");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Tên gói không được để trống");
        }
        if (durationInDays <= 0) {
            throw new IllegalArgumentException("Thời hạn gói phải lớn hơn 0 ngày");
        }
        if (price < 0) {
            throw new IllegalArgumentException("Giá gói tập không được âm");
        }
    }
}
