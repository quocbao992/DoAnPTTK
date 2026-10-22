package vn.doan.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.doan.domain.Invoices;
import vn.doan.repository.InvoicesRepository;
import vn.doan.repository.PaymentRepository;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.UUID;

@Service 
public class InvoiceService {

    @Autowired 
    private InvoicesRepository invoicesRepository; 

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate; 

    @Transactional
    public void createInvoice(String orderId) {
        // Kiểm tra nếu đơn hàng này ĐÃ CÓ hóa đơn rồi thì không INSERT thêm nữa
        if (invoicesRepository.findByOrderId(orderId).isPresent()) {
            return;
        }

        // Lấy tổng tiền đơn hàng
        long totalPaid = 500000L;
        try {
            Long amount = jdbcTemplate.queryForObject("SELECT total_price FROM [orders] WHERE id = ?", Long.class, orderId);
            if (amount != null && amount > 0) {
                totalPaid = amount;
            }
        } catch (Exception ignored) {}

        // Tạo hóa đơn mới với UUID và mã duy nhất (tránh trùng invoiceNumber)
        String invoiceId = UUID.randomUUID().toString();
        String invoiceNumber = "INV-" + System.currentTimeMillis();

        Invoices invoice = new Invoices(
            invoiceId,
            invoiceNumber,
            orderId,
            totalPaid,
            LocalDateTime.now()
        );

        invoicesRepository.save(invoice);
    }

    public byte[] getInvoicePdf(String invoiceId) {
        String invoiceContent = "=== HOÁ ĐƠN PHÒNG GYM ===\n" +
                                "Mã tra cứu: " + invoiceId + "\n" +
                                "Cảm ơn quý khách đã sử dụng dịch vụ!";
        
        return invoiceContent.getBytes(StandardCharsets.UTF_8);
    }
}