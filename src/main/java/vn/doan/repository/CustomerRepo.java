package vn.doan.repository;

import java.time.LocalDate;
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

    public List<Customer> findAllCustomers() {
        String sql = "SELECT * FROM customers ORDER BY id DESC";
        return jdbcTemplate.query(sql, cusRowMapper);
    }

    public Optional<Customer> findById(String id){
        String sql = "SELECT * FROM customers WHERE id = ? ";
        try {
            Customer cus = jdbcTemplate.queryForObject(sql, cusRowMapper, id);
            return Optional.ofNullable(cus);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public Optional<Customer> findByUserId(String userId) {
        String sql = "SELECT * FROM customers WHERE userId = ?";
        try {
            Customer customer = jdbcTemplate.queryForObject(sql, cusRowMapper, userId);
            return Optional.ofNullable(customer);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

  public void save(Customer customer) {
    String sql = "INSERT INTO customers (id, userId, name, dateOfBirth, gender, address, phone) " +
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
    String sql = "UPDATE customers SET name = ?, dateOfBirth = ?, gender = ?, address = ?, phone = ? WHERE id = ?";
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
        String sql = "DELETE FROM customers WHERE id = ?";
        jdbcTemplate.update(sql,id);
    }

    public Optional<Customer> findByCustomerName(String cusName) {
        String sql = "SELECT * FROM customers WHERE name = ?";
        try{
        Customer cus = jdbcTemplate.queryForObject(sql, cusRowMapper, cusName);
            return Optional.ofNullable(cus);
        } catch (EmptyResultDataAccessException e) {
                return Optional.empty();
        }
    }

     public Optional<Customer> findByPhone(String phone) {
        String sql = "SELECT * FROM customers WHERE phone = ?";
        try{
        Customer cus = jdbcTemplate.queryForObject(sql, cusRowMapper, phone);
            return Optional.ofNullable(cus);
        } catch (EmptyResultDataAccessException e) {
                return Optional.empty();
        }
    }


    public boolean existsByPhone(String phone) {
        String sql = "SELECT COUNT(*) FROM customers WHERE phone = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, phone);
        return count != null && count > 0;
    }

}
