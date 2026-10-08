package vn.doan.domain.enums;

public enum SubscriptionStatus {
    ACTIVE,     // Đang tập
    QUEUED,     // Gói mua nối tiếp, chờ đến ngày kích hoạt
    EXPIRED,    // Đã hết hạn
    CANCELLED   // Bị khoá / huỷ
}