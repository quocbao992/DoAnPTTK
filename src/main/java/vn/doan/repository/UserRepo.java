package vn.doan.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import vn.doan.domain.User;
@SuppressWarnings("null")
@Repository 
public class UserRepo {
    @Autowired 
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<User> userRowMapper = (rs, rowNum) -> new User(
        rs.getString("id"),
        rs.getString("username"),
        rs.getString("hashPassword"),
        rs.getString("role"),
        rs.getString("email"),
        rs.getString("avatarUrl"),
        rs.getObject("createdAt", LocalDateTime.class),
        rs.getObject("updatedAt", LocalDateTime.class)
    );

    public List<User> getAllUserList() {
        String sql = "SELECT * FROM users ORDER BY id DESC";
        return jdbcTemplate.query(sql, userRowMapper);
    }

    public Optional<User> findById(String id){
        String sql = "SELECT * FROM users WHERE id = ? ";
        try {
            User user = jdbcTemplate.queryForObject(sql, userRowMapper, id);
            return Optional.ofNullable(user);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public void save(User user) {
        String sql = "INSERT INTO users (id, username, hashPassword, email, avatarUrl, role, createdAt, updatedAt) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql,
            user.getId(),
            user.getUsername(),
            user.getHashPassword(),
            user.getEmail(),
            user.getAvatarUrl(),
            user.getRole(),
            LocalDateTime.now(),
            LocalDateTime.now()
        );
    }   

    public void update(User user) {
    String sql = "UPDATE users SET avatarUrl = ?, updatedAt = ? WHERE id = ?";
    jdbcTemplate.update(sql,
        user.getAvatarUrl(),
        LocalDateTime.now(),
        user.getId()
    );
    }

    public void delete(String id) {
        String sql = "DELETE FROM users WHERE id = ?";
        jdbcTemplate.update(sql,id);
    }

    public Optional<User> findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        try{
        User user = jdbcTemplate.queryForObject(sql, userRowMapper, username);
            return Optional.ofNullable(user);
        } catch (EmptyResultDataAccessException e) {
                return Optional.empty();
        }
    }

    public Optional<User> findByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email = ?";
        try{
        User user = jdbcTemplate.queryForObject(sql, userRowMapper, email);
            return Optional.ofNullable(user);
        } catch (EmptyResultDataAccessException e) {
                return Optional.empty();
        }
    }

    public boolean existsByUsername(String username) {
    String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
    Integer count = jdbcTemplate.queryForObject(sql, Integer.class, username);
    return count != null && count > 0;
    }

    public boolean existsByEmail(String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, email);
        return count != null && count > 0;
    }

    public void updatePassword(String userId, String encodedPassword) {
    String sql = "UPDATE users SET hashPassword = ?, updatedAt = ? WHERE id = ?";
    jdbcTemplate.update(sql, encodedPassword, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now()), userId);
}

}
