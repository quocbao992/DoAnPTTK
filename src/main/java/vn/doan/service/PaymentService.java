package vn.doan.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.doan.domain.Payment;
import vn.doan.dto.PaymentCallbackDTO;
import vn.doan.dto.PaymentResult;
import vn.doan.repository.InvoicesRepository;
import vn.doan.repository.PaymentRepository;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PaymentService {

    @Autowired 
    private PaymentRepository paymentRepository;

    @Autowired
    private InvoicesRepository invoicesRepository;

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

    @Transactional
    public PaymentResult handlePaymentCallback(PaymentCallbackDTO callbackData){
        boolean isSuccess = "00".equalsIgnoreCase(callbackData.getResponseCode()) || "SUCCESS".equalsIgnoreCase(callbackData.getResponseCode()) || "PAID".equalsIgnoreCase(callbackData.getResponseCode());
        String Status = isSuccess ? "PAID" : "FAILED";

        String rawMethod = callbackData.getPaymentMethod();
        String normalizedMethod = "BANK_TRANSFER";

        if (rawMethod != null) {
            String upper = rawMethod.trim().toUpperCase();
            if ("CASH".equals(upper)) {
                normalizedMethod = "CASH";
            } else if ("CARD".equals(upper) || "ATM".equals(upper) || "VISA".equals(upper) || "MASTERCARD".equals(upper)) {
                normalizedMethod = "CARD";
            } else {
                normalizedMethod = "BANK_TRANSFER"; // VNPay, MoMo, QR Code -> BANK_TRANSFER
            }
        }

        LocalDateTime paymentTime = callbackData.getPaymentDate() != null 
                ? callbackData.getPaymentDate() 
                : LocalDateTime.now();

        Payment payment = new Payment(
            UUID.randomUUID().toString(),
            callbackData.getOrderId(),
            callbackData.getAmount(),
            normalizedMethod,
            status,
            paymentTime
        );

        payment.validate();

        paymentRepository.save(payment);

        if (isSuccess) {
            String updateOrderSql = "UPDATE [order] SET status = 'PAID' WHERE id = ?";
            jdbcTemplate.update(updateOrderSql, callbackData.getOrderId());
            subscriptionService.activateSubscriptionByOrderId(callbackData.getOrderId());
            invoiceService.createInvoice(callbackData.getOrderId());
            return new PaymentResult(true, "Thanh toán thành công và đã xuất hóa đơn", callbackData.getOrderId());
        }

        return new PaymentResult(false, "Giao dịch thanh toán thất bại", callbackData.getOrderId());
    }
}