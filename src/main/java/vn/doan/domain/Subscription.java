package vn.doan.domain;
import java.time.LocalDateTime;

public class Subscription {
    private String id;
    private String customerId;
    private String packageId;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String status;

    public Subscription() {
    }

    public Subscription(String id, String customerId, String packageId, LocalDateTime startDate, LocalDateTime endDate,
            String status) {
        this.id = id;
        this.customerId = customerId;
        this.packageId = packageId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getPackageId() {
        return packageId;
    }

    public void setPackageId(String packageId) {
        this.packageId = packageId;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
 
      
}
