package vn.doan.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import vn.doan.domain.Invoices;
import java.time.LocalDateTime;

import java.util.List;

@Repository 
public class InvoicesRepository{

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public final RowMapper<Invoices> invoicesRowMapper = (rs, rowNum) -> new Invoices (
        rs.getString("id"),
        rs.getString("invoiceNumber"),
        rs.getString("orderId"),
        rs.getLong("totalPaid"),
        rs.getObject("issuedDate", LocalDateTime.class)
    );
    
    public int save(Invoices invoices){
        String sql = "INSERT INTO invoices(id, invoiceNumber, orderId, totalPaid, issuedDate) VALUES (?, ?, ?, ?, ?)";
        return jdbcTemplate.update(sql,
        invoices.getId(),
        invoices.getInvoiceNumber(),
        invoices.getOrderId(),
        invoices.getTotalPaid(),
        invoices.getIssuedDate()
        );
    }

    public List<Invoices> findByOrderId(String orderId){
        String sql = "SELECT * FROM invoices WHERE orderId = ? ";
        return jdbcTemplate.query(sql, invoicesRowMapper, orderId);
    }

    public List<Invoices> findByInvoicesNumber(String invoiceNumber){
        String sql = "SELECT * FROM invoices WHERE invoiceNumber = ?";
        return jdbcTemplate.query(sql, invoicesRowMapper, invoiceNumber);
    }
}