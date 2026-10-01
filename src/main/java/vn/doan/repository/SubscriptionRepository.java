package vn.doan.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import io.micrometer.common.lang.NonNull;
import vn.doan.domain.Subscription;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
@SuppressWarnings("null")
@Repository
public class SubscriptionRepository{

    @Autowired
    private JdbcTemplate jdbcTemplate;
    @NonNull 
    private final RowMapper<Subscription> subscriptionRowMapper = (rs, rowNum) -> new Subscription(
        rs.getString("id"),
        rs.getString("customerId"),
        rs.getString("packageId"),
        rs.getObject("startDate", LocalDateTime.class),
        rs.getObject("endDate", LocalDateTime.class),
        rs.getString("status")
    );

    public Optional<Subscription> findById(String id){
        String sql = "SELECT * from subscription WHERE id = ? ";
        try {
            Subscription subscription = jdbcTemplate.queryForObject(sql, subscriptionRowMapper, id);
            return Optional.ofNullable(subscription);
        }
        catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    } 

    public List<Subscription> findByCustomerId(String customerId){
        String sql = "SELECT * from subscription WHERE customerId = ?";
        return jdbcTemplate.query(sql, subscriptionRowMapper, customerId );
    }

    public List<Subscription> findActiveSubscriptionByCustomerId(String customerId){
        String sql = "SELECT * from subscription WHERE customerId = ? AND status ='ACTIVE' AND endDate >= getDate()";
        return jdbcTemplate.query(sql, subscriptionRowMapper, customerId );
    } 

    public List<Subscription> findExpiringSubscriptions(int days){
        String sql = "SELECT * FROM subscription WHERE status = 'ACTIVE' AND endDate BETWEEN GETDATE() AND DATEADD(day, ?, GETDATE())";
        return jdbcTemplate.query(sql, subscriptionRowMapper, days);
    }
}