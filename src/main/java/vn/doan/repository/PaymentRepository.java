package vn.doan.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import vn.doan.domain.Payment;
import vn.doan.domain.enums.PaymentMethod;
import vn.doan.domain.enums.PaymentStatus;

import java.time.LocalDateTime;
import java.util.List;

@SuppressWarnings("null")
@Repository
public class PaymentRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<Payment> paymentRowMapper = (rs, rowNum) -> {
        Payment payment = new Payment();
        payment.setId(rs.getString("id"));
        payment.setOrderId(rs.getString("orderId"));
        payment.setTotalAmount(rs.getLong("totalAmount"));
        String methodStr = rs.getString("paymentMethod");
        if (methodStr != null) {
            try {
                payment.setPaymentMethod(PaymentMethod.valueOf(methodStr));
            } catch (IllegalArgumentException e) {
                payment.setPaymentMethod(PaymentMethod.BANK_TRANSFER);
            }
        }

        String statusStr = rs.getString("paymentStatus");
        if (statusStr != null) {
            try {
                payment.setPaymentStatus(PaymentStatus.valueOf(statusStr));
            } catch (IllegalArgumentException e) {
                payment.setPaymentStatus(PaymentStatus.PENDING);
            }
        }

        payment.setPaymentDate(rs.getObject("paymentDate", LocalDateTime.class));
        return payment;
    };

    public int save(Payment payment) {
        payment.validate();
        String sql = "INSERT INTO payment(id, orderId, totalAmount, paymentMethod, paymentStatus, paymentDate) VALUES (?, ?, ?, ?, ?, ?)";
        return jdbcTemplate.update(
            sql,
            payment.getId(),
            payment.getOrderId(),
            payment.getTotalAmount(),
            payment.getPaymentMethod() != null ? payment.getPaymentMethod().name() : null,
            payment.getPaymentStatus() != null ? payment.getPaymentStatus().name() : null,
            payment.getPaymentDate()
        );
    }

    public List<Payment> findByOrderId(String orderId) {
        String sql = "SELECT * FROM payment WHERE orderId = ? ORDER BY paymentDate ASC, id ASC";
        return jdbcTemplate.query(sql, paymentRowMapper, orderId);
    }

    public List<Payment> findByPaymentStatus(PaymentStatus paymentStatus) {
        String sql = "SELECT * FROM payment WHERE paymentStatus = ?";
        return jdbcTemplate.query(
            sql,
            paymentRowMapper,
            paymentStatus != null ? paymentStatus.name() : null
        );
    }

    public int updateStatus(String orderId, PaymentStatus status) {
        String sql = "UPDATE payment SET paymentStatus = ? WHERE orderId = ?";
        return jdbcTemplate.update(sql, status != null ? status.name() : null, orderId);
    }

    public int updatePendingStatus(String orderId, PaymentStatus status) {
        String sql = "UPDATE payment SET paymentStatus = ? WHERE orderId = ? AND paymentStatus = 'PENDING'";
        return jdbcTemplate.update(sql, status != null ? status.name() : null, orderId);
    }

    public int updateStatusById(String paymentId, PaymentStatus status, LocalDateTime paymentDate) {
        String sql = "UPDATE payment SET paymentStatus = ?, paymentDate = ? WHERE id = ? AND paymentStatus = 'PENDING'";
        return jdbcTemplate.update(sql, status != null ? status.name() : null, paymentDate, paymentId);
    }
}
