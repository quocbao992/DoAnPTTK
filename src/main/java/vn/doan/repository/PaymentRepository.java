package vn.doan.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import vn.doan.domain.Payment;

import java.util.List;
import java.util.Optional;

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
        
    }
}
