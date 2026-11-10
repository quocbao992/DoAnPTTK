package vn.doan.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import vn.doan.domain.Customer;
@SuppressWarnings("null")

@Repository 
public class CustomerRepo {
    @Autowired 
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<Customer> cusRowMapper = (rs, rowNum) -> new Customer(
        rs.getString("id"),
        rs.getString("userId"),
        rs.getString("name"),
        rs.getObject("dateOfBirth", LocalDate.class),
        rs.getBoolean("gender"),
        rs.getString("address"),
        rs.getString("phone")
    );

    private final RowMapper<Customer> cusWithSubscriptionRowMapper = (rs, rowNum) -> {
        Customer c = new Customer(
            rs.getString("id"),
            rs.getString("userId"),
            rs.getString("name"),
            rs.getObject("dateOfBirth", LocalDate.class),
            rs.getBoolean("gender"),
            rs.getString("address"),
            rs.getString("phone")
        );
        c.setPackageName(rs.getString("packageName"));
        c.setStartDate(rs.getObject("startDate", LocalDateTime.class));
        c.setEndDate(rs.getObject("endDate", LocalDateTime.class));
        c.setSubscriptionStatus(rs.getString("subscriptionStatus"));
        Object daysObj = rs.getObject("daysRemaining");
        if (daysObj != null) {
            c.setDaysRemaining(((Number) daysObj).intValue());
        }
        return c;
    };

    public List<Customer> findAllCustomers() {
        String sql = "SELECT c.id, c.userId, c.name, c.dateOfBirth, c.gender, c.address, c.phone, " +
                     "       s.packageName, s.startDate, s.endDate, s.status AS subscriptionStatus, s.daysRemaining " +
                     "FROM customer c " +
                     "OUTER APPLY ( " +
                     "    SELECT TOP 1 sub.id, sub.packageId, pkg.name AS packageName, sub.startDate, sub.endDate, sub.status, " +
                     "           CASE " +
                     "               WHEN sub.status = 'ACTIVE' AND sub.endDate > GETDATE() " +
                     "                   THEN DATEDIFF(day, GETDATE(), sub.endDate) " +
                     "               ELSE 0 " +
                     "           END AS daysRemaining " +
                     "    FROM subscription sub " +
                     "    LEFT JOIN package pkg ON sub.packageId = pkg.id " +
                     "    WHERE sub.customerId = c.id AND sub.status = 'ACTIVE' AND sub.endDate >= GETDATE() " +
                     "    ORDER BY sub.endDate DESC " +
                     ") s " +
                     "ORDER BY c.id DESC";
        return jdbcTemplate.query(sql, cusWithSubscriptionRowMapper);
    }

    public Optional<Customer> findById(String id){
        String sql = "SELECT * FROM customer WHERE id = ? ";
        try {
            Customer cus = jdbcTemplate.queryForObject(sql, cusRowMapper, id);
            return Optional.ofNullable(cus);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public Optional<Customer> findByUserId(String userId) {
        String sql = "SELECT * FROM customer WHERE userId = ?";
        try {
            Customer customer = jdbcTemplate.queryForObject(sql, cusRowMapper, userId);
            return Optional.ofNullable(customer);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

  public void save(Customer customer) {
    String sql = "INSERT INTO customer (id, userId, name, dateOfBirth, gender, address, phone) " +
                 "VALUES (?, ?, ?, ?, ?, ?, ?)";
    jdbcTemplate.update(sql,
        customer.getId(),
        customer.getUserId(),
        customer.getName(),
        customer.getDateOfBirth(),
        customer.isGender(),
        customer.getAddress(),
        customer.getPhone()
    );
    }   

    public void update(Customer customer) {
    String sql = "UPDATE customer SET name = ?, dateOfBirth = ?, gender = ?, address = ?, phone = ? WHERE id = ?";
        jdbcTemplate.update(sql,
            customer.getName(),
            customer.getDateOfBirth(),
            customer.isGender(), 
            customer.getAddress(),
            customer.getPhone(),
            customer.getId() 
        );
    }

    public void delete(String id) {
        String sql = "DELETE FROM customer WHERE id = ?";
        jdbcTemplate.update(sql,id);
    }

    public Optional<Customer> findByCustomerName(String cusName) {
        String sql = "SELECT * FROM customer WHERE name = ?";
        try{
        Customer cus = jdbcTemplate.queryForObject(sql, cusRowMapper, cusName);
            return Optional.ofNullable(cus);
        } catch (EmptyResultDataAccessException e) {
                return Optional.empty();
        }
    }

     public Optional<Customer> findByPhone(String phone) {
        String sql = "SELECT * FROM customer WHERE phone = ?";
        try{
        Customer cus = jdbcTemplate.queryForObject(sql, cusRowMapper, phone);
            return Optional.ofNullable(cus);
        } catch (EmptyResultDataAccessException e) {
                return Optional.empty();
        }
    }


    public boolean existsByPhone(String phone) {
        String sql = "SELECT COUNT(*) FROM customer WHERE phone = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, phone);
        return count != null && count > 0;
    }

}
