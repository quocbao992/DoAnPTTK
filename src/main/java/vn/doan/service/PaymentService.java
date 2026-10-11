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
import vn.doan.dto.response.PaymentResult;
import vn.doan.repository.PaymentRepository;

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

    public String createPaymentUrl(String orderId, String paymentMethod){
        if("CASH".equalsIgnoreCase(paymentMethod)){
            return "/payment/cash-pending?orderId=" + orderId;
        } else if ("VNPay".equalsIgnoreCase(paymentMethod)){
            return "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html?orderId=" + orderId;
        } else if ("MOMO".equalsIgnoreCase(paymentMethod)){
            return "https://test-payment.momo.vn/v2/gateway/api/create?orderId=" + orderId;
        }
        return "/payment/error";
    }

    @Transactional(readOnly = true)
    public List<Payment> findByOrderId(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Mã đơn hàng không được để trống");
        }

        return paymentRepository.findByOrderId(orderId);
    }

    @Transactional
    public PaymentResult handlePaymentCallback(PaymentCallbackDTO callbackData){
        boolean isSuccess = "00".equalsIgnoreCase(callbackData.getResponseCode()) || "SUCCESS".equalsIgnoreCase(callbackData.getResponseCode()) || "PAID".equalsIgnoreCase(callbackData.getResponseCode());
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
            String updateOrderSql = "UPDATE orders SET status = ? WHERE id = ?";
            jdbcTemplate.update(updateOrderSql, OrderStatus.COMPLETED.name(), callbackData.getOrderId());
            subscriptionService.activateSubscriptionByOrderId(callbackData.getOrderId());
            invoiceService.createInvoice(callbackData.getOrderId());
            return new PaymentResult(PaymentStatus.SUCCESS,
                    "Thanh toán thành công và đã xuất hóa đơn", callbackData.getOrderId());
        }

        return new PaymentResult(PaymentStatus.FAILED,
                "Giao dịch thanh toán thất bại", callbackData.getOrderId());
    }
}
