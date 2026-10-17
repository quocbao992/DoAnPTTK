package vn.doan.dto.response;

import java.time.LocalDateTime;

public class InvoiceResponse {
    private String id;
    private String invoiceNumber;
    private String orderId;
    private Long totalPaid;
    private LocalDateTime issuedDate;

    public InvoiceResponse() {}

    public InvoiceResponse(String id, String invoiceNumber, String orderId, Long totalPaid, LocalDateTime issuedDate) {
        this.id = id;
        this.invoiceNumber = invoiceNumber;
        this.orderId = orderId;
        this.totalPaid = totalPaid;
        this.issuedDate = issuedDate;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getInvoiceNumber() { return invoiceNumber; }
    public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public Long getTotalPaid() { return totalPaid; }
    public void setTotalPaid(Long totalPaid) { this.totalPaid = totalPaid; }

    public LocalDateTime getIssuedDate() { return issuedDate; }
    public void setIssuedDate(LocalDateTime issuedDate) { this.issuedDate = issuedDate; }
}