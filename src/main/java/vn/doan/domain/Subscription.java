package vn.doan.domain;

import java.time.LocalDateTime;
import vn.doan.domain.enums.SubscriptionStatus;

public class Subscription {

    private String id;
    private String customerId;
    private String packageId;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private SubscriptionStatus status = SubscriptionStatus.ACTIVE;

    public Subscription() {
    }

    public Subscription(String id, String customerId, String packageId, LocalDateTime startDate, LocalDateTime endDate,
            SubscriptionStatus status) {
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

    public SubscriptionStatus getStatus() {
        return status;
    }

    public void setStatus(SubscriptionStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Trạng thái đăng ký không được để null!");
        }
        this.status = status;
    }

    public boolean isActiveAt(LocalDateTime time) {
        requireDates(time);
        return this.status == SubscriptionStatus.ACTIVE
                && !time.isBefore(startDate)
                && !time.isAfter(endDate);
    }

    public boolean isExpiredAt(LocalDateTime time) {
        requireDates(time);
        return time.isAfter(endDate);
    }

    public void renew(long durationInDays) {
        if (durationInDays <= 0) {
            throw new IllegalArgumentException("Thời hạn gia hạn phải lớn hơn 0");
        }
        if (endDate == null) {
            throw new IllegalStateException("Ngày kết thúc không được để trống");
        }
        if (this.status == SubscriptionStatus.CANCELLED) {
            throw new IllegalStateException("Không thể gia hạn gói đã hủy");
        }

        endDate = endDate.plusDays(durationInDays);
        status = SubscriptionStatus.ACTIVE;
    }

    public void cancel() {
        if (this.status != SubscriptionStatus.ACTIVE && this.status != SubscriptionStatus.QUEUED) {
            throw new IllegalStateException("Chỉ gói đang hoạt động hoặc đang chờ kích hoạt mới được hủy");
        }
        status = SubscriptionStatus.CANCELLED;
    }

    public void expire() {
        if (this.status != SubscriptionStatus.ACTIVE) {
            throw new IllegalStateException("Chỉ gói đang hoạt động mới được đánh dấu hết hạn");
        }
        status = SubscriptionStatus.EXPIRED;
    }

    public void validate() {
        requireText(id, "Mã đăng ký không được để trống");
        requireText(customerId, "Mã khách hàng không được để trống");
        requireText(packageId, "Mã gói không được để trống");
        if (startDate == null || endDate == null) {
            throw new IllegalStateException("Ngày bắt đầu và kết thúc không được để trống");
        }
        if (endDate.isBefore(startDate)) {
            throw new IllegalStateException("Ngày kết thúc không được trước ngày bắt đầu");
        }
        if (status == null) {
            throw new IllegalStateException("Trạng thái đăng ký không hợp lệ: null");
        }
    }

    private void requireDates(LocalDateTime time) {
        if (time == null) {
            throw new IllegalArgumentException("Thời điểm kiểm tra không được để trống");
        }
        if (startDate == null || endDate == null) {
            throw new IllegalStateException("Ngày bắt đầu và kết thúc không được để trống");
        }
    }

    private static void requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(message);
        }
    }
}