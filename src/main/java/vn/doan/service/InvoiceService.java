package vn.doan.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.doan.domain.Invoices;
import vn.doan.domain.Payment;
import vn.doan.repository.InvoicesRepository;
import vn.doan.repository.PaymentRepository;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service 
public class InvoiceService{
    @Autowired 
    private InvoicesRepository InvoicesRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Transactional
    public Invoices createInvoice(String orderId){
        List<Payment> payments = paymentRepository.findByOrderId(orderId);
        long totalPaid = 0;
        for(Payment p : payments){
            if(p.getPaymentStatus() == vn.doan.domain.enums.PaymentStatus.SUCCESS){
                totalPaid += p.getTotalAmount();
            }
        }

        String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomPart = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        String invoiceNumber = "INV-" + datePart + "-" + randomPart;

        Invoices invoice = new Invoices(
            UUID.randomUUID().toString(),
            invoiceNumber,
            orderId,
            totalPaid,
            LocalDateTime.now()
        );

        InvoicesRepository.save(invoice);
        return invoice;
    }

    public byte[] getInvoicePdf(String invoiceId) {
        String invoiceContent = "=== HOÁ ĐƠN PHÒNG GYM ===\n" +
                                "Mã tra cứu: " + invoiceId + "\n" +
                                "Cảm ơn quý khách đã sử dụng dịch vụ!";
        
        return invoiceContent.getBytes(StandardCharsets.UTF_8);
    }
}