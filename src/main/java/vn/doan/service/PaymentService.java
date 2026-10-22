package vn.doan.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.doan.domain.Payment;
import vn.doan.domain.enums.OrderStatus;
import vn.doan.domain.enums.PaymentMethod;
import vn.doan.domain.enums.PaymentStatus;
import vn.doan.dto.request.PaymentCallbackDTO;
import vn.doan.dto.request.PaymentCreateRequest;
import vn.doan.dto.response.PaymentResult;
import vn.doan.dto.response.PaymentUrlResponse;
import vn.doan.repository.PaymentRepository;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class PaymentService {

    @Autowired 
    private PaymentRepository paymentRepository;

    @Autowired
    private InvoiceService invoiceService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private SubscriptionService subscriptionService;

    // Thông tin hiển thị mã QR
    private static final String BANK_ID = "MB"; 
    private static final String ACCOUNT_NO = "0375859041";
    private static final String ACCOUNT_NAME = "NGUYEN NHAT HUY";
    private static final int PAYMENT_TIMEOUT_MINUTES = 30;

    /**
     * 1. Khách bấm Mua -> Kiểm tra phương thức, tạo đơn PENDING và sinh link VietQR
     */
    @Transactional
    public PaymentUrlResponse createPaymentUrl(PaymentCreateRequest request) {
        if (request.getPaymentMethod() == null || request.getPaymentMethod().isBlank()) {
            throw new IllegalArgumentException("Vui lòng chọn phương thức thanh toán");
        }
        if (request.getOrderId() == null || request.getOrderId().isBlank()) {
            throw new IllegalArgumentException("Mã đơn hàng không được để trống");
        }

        String rawMethod = request.getPaymentMethod().trim().toUpperCase();
        PaymentMethod method;
        if ("MOMO".equals(rawMethod)) {
            method = PaymentMethod.MOMO;
        } else if ("BANK_TRANSFER".equals(rawMethod)) {
            method = PaymentMethod.BANK_TRANSFER;
        } else {
            throw new IllegalArgumentException("Phương thức không hợp lệ! Hệ thống chỉ hỗ trợ MOMO hoặc BANK_TRANSFER");
        }

        long amount = 500000L;
        try {
            String querySql = "SELECT total_price FROM [orders] WHERE id = ?";
            Long actualAmount = jdbcTemplate.queryForObject(querySql, Long.class, request.getOrderId());
            if (actualAmount != null && actualAmount > 0) {
                amount = actualAmount;
            }
        } catch (Exception ignored) {}

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiredAt = now.plusMinutes(PAYMENT_TIMEOUT_MINUTES);

        // Lưu bản ghi Payment ở trạng thái PENDING
        Payment payment = new Payment(
            UUID.randomUUID().toString(),
            request.getOrderId(),
            amount,
            method,
            PaymentStatus.PENDING,
            now
        );
        payment.validate();
        paymentRepository.save(payment);

        String memo = URLEncoder.encode("THANH TOAN " + request.getOrderId(), StandardCharsets.UTF_8);
        String accName = URLEncoder.encode(ACCOUNT_NAME, StandardCharsets.UTF_8);
        String qrImageUrl = String.format(
            "https://img.vietqr.io/image/%s-%s-compact2.png?amount=%d&addInfo=%s&accountName=%s",
            BANK_ID, ACCOUNT_NO, amount, memo, accName
        );

        String checkoutUrl = "/payment/checkout?orderId=" + request.getOrderId() + "&method=" + method.name() + "&qr=" + qrImageUrl;
        return new PaymentUrlResponse(request.getOrderId(), checkoutUrl, expiredAt);
    }

    @Transactional
    public boolean confirmMockSuccess(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Mã đơn hàng không được để trống");
        }

        List<Payment> list = paymentRepository.findByOrderId(orderId);
        if (list.isEmpty()) {
            return false;
        }

        Payment latest = list.get(list.size() - 1);

        // KIỂM TRA THỜI GIAN CHỜ: Nếu quá 15 phút kể từ lúc tạo -> Từ chối và chuyển sang EXPIRED
        if (latest.getPaymentDate() != null && 
            latest.getPaymentDate().plusMinutes(PAYMENT_TIMEOUT_MINUTES).isBefore(LocalDateTime.now())) {
            
            paymentRepository.updateStatus(orderId, PaymentStatus.EXPIRED);
            jdbcTemplate.update("UPDATE [orders] SET status = 'CANCELLED' WHERE id = ?", orderId);
            throw new IllegalStateException("Giao dịch thanh toán đã hết hạn! Vui lòng tạo thanh toán mới.");
        }

        // Cập nhật Payment sang SUCCESS
        int rows = paymentRepository.updateStatus(orderId, PaymentStatus.SUCCESS);
        if (rows <= 0) {
            return false;
        }

        // Cập nhật đơn hàng sang COMPLETED
        jdbcTemplate.update("UPDATE [orders] SET status = ? WHERE id = ?", OrderStatus.COMPLETED.name(), orderId);

        if (subscriptionService != null) {
            try {
                subscriptionService.activateSubscriptionByOrderId(orderId);
            } catch (Exception e) {
                System.err.println("Chưa kích hoạt gói tập: " + e.getMessage());
            }
        }

        if (invoiceService != null) {
            try {
                invoiceService.createInvoice(orderId);
            } catch (Exception e) {
                System.err.println("Chưa tạo hóa đơn: " + e.getMessage());
            }
        }

        return true;
    }

    @Transactional
    public String getPaymentStatusByOrderId(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Mã đơn hàng không được để trống");
        }

        List<Payment> list = paymentRepository.findByOrderId(orderId);
        if (list.isEmpty()) {
            return "NOT_FOUND";
        }

        Payment latest = list.get(list.size() - 1);

        // Nếu đang PENDING nhưng đã quá thời hạn 15 phút -> Tự động chuyển sang EXPIRED
        if (latest.getPaymentStatus() == PaymentStatus.PENDING && latest.getPaymentDate() != null) {
            if (latest.getPaymentDate().plusMinutes(PAYMENT_TIMEOUT_MINUTES).isBefore(LocalDateTime.now())) {
                paymentRepository.updateStatus(orderId, PaymentStatus.EXPIRED);
                jdbcTemplate.update("UPDATE [orders] SET status = 'CANCELLED' WHERE id = ?", orderId);
                return PaymentStatus.EXPIRED.name();
            }
        }

        return latest.getPaymentStatus() != null ? latest.getPaymentStatus().name() : "PENDING";
    }
}