package vn.doan.domain;
import java.time.LocalDateTime;
import java.util.Set;

public class Subscription {
    private static final Set<String> VALID_STATUSES = Set.of("PENDING", "ACTIVE", "EXPIRED", "CANCELLED");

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
        if (status == null || !VALID_STATUSES.contains(status)) {
            throw new IllegalArgumentException("Trạng thái đăng ký không hợp lệ: " + status);
        }
        this.status = status;
    }

    public boolean isActiveAt(LocalDateTime time) {
        requireDates(time);
        return "ACTIVE".equals(status)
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
        if ("CANCELLED".equals(status)) {
            throw new IllegalStateException("Không thể gia hạn gói đã hủy");
        }

        endDate = endDate.plusDays(durationInDays);
        status = "ACTIVE";
    }

    public void cancel() {
        if (!"PENDING".equals(status) && !"ACTIVE".equals(status)) {
            throw new IllegalStateException("Chỉ gói đang chờ hoặc hoạt động mới được hủy");
        }

        status = "CANCELLED";
    }

    public void expire() {
        if (!"ACTIVE".equals(status)) {
            throw new IllegalStateException("Chỉ gói đang hoạt động mới được đánh dấu hết hạn");
        }
        status = "EXPIRED";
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
        if (status == null || !VALID_STATUSES.contains(status)) {
            throw new IllegalStateException("Trạng thái đăng ký không hợp lệ: " + status);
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
