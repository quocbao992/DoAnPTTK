package vn.doan.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import vn.doan.domain.Payment;
import java.time.LocalDateTime;

import java.util.List;

@Repository 
public class PaymentRepository{

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<Payment> paymentRowMapper = (rs, rowNum) -> new Payment (
        rs.getString("id"),
        rs.getString("orderId"),
        rs.getLong("totalAmount"),
        rs.getString("paymentMethod"),
        rs.getString("paymentStatus"),
        rs.getObject("paymentDate", LocalDateTime.class)
    );

    public int save(Payment payment){
        String sql = "INSERT INTO payment(id, orderId, totalAmount, paymentMethod, paymentStatus, paymentDate) VALUES (?, ?, ?, ?, ?, ?)";
        return jdbcTemplate.update(sql,
        payment.getId(),
        payment.getOrderId(),
        payment.getTotalAmount(),
        payment.getPaymentMethod(),
        payment.getPaymentStatus(),
        payment.getPaymentDate());
    }

    public List<Payment> findByOrderId(String orderId){
        String sql = "SELECT * FROM payment WHERE orderId = ?";
        return jdbcTemplate.query(sql, paymentRowMapper, orderId);
    }

    public List<Payment> findByPaymentStatus(String paymentStatus){
        String sql = "SELECT * FROM payment WHERE paymentStatus = ?";
        return jdbcTemplate.query(sql, paymentRowMapper, paymentStatus);
    }
}
