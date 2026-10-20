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

    // Cấu hình tài khoản nhận tiền tạo ảnh VietQR
    private static final String BANK_ID = "MB"; 
    private static final String ACCOUNT_NO = "0375859041";
    private static final String ACCOUNT_NAME = "NGUYEN NHAT HUY";

    /**
     * 1. Bước 1: Khách bấm Mua -> Tạo giao dịch PENDING và sinh link Checkout / VietQR
     */
    @Transactional
    public PaymentUrlResponse createPaymentUrl(PaymentCreateRequest request) {
        if (request.getPaymentMethod() == null || request.getPaymentMethod().isBlank()) {
            throw new IllegalArgumentException("Vui lòng chọn phương thức thanh toán");
        }
        if (request.getOrderId() == null || request.getOrderId().isBlank()) {
            throw new IllegalArgumentException("Mã đơn hàng không được để trống");
        }

        // Xác định phương thức thanh toán
        PaymentMethod method = PaymentMethod.BANK_TRANSFER;
        if (request.getPaymentMethod().trim().toUpperCase().contains("MOMO")) {
            method = PaymentMethod.MOMO;
        }

        long amount = 500000L; // Giá trị dự phòng ban đầu

        try {
            // Truy vấn tổng tiền thực tế từ bảng đơn hàng theo orderId
            String querySql = "SELECT total_price FROM [orders] WHERE id = ?";
            Long actualAmount = jdbcTemplate.queryForObject(querySql, Long.class, request.getOrderId());
            if (actualAmount != null && actualAmount > 0) {
                amount = actualAmount;
            }
        } catch (Exception e) {
            // Nếu chưa tìm thấy đơn hoặc có lỗi đọc DB, giữ nguyên giá trị mặc định để không gián đoạn luồng tạo QR
        }

        // Lưu bản ghi Payment ở trạng thái PENDING ban đầu
        Payment payment = new Payment(
            UUID.randomUUID().toString(),
            request.getOrderId(),
            amount, // Đã đổi defaultAmount thành amount
            method,
            PaymentStatus.PENDING,
            LocalDateTime.now()
        );
        payment.validate();
        paymentRepository.save(payment);

        // Sinh link ảnh VietQR miễn phí
        String memo = URLEncoder.encode("THANH TOAN " + request.getOrderId(), StandardCharsets.UTF_8);
        String accName = URLEncoder.encode(ACCOUNT_NAME, StandardCharsets.UTF_8);
        String qrImageUrl = String.format(
            "https://img.vietqr.io/image/%s-%s-compact2.png?amount=%d&addInfo=%s&accountName=%s",
            BANK_ID, ACCOUNT_NO, amount, memo, accName // Đã đổi defaultAmount thành amount
        );

        // Đường dẫn trang thanh toán trả về cho Frontend
        String checkoutUrl = "/payment/checkout?orderId=" + request.getOrderId() + "&qr=" + qrImageUrl;

        // Trả về DTO phản hồi
        return new PaymentUrlResponse(request.getOrderId(), checkoutUrl);
    }

    /**
     * 2. Bước 2: Nút "[Giả lập] Xác nhận đã thanh toán" trên Frontend gọi API này
     */
    @Transactional
    public boolean confirmMockSuccess(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Mã đơn hàng không được để trống");
        }

        // Cập nhật trạng thái Payment sang SUCCESS
        int rows = paymentRepository.updateStatus(orderId, PaymentStatus.SUCCESS);
        if (rows <= 0) {
            return false; // Tránh chạy kích hoạt nếu không có đơn hàng tương ứng
        }

        // Cập nhật trạng thái đơn hàng sang COMPLETED
        String updateOrderSql = "UPDATE [orders] SET status = ? WHERE id = ?";
        try {
            jdbcTemplate.update(updateOrderSql, OrderStatus.COMPLETED.name(), orderId);
        } catch (Exception e) {
            jdbcTemplate.update("UPDATE [order] SET status = ? WHERE id = ?", OrderStatus.COMPLETED.name(), orderId);
        }

        // Kích hoạt gói tập cho khách
        subscriptionService.activateSubscriptionByOrderId(orderId);

        // Tạo hóa đơn
        invoiceService.createInvoice(orderId);

        return true;
    }

    @Transactional(readOnly = true)
    public List<Payment> findByOrderId(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Mã đơn hàng không được để trống");
        }

        return paymentRepository.findByOrderId(orderId);
    }

    /**
     * 3. Giữ lại hàm Callback xử lý webhook dự phòng
     */
    @Transactional
    public PaymentResult handlePaymentCallback(PaymentCallbackDTO callbackData) {
        boolean isSuccess = "00".equalsIgnoreCase(callbackData.getResponseCode()) 
                || "SUCCESS".equalsIgnoreCase(callbackData.getResponseCode()) 
                || "PAID".equalsIgnoreCase(callbackData.getResponseCode());
        PaymentStatus status = isSuccess ? PaymentStatus.SUCCESS : PaymentStatus.FAILED;

        String rawMethod = callbackData.getPaymentMethod();
        PaymentMethod paymentMethod = PaymentMethod.BANK_TRANSFER;

        if (rawMethod != null && rawMethod.trim().toUpperCase().contains("MOMO")) {
            paymentMethod = PaymentMethod.MOMO;
        }

        LocalDateTime paymentTime = callbackData.getPaymentDate() != null 
                ? callbackData.getPaymentDate() 
                : LocalDateTime.now();

        long amount = callbackData.getAmount() != null ? callbackData.getAmount() : 0L;

        Payment payment = new Payment(
            UUID.randomUUID().toString(),
            callbackData.getOrderId(),
            amount,
            paymentMethod,
            status,
            paymentTime
        );

        payment.validate();
        paymentRepository.save(payment);

        if (isSuccess) {
            try {
                jdbcTemplate.update("UPDATE [orders] SET status = ? WHERE id = ?", OrderStatus.COMPLETED.name(), callbackData.getOrderId());
            } catch (Exception e) {
                jdbcTemplate.update("UPDATE [order] SET status = ? WHERE id = ?", OrderStatus.COMPLETED.name(), callbackData.getOrderId());
            }
            subscriptionService.activateSubscriptionByOrderId(callbackData.getOrderId());
            invoiceService.createInvoice(callbackData.getOrderId());
            return new PaymentResult(PaymentStatus.SUCCESS,
                    "Thanh toán thành công và đã xuất hóa đơn", callbackData.getOrderId());
        }

        return new PaymentResult(PaymentStatus.FAILED,
                "Giao dịch thanh toán thất bại", callbackData.getOrderId());
    }

    @Transactional(readOnly = true)
    public String getPaymentStatusByOrderId(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Mã đơn hàng không được để trống");
        }
        List<Payment> list = paymentRepository.findByOrderId(orderId);
        if (list.isEmpty()) {
            return "NOT_FOUND";
        }
        Payment latest = list.get(list.size() - 1);
        return latest.getPaymentStatus() != null ? latest.getPaymentStatus().name() : "PENDING";
    }
}