package vn.doan.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import vn.doan.domain.Invoices;
import vn.doan.dto.response.InvoiceResponse;
import vn.doan.repository.InvoicesRepository;
import vn.doan.service.InvoiceService;

import java.util.Optional;
@SuppressWarnings("null")
@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    @Autowired
    private InvoiceService invoiceService;

    @Autowired
    private InvoicesRepository invoicesRepository;

    /**
     * Tra cứu hóa đơn theo số hóa đơn (invoiceNumber)
     */
    @GetMapping("/number/{invoiceNumber}")
    public ResponseEntity<?> getByInvoiceNumber(@PathVariable String invoiceNumber) {
        Optional<Invoices> invoiceOpt = invoicesRepository.findByInvoiceNumber(invoiceNumber);
        if (invoiceOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Invoices inv = invoiceOpt.get();
        InvoiceResponse response = new InvoiceResponse(
            inv.getId(),
            inv.getInvoiceNumber(),
            inv.getOrderId(),
            inv.getTotalPaid(),
            inv.getIssuedDate()
        );
        return ResponseEntity.ok(response);
    }

    /**
     * Tra cứu hóa đơn theo mã đơn hàng (orderId)
     */
    @GetMapping("/order/{orderId}")
    public ResponseEntity<?> getByOrderId(@PathVariable String orderId) {
        Optional<Invoices> invoiceOpt = invoicesRepository.findByOrderId(orderId);
        if (invoiceOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Invoices inv = invoiceOpt.get();
        InvoiceResponse response = new InvoiceResponse(
            inv.getId(),
            inv.getInvoiceNumber(),
            inv.getOrderId(),
            inv.getTotalPaid(),
            inv.getIssuedDate()
        );
        return ResponseEntity.ok(response);
    }

    /**
     * Tải file PDF của hóa đơn
     */
    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> downloadInvoicePdf(@PathVariable String id) {
        byte[] pdfBytes = invoiceService.getInvoicePdf(id);

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=invoice_" + id + ".pdf")
            .contentType(MediaType.APPLICATION_PDF)
            .body(pdfBytes);
    }
}