package vn.doan.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.doan.config.PaymentFailedException;
import vn.doan.domain.Order;
import vn.doan.domain.OrderItem;
import vn.doan.domain.Payment;
import vn.doan.domain.enums.OrderStatus;
import vn.doan.domain.enums.PaymentMethod;
import vn.doan.domain.enums.PaymentStatus;
import vn.doan.dto.request.PaymentCreateRequest;
import vn.doan.dto.response.PaymentUrlResponse;
import vn.doan.repository.OrderRepository;
import vn.doan.repository.PaymentRepository;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.DoubleSupplier;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductService productService;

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
    public static final int PAYMENT_TIMEOUT_MINUTES = OrderService.PENDING_TIMEOUT_MINUTES;

    private DoubleSupplier randomSupplier = () -> ThreadLocalRandom.current().nextDouble();

    public void setRandomSupplier(DoubleSupplier randomSupplier) {
        this.randomSupplier = randomSupplier != null ? randomSupplier : () -> ThreadLocalRandom.current().nextDouble();
    }

    /**
     * 1. Khách bấm Mua -> Kiểm tra phương thức, tạo đơn PENDING và sinh link VietQR
     */
    @Transactional
    public PaymentUrlResponse createPaymentUrl(PaymentCreateRequest request) {
        if (request == null || request.getOrderId() == null || request.getOrderId().isBlank()) {
            throw new IllegalArgumentException("Mã đơn hàng không được để trống");
        }
        if (request.getPaymentMethod() == null || request.getPaymentMethod().isBlank()) {
            throw new IllegalArgumentException("Vui lòng chọn phương thức thanh toán");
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

        String orderId = request.getOrderId().trim();
        Order order = orderRepository.findById(orderId);
        if (order == null) {
            throw new NoSuchElementException("Không tìm thấy đơn hàng với mã: " + orderId);
        }
        if (order.getStatus() == OrderStatus.COMPLETED) {
            throw new IllegalStateException("Đơn hàng này đã được thanh toán hoàn tất!");
        }
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Đơn hàng này đã bị hủy, không thể thanh toán!");
        }
        if (isOrderExpired(order)) {
            expireOrderAndPayments(orderId);
            throw new IllegalStateException("Đơn hàng đã quá hạn thanh toán 5 phút và đã tự động bị hủy.");
        }

        validateOrderStock(order);

        long amount = order.getTotalAmount();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiredLocal = order.getCreatedAt() != null
                ? order.getCreatedAt().plusMinutes(PAYMENT_TIMEOUT_MINUTES)
                : now.plusMinutes(PAYMENT_TIMEOUT_MINUTES);
        Instant expiredAt = expiredLocal.atZone(ZoneId.systemDefault()).toInstant();

        paymentRepository.updatePendingStatus(orderId, PaymentStatus.CANCELLED);

        // Lưu bản ghi Payment ở trạng thái PENDING
        Payment payment = new Payment(
                UUID.randomUUID().toString(),
                orderId,
                amount,
                method,
                PaymentStatus.PENDING,
                now
        );
        payment.validate();
        paymentRepository.save(payment);

        String memo = URLEncoder.encode("THANH TOAN " + orderId, StandardCharsets.UTF_8);
        String accName = URLEncoder.encode(ACCOUNT_NAME, StandardCharsets.UTF_8);
        String qrImageUrl = String.format(
                "https://img.vietqr.io/image/%s-%s-compact2.png?amount=%d&addInfo=%s&accountName=%s",
                BANK_ID, ACCOUNT_NO, amount, memo, accName
        );

        String checkoutUrl = "/payment/checkout?orderId=" + orderId + "&method=" + method.name() + "&qr=" + qrImageUrl;
        return new PaymentUrlResponse(orderId, checkoutUrl, expiredAt, amount, method.name(), qrImageUrl);
    }

    @Transactional
    public PaymentUrlResponse retryPayment(String orderId, String paymentMethod) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Mã đơn hàng không được để trống");
        }
        String resolvedMethod = paymentMethod;
        if (resolvedMethod == null || resolvedMethod.isBlank()) {
            List<Payment> existing = paymentRepository.findByOrderId(orderId.trim());
            if (!existing.isEmpty()) {
                Payment latest = existing.get(existing.size() - 1);
                if (latest.getPaymentMethod() != null) {
                    resolvedMethod = latest.getPaymentMethod().name();
                }
            }
        }
        if (resolvedMethod == null || resolvedMethod.isBlank()) {
            resolvedMethod = PaymentMethod.BANK_TRANSFER.name();
        }
        return createPaymentUrl(new PaymentCreateRequest(orderId.trim(), resolvedMethod));
    }

    public boolean confirmPayment(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Mã đơn hàng không được để trống");
        }
        String trimmedOrderId = orderId.trim();

        Order order = orderRepository.findById(trimmedOrderId);
        if (order == null) {
            throw new NoSuchElementException("Không tìm thấy đơn hàng với mã: " + trimmedOrderId);
        }
        if (order.getStatus() == OrderStatus.COMPLETED) {
            throw new IllegalStateException("Đơn hàng này đã được thanh toán hoàn tất!");
        }
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Đơn hàng này đã bị hủy hoặc đã hết hạn thanh toán!");
        }
        if (isOrderExpired(order)) {
            expireOrderAndPayments(trimmedOrderId);
            throw new IllegalStateException("Đơn hàng đã quá hạn thanh toán 5 phút và đã tự động bị hủy.");
        }

        if (randomSupplier.getAsDouble() >= 0.6) {
            throw new PaymentFailedException("Thanh toán thất bại. Vui lòng thử lại.");
        }

        boolean ok = confirmMockSuccess(trimmedOrderId);
        if (!ok) {
            throw new IllegalStateException("Không thể xác nhận thanh toán cho đơn hàng: " + trimmedOrderId);
        }
        return true;
    }

    @Transactional
    public boolean confirmMockSuccess(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Mã đơn hàng không được để trống");
        }
        String trimmedOrderId = orderId.trim();

        Order order = orderRepository.findById(trimmedOrderId);
        if (order == null) {
            return false;
        }
        if (order.getStatus() == OrderStatus.COMPLETED || order.getStatus() == OrderStatus.CANCELLED) {
            return false;
        }
        if (isOrderExpired(order)) {
            expireOrderAndPayments(trimmedOrderId);
            throw new IllegalStateException("Đơn hàng đã quá hạn thanh toán 5 phút và đã tự động bị hủy.");
        }

        List<Payment> list = paymentRepository.findByOrderId(trimmedOrderId);
        Payment targetPayment;
        LocalDateTime now = LocalDateTime.now();

        if (list.isEmpty()) {
            targetPayment = new Payment(
                    UUID.randomUUID().toString(),
                    trimmedOrderId,
                    order.getTotalAmount(),
                    PaymentMethod.BANK_TRANSFER,
                    PaymentStatus.PENDING,
                    now
            );
            targetPayment.validate();
            paymentRepository.save(targetPayment);
        } else {
            targetPayment = list.get(list.size() - 1);
            if (targetPayment.getPaymentStatus() == PaymentStatus.SUCCESS) {
                return false;
            }
            if (targetPayment.getPaymentStatus() == PaymentStatus.EXPIRED) {
                throw new IllegalStateException("Giao dịch thanh toán đã hết hạn! Vui lòng tạo thanh toán mới.");
            }
            if (targetPayment.getPaymentStatus() != PaymentStatus.PENDING) {
                return false;
            }
            // KIỂM TRA THỜI GIAN CHỜ: Nếu quá 5 phút kể từ lúc tạo -> Từ chối và chuyển sang EXPIRED
            if (targetPayment.getPaymentDate() != null
                    && !targetPayment.getPaymentDate().plusMinutes(PAYMENT_TIMEOUT_MINUTES).isAfter(now)) {
                expireOrderAndPayments(trimmedOrderId);
                throw new IllegalStateException("Giao dịch thanh toán đã hết hạn! Vui lòng tạo thanh toán mới.");
            }
        }

        // Cập nhật Payment sang SUCCESS
        int rows = paymentRepository.updateStatusById(targetPayment.getId(), PaymentStatus.SUCCESS, now);
        if (rows <= 0) {
            return false;
        }

        // Cập nhật đơn hàng sang COMPLETED
        int orderUpdated = jdbcTemplate.update(
                "UPDATE [orders] SET status = ? WHERE id = ? AND status IN ('PENDING', 'CONFIRMED')",
                OrderStatus.COMPLETED.name(),
                trimmedOrderId
        );
        if (orderUpdated <= 0) {
            throw new IllegalStateException("Đơn hàng đã được xử lý trước đó!");
        }

        deductOrderStock(order);

        if (subscriptionService != null) {
            subscriptionService.activateSubscriptionForOrder(order);
        }

        if (invoiceService != null) {
            try {
                invoiceService.createInvoice(trimmedOrderId);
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
        String trimmedOrderId = orderId.trim();
        Order order = orderRepository.findById(trimmedOrderId);
        if (isOrderExpired(order)) {
            expireOrderAndPayments(trimmedOrderId);
            return PaymentStatus.EXPIRED.name();
        }

        List<Payment> list = paymentRepository.findByOrderId(trimmedOrderId);
        if (list.isEmpty()) {
            if (order != null && order.getStatus() == OrderStatus.PENDING) {
                return PaymentStatus.PENDING.name();
            }
            if (order != null && order.getStatus() == OrderStatus.COMPLETED) {
                return PaymentStatus.SUCCESS.name();
            }
            if (order != null && order.getStatus() == OrderStatus.CANCELLED) {
                return PaymentStatus.CANCELLED.name();
            }
            return "NOT_FOUND";
        }

        Payment latest = list.get(list.size() - 1);

        // Nếu đang PENDING nhưng đã quá thời hạn 5 phút -> Tự động chuyển sang EXPIRED
        if (latest.getPaymentStatus() == PaymentStatus.PENDING && latest.getPaymentDate() != null) {
            if (!latest.getPaymentDate().plusMinutes(PAYMENT_TIMEOUT_MINUTES).isAfter(LocalDateTime.now())) {
                expireOrderAndPayments(trimmedOrderId);
                return PaymentStatus.EXPIRED.name();
            }
        }

        return latest.getPaymentStatus() != null ? latest.getPaymentStatus().name() : "PENDING";
    }

    private boolean isOrderExpired(Order order) {
        return order != null
                && order.getStatus() == OrderStatus.PENDING
                && order.getCreatedAt() != null
                && !order.getCreatedAt().plusMinutes(PAYMENT_TIMEOUT_MINUTES).isAfter(LocalDateTime.now());
    }

    private void expireOrderAndPayments(String orderId) {
        paymentRepository.updatePendingStatus(orderId, PaymentStatus.EXPIRED);
        orderRepository.updateOrderStatus(orderId, OrderStatus.CANCELLED);
        jdbcTemplate.update("UPDATE [orders] SET status = 'CANCELLED' WHERE id = ? AND status = 'PENDING'", orderId);
    }

    private void validateOrderStock(Order order) {
        Map<String, Long> productQuantities = aggregateProductQuantities(order.getItems());
        for (Map.Entry<String, Long> entry : productQuantities.entrySet()) {
            productService.getProductForPurchase(entry.getKey(), entry.getValue());
        }
    }

    private void deductOrderStock(Order order) {
        Map<String, Long> productQuantities = aggregateProductQuantities(order.getItems());
        for (Map.Entry<String, Long> entry : productQuantities.entrySet()) {
            productService.purchaseProduct(entry.getKey(), entry.getValue());
        }
    }

    private Map<String, Long> aggregateProductQuantities(List<OrderItem> items) {
        Map<String, Long> productQuantities = new LinkedHashMap<>();
        if (items == null) {
            return productQuantities;
        }
        for (OrderItem item : items) {
            if (item != null && item.isProduct()) {
                productQuantities.merge(item.getProductId(), item.getQuantity(), Long::sum);
            }
        }
        return productQuantities;
    }
}
