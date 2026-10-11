package vn.doan.repository;



import java.util.List;
import java.util.Map;
import java.util.Optional;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;


import vn.doan.domain.Package;


@SuppressWarnings("null")
@Repository 
public class PackageRepository {
    @Autowired 
    private JdbcTemplate jdbc;
    private final RowMapper<Package> packageRP = (rs,rowNum) -> new Package(
        rs.getString("id"), 
        rs.getString("name"), 
        rs.getString("description"), 
        rs.getLong("durationInDays"), 
        rs.getLong("price"),
        rs.getBoolean("status")
    );

    public Optional<Package> findById(String id) {
        String sql = "Select * from package where id = ?";
        try {
            Package pac = jdbc.queryForObject(sql, packageRP,id);
            return Optional.ofNullable(pac);
        }
        catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public List<Package> findAll() {
        String sql = "Select * from package";
        return jdbc.query(sql,packageRP);
    }

    public List<Package> findAllActivePackages() {
        String sql = "select * from package where status = 1";
        return jdbc.query(sql,packageRP);
    }

    public List<Package> findByStatus(boolean status) {
        String sql = "Select * from package where status = ?";
        return jdbc.query(sql,packageRP,status);
    }

    public List<Package> findByDurationRange(long min, long max) {
        String sql = "Select * from package where durationInDays between ? and ? ";
        return jdbc.query(sql,packageRP,min,max);
    }

    public int save(Package p) {
        String sql = "Insert into package (id,name,description,durationInDays,price,status) values(?,?,?,?,?,?)";
        return jdbc.update(sql,p.getId(),p.getName(),p.getDescription(),p.getDurationInDays(),p.getPrice(),p.isStatus());
    }
    
    public int update(Package p) {
        String sql = "Update package set name = ? ,description = ? ,durationInDays = ? ,price = ? ,status = ? where id = ?";
        return jdbc.update(sql,p.getName(),p.getDescription(),p.getDurationInDays(),p.getPrice(),p.isStatus(),p.getId());
    }

    public int delete(String id) {
        String sql = "delete from package where id = ?";
        return jdbc.update(sql,id);
    }

    // Function lay thong tin package tu Datebase
    public Map<String,Object> getPackageInfo(String packageId) {
        String sql = "SELECT id, name, price, durationInDays FROM packages WHERE id = ?";
        return jdbc.queryForMap(sql, packageId);
    }

    public int getDurationInDaysFromPackage(String packageId){
        String sql = "SELECT durationInDays FROM package WHERE id = ?";
        return jdbc.queryForObject(sql, Integer.class, packageId);
    }

    

    
}
