package vn.doan.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import vn.doan.domain.Product;
@SuppressWarnings("null")
@Repository 
public class ProductRepository {
    @Autowired 
    private JdbcTemplate jdbc;
    
    private final RowMapper<Product> pRowMapper = (rs,rowNum) -> new Product(
        rs.getString("id"),
        rs.getString("name"),
        rs.getLong("price"),
        rs.getLong("stockQuantity"),
        rs.getString("description"),
        rs.getString("imageUrl") 
    );

    public Optional<Product> findByID(String id) {
        String sql = "select * from product where id = ? ";
        try {
            Product p = jdbc.queryForObject(sql,pRowMapper,id);
            return Optional.ofNullable(p);
        }
        catch(EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public List<Product> findAll() {
        String sql = "select * from product";
        return jdbc.query(sql,pRowMapper);
    }

    public List<Product> searchByName(String keyword) {
        String sql = "select * from product where name like ?";
        return jdbc.query(sql, pRowMapper, "%" + keyword + "%");
    }


    public List<Product> findByPriceRange(long min, long max) {
        String sql = "select * from product where price between ? and ?";
        return jdbc.query(sql, pRowMapper,min,max);
    }

    public List<Product> findByStockQuantityGreaterThan(long min) {
        String sql = "select * from product where stockQuantity > ?";
        return jdbc.query(sql,pRowMapper,min);
    }

    public List<Product> findOutOfStock() {
        String sql = "select * from product where stockQuantity <= 0";
        return jdbc.query(sql,pRowMapper);
    }

    public int save(Product p) {
        String sql = "insert into product (id,name,price,stockQuantity,description,imageUrl) values(?,?,?,?,?,?)";
        return jdbc.update(sql,p.getId(),p.getName(),p.getPrice(),p.getStockQuantity(),p.getDescription(),p.getImageUrl());
    }

    public int update(Product p) {
        String sql = "update product set name = ? , price = ? ,stockQuantity = ? ,description = ? ,imageUrl = ? where id = ?";
        return jdbc.update(sql,p.getName(),p.getPrice(),p.getStockQuantity(),p.getDescription(),p.getImageUrl(),p.getId());
    }

    public int delete(String id) {
        String sql = "delete from product where id = ?";
        return jdbc.update(sql,id);
    }

    public int decreaseStockIfAvailable(String id, long quantity) {
        String sql = "update product set stockQuantity = stockQuantity - ? "
                + "where id = ? and stockQuantity >= ?";
        return jdbc.update(sql, quantity, id, quantity);
    }

    public int increaseStock(String id, long quantity) {
    return jdbc.update("update product set stockQuantity = stockQuantity + ? where id = ?", quantity, id);
    }
}
