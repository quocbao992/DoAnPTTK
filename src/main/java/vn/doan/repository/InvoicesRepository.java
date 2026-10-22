package vn.doan.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import vn.doan.domain.Invoices;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@SuppressWarnings("null")
@Repository 
public class InvoicesRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<Invoices> invoicesRowMapper = (rs, rowNum) -> new Invoices(
        rs.getString("id"),
        rs.getString("invoiceNumber"),
        rs.getString("orderId"),
        rs.getLong("totalPaid"),
        rs.getObject("issuedDate", LocalDateTime.class)
    );
    
    public int save(Invoices invoices) {
        String sql = "INSERT INTO invoices(id, invoiceNumber, orderId, totalPaid, issuedDate) VALUES (?, ?, ?, ?, ?)";
        return jdbcTemplate.update(sql,
            invoices.getId(),
            invoices.getInvoiceNumber(),
            invoices.getOrderId(),
            invoices.getTotalPaid(),
            invoices.getIssuedDate()
        );
    }

    public Optional<Invoices> findByOrderId(String orderId) {
        String sql = "SELECT * FROM invoices WHERE orderId = ?";
        try {
            Invoices invoice = jdbcTemplate.queryForObject(sql, invoicesRowMapper, orderId);
            return Optional.ofNullable(invoice);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public Optional<Invoices> findByInvoiceNumber(String invoiceNumber) {
        String sql = "SELECT * FROM invoices WHERE invoiceNumber = ?";
        try {
            Invoices invoice = jdbcTemplate.queryForObject(sql, invoicesRowMapper, invoiceNumber);
            return Optional.ofNullable(invoice);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public int update(Invoices invoices) {
        String sql = "UPDATE invoices SET totalPaid = ?, issuedDate = ? WHERE id = ?";
        return jdbcTemplate.update(sql,
            invoices.getTotalPaid(),
            invoices.getIssuedDate(),
            invoices.getId());
    }

    public List<Invoices> findByCustomerId(String customerId) {
        String sql = "SELECT i.* FROM invoices i " +
                     "INNER JOIN [orders] o ON i.orderId = o.id " +
                     "WHERE o.customerId = ? " +
                     "ORDER BY i.issuedDate DESC";
        return jdbcTemplate.query(sql, invoicesRowMapper, customerId);
    }
}