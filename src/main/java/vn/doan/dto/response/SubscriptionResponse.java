package vn.doan.dto.response;

import java.time.LocalDateTime;
import vn.doan.domain.enums.SubscriptionStatus;

public class SubscriptionResponse {
    private String id;
    private String packageName;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private SubscriptionStatus status;
    private long price;

    public SubscriptionResponse(String id, String packageName, LocalDateTime startDate, 
                                LocalDateTime endDate, SubscriptionStatus status, long price) {
        this.id = id;
        this.packageName = packageName;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
        this.price = price;
    }

    public String getId() { return id; }
    public String getPackageName() { return packageName; }
    public LocalDateTime getStartDate() { return startDate; }
    public LocalDateTime getEndDate() { return endDate; }
    public SubscriptionStatus getStatus() { return status; }
    public long getPrice() { return price; }
}