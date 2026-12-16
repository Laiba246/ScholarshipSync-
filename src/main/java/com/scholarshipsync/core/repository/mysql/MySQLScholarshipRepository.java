package com.scholarshipsync.core.repository.mysql;

import com.scholarshipsync.core.model.domain.Scholarship;
import com.scholarshipsync.core.repository.interfaces.ScholarshipRepository;
import java.sql.*; import java.util.*; 
public class MySQLScholarshipRepository extends JdbcRepositorySupport implements ScholarshipRepository {
    @Override public List<Scholarship> findAll() { List<Scholarship> rows=new ArrayList<>(); String q="SELECT scholarship_id,title,description,category,academic_program,amount,seats,application_deadline FROM scholarships ORDER BY scholarship_id";
        try(Connection c=openConnection(); PreparedStatement p=c.prepareStatement(q); ResultSet r=p.executeQuery()) { while(r.next()) rows.add(map(r)); return rows; }
        catch(SQLException e){throw new com.scholarshipsync.common.exception.DatabaseException("Could not retrieve scholarships.",e);} }
    @Override public Scholarship findById(String id) { String q="SELECT scholarship_id,title,description,category,academic_program,amount,seats,application_deadline FROM scholarships WHERE scholarship_id=?";
        try(Connection c=openConnection(); PreparedStatement p=c.prepareStatement(q)){p.setString(1,id);try(ResultSet r=p.executeQuery()){return r.next()?map(r):null;}}
        catch(SQLException e){throw new com.scholarshipsync.common.exception.DatabaseException("Could not retrieve scholarship.",e);} }
    private Scholarship map(ResultSet r)throws SQLException { Scholarship s=new Scholarship(); s.setId(r.getString("scholarship_id"));s.setTitle(r.getString("title"));s.setDescription(r.getString("description"));s.setCategory(r.getString("category"));s.setProgram(r.getString("academic_program"));s.setAmount(r.getDouble("amount"));s.setSeats(r.getInt("seats"));java.sql.Date d=r.getDate("application_deadline");if(d!=null)s.setDeadline(d.toLocalDate());return s; }
    @Override public void save(Scholarship s) { String q="INSERT INTO scholarships(scholarship_id,title,description,category,academic_program,amount,seats,application_deadline) VALUES(?,?,?,?,?,?,?,?) ON DUPLICATE KEY UPDATE title=VALUES(title),description=VALUES(description),category=VALUES(category),academic_program=VALUES(academic_program),amount=VALUES(amount),seats=VALUES(seats),application_deadline=VALUES(application_deadline)";
        try(Connection c=openConnection();PreparedStatement p=c.prepareStatement(q)){p.setString(1,s.getId());p.setString(2,s.getTitle());p.setString(3,s.getDescription());p.setString(4,s.getCategory());p.setString(5,s.getProgram());p.setDouble(6,s.getAmount());p.setInt(7,s.getSeats());if(s.getDeadline()==null)p.setNull(8,Types.DATE);else p.setDate(8,java.sql.Date.valueOf(s.getDeadline()));p.executeUpdate();}
        catch(SQLException e){throw new com.scholarshipsync.common.exception.DatabaseException("Could not save scholarship.",e);} }
    @Override public void delete(String id){try(Connection c=openConnection();PreparedStatement p=c.prepareStatement("DELETE FROM scholarships WHERE scholarship_id=?")){p.setString(1,id);p.executeUpdate();}catch(SQLException e){throw new com.scholarshipsync.common.exception.DatabaseException("Could not delete scholarship.",e);}}
    @Override public boolean existsByTitle(String title,String exceptId){String q="SELECT 1 FROM scholarships WHERE LOWER(title)=LOWER(?) AND (? IS NULL OR scholarship_id<>?) LIMIT 1";try(Connection c=openConnection();PreparedStatement p=c.prepareStatement(q)){p.setString(1,title);p.setString(2,exceptId);p.setString(3,exceptId);try(ResultSet r=p.executeQuery()){return r.next();}}catch(SQLException e){throw new com.scholarshipsync.common.exception.DatabaseException("Could not check scholarship title.",e);}}
}
