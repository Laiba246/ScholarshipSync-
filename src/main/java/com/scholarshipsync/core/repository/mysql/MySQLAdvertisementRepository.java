package com.scholarshipsync.core.repository.mysql;

import com.scholarshipsync.common.exception.DatabaseException;
import com.scholarshipsync.core.model.domain.Advertisement;
import com.scholarshipsync.core.repository.interfaces.AdvertisementRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
public class MySQLAdvertisementRepository extends JdbcRepositorySupport implements AdvertisementRepository {
    @Override public List<Advertisement> findAll() { return query("SELECT * FROM advertisements ORDER BY created_at DESC", false); }
    @Override public List<Advertisement> findPublished() { return query("SELECT * FROM advertisements WHERE is_published=1 ORDER BY published_at DESC", false); }
    @Override public Advertisement findByScholarshipId(String id) { List<Advertisement> rows=query("SELECT * FROM advertisements WHERE scholarship_id=?", true, id); return rows.isEmpty()?null:rows.get(0); }
    private List<Advertisement> query(String sql, boolean bind, String... args) {
        List<Advertisement> rows=new ArrayList<>();
        try(Connection c=openConnection();PreparedStatement p=c.prepareStatement(sql)) {
            if(bind) p.setString(1,args[0]);
            try(ResultSet r=p.executeQuery()) { while(r.next()) rows.add(new Advertisement(r.getString("advertisement_id"),r.getString("scholarship_id"),r.getString("advertisement_text"),r.getBoolean("is_published"))); }
            return rows;
        } catch(SQLException e) { throw new DatabaseException("Could not retrieve advertisements.",e); }
    }
    @Override public void save(Advertisement ad) {
        String sql="INSERT INTO advertisements(advertisement_id,scholarship_id,advertisement_text,is_published,published_at) VALUES(?,?,?,?,?) ON DUPLICATE KEY UPDATE advertisement_text=VALUES(advertisement_text),is_published=VALUES(is_published),published_at=VALUES(published_at)";
        try(Connection c=openConnection();PreparedStatement p=c.prepareStatement(sql)) {
            p.setString(1,ad.getId());p.setString(2,ad.getScholarshipId());p.setString(3,ad.getText());p.setBoolean(4,ad.isPublished());
            if(ad.isPublished()) p.setTimestamp(5,new Timestamp(System.currentTimeMillis())); else p.setNull(5,java.sql.Types.TIMESTAMP);
            p.executeUpdate();
        } catch(SQLException e) { throw new DatabaseException("Could not save advertisement.",e); }
    }
}
