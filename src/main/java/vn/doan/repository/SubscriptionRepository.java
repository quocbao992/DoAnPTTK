package vn.doan.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import vn.doan.domain.Subscription;
import vn.doan.domain.enums.SubscriptionStatus;
import vn.doan.dto.response.SubscriptionResponse;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
@SuppressWarnings("null")
@Repository
public class SubscriptionRepository{

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired 
    private PackageRepository packageRepository;

    private final RowMapper<Subscription> subscriptionRowMapper = (rs, rowNum) -> {
        Subscription sub = new Subscription();
        sub.setId(rs.getString("id"));
        sub.setCustomerId(rs.getString("customerId"));
        sub.setPackageId(rs.getString("packageId"));
        sub.setStartDate(rs.getObject("startDate", LocalDateTime.class));
        sub.setEndDate(rs.getObject("endDate", LocalDateTime.class));

        String statusStr = rs.getString("status");
        if (statusStr != null) {
            sub.setStatus(SubscriptionStatus.valueOf(statusStr));
        }
        return sub;
    };

    /*private final RowMapper<SubscriptionResponse> subscriptionResponseRowMapper = (rs, rowNum) -> new SubscriptionResponse(
            rs.getString("id"),
            rs.getString("package_name"),
            rs.getDate("start_date") != null ? rs.getDate("start_date").toLocalDate() : null,
            rs.getDate("end_date") != null ? rs.getDate("end_date").toLocalDate() : null,
            SubscriptionStatus.valueOf(rs.getString("status")), // Map Enum an toàn
            rs.getLong("price")
    );*/

    public void save(Subscription subscription){
        String sql = "INSERT INTO subscription (id, customerId, packageId, startDate, endDate, status) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql,subscription.getId(), subscription.getCustomerId(), subscription.getPackageId(), subscription.getStartDate(), subscription.getEndDate(), subscription.getStatus() != null ? subscription.getStatus().name() : SubscriptionStatus.ACTIVE.name());
    }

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

    public List<Map<String, Object>> findSubscriptionsWithPackageByCustomerId(String cusId){
        String sql = "SELECT s.id, p.name AS packageName, s.startDate, s.endDate, s.status, p.durationInDays " +
                     "FROM subscription s " +
                     "JOIN package p ON s.packageId = p.id " +
                     "WHERE s.customerId = ? " +
                     "ORDER BY s.startDate DESC";
        return jdbcTemplate.queryForList(sql, cusId);
    }

    /*public Optional<LocalDateTime> findLastestEndDateByCustomerId(String cusId){
        String sql = "SELECT MAX(endDate) FROM subscription " +
                    "WHERE customerId = ? AND endDate > GETDATE() AND status <> 'CANCELLED'";
        java.sql.Timestamp maxTimestamp = jdbcTemplate.queryForObject(sql, java.sql.Timestamp.class, cusId);

        if (maxTimestamp != null) {
            return Optional.of(maxTimestamp.toLocalDateTime());
        }
        return Optional.empty();
    } */

    public Optional<LocalDateTime> findLastestEndDateByCustomerId(String cusId) {
        String sql = "SELECT MAX(endDate) FROM subscription " +
                    "WHERE customerId = ? AND endDate > GETDATE() AND status <> 'CANCELLED'";
        java.sql.Timestamp ts = jdbcTemplate.queryForObject(sql, java.sql.Timestamp.class, cusId);
        return Optional.ofNullable(ts).map(java.sql.Timestamp::toLocalDateTime);
    }   

    public void saveSubscriptionForPackage(String customerId, String packageId) {
        // Lấy thời hạn số ngày của gói từ DB
       int durationInDays = packageRepository.getDurationInDaysFromPackage(packageId);

        // Tính toán nối tiếp ngày tập
        Optional<LocalDateTime> latestEndDate = findLastestEndDateByCustomerId(customerId);
        LocalDateTime startDate;
        SubscriptionStatus status;

       if (latestEndDate.isPresent()) {
            // Khách đang còn hạn: Nối tiếp ngay sau ngày hết hạn xa nhất
            startDate = latestEndDate.get();
            status = SubscriptionStatus.QUEUED; // Đang chờ đến lượt
        } else {
            // Khách chưa có gói hoặc đã hết hạn: Kích hoạt ngay hôm nay
            startDate = LocalDateTime.now();
            status = SubscriptionStatus.ACTIVE;
        }

        LocalDateTime endDate = startDate.plusDays(durationInDays);
        
        Subscription subscription = new Subscription();
        String subscriptionId = UUID.randomUUID().toString();
        subscription.setId(subscriptionId);
        subscription.setCustomerId(customerId);
        subscription.setPackageId(packageId);
        subscription.setStartDate(startDate);
        subscription.setEndDate(endDate);
        subscription.setStatus(status);

        save(subscription);
  
}
    public List<Subscription> findByUserId(String userId) {
    String sql = "SELECT s.* FROM subscription s " +
                 "JOIN customer c ON s.customerId = c.id " +
                 "WHERE c.userId = ? ORDER BY s.startDate DESC";
    return jdbcTemplate.query(sql, subscriptionRowMapper, userId);
}

    public int update(Subscription s) {
        String sql = "UPDATE subscription SET startDate = ?, endDate = ?, status = ? WHERE id = ?";
        return jdbcTemplate.update(sql, s.getStartDate(), s.getEndDate(), s.getStatus().name(), s.getId());
    }

    public List<Subscription> findExpiredActiveSubscriptions() {
        String sql = "SELECT * FROM subscription WHERE status = 'ACTIVE' AND endDate < GETDATE()";
        return jdbcTemplate.query( sql, subscriptionRowMapper);
    }

    public List<Subscription> findQueuedReadyToStart() {
        String sql = "SELECT * FROM subscription WHERE status = 'QUEUED' AND startDate <= GETDATE()";
        return jdbcTemplate.query(sql, subscriptionRowMapper);
    }

    public List<Subscription> findExpiringByCustomerId(String customerId, int days) {
        String sql = "SELECT * FROM subscription WHERE customerId = ? AND status = 'ACTIVE' " +
                "AND endDate BETWEEN GETDATE() AND DATEADD(day, ?, GETDATE())";
        return jdbcTemplate.query(sql, subscriptionRowMapper, customerId, days);
    }

}
