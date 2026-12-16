package com.scholarshipsync.core.repository.mysql;

import com.scholarshipsync.common.exception.DatabaseException;
import com.scholarshipsync.core.repository.interfaces.ApprovalRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
public class MySQLApprovalRepository extends JdbcRepositorySupport implements ApprovalRepository {
    @Override public boolean existsForStudent(String studentId){try(Connection c=openConnection();PreparedStatement p=c.prepareStatement("SELECT 1 FROM approved_scholarships WHERE student_id=? LIMIT 1")){p.setString(1,studentId);try(ResultSet r=p.executeQuery()){return r.next();}}catch(SQLException e){throw new DatabaseException("Could not check approved scholarship.",e);}}
    @Override public void save(String applicationId,String studentId,String scholarshipId,String approvedBy){String sql="INSERT INTO approved_scholarships(application_id,student_id,scholarship_id,approval_date,approved_by) VALUES(?,?,?,?,?)";try(Connection c=openConnection();PreparedStatement p=c.prepareStatement(sql)){p.setString(1,applicationId);p.setString(2,studentId);p.setString(3,scholarshipId);p.setDate(4,new Date(System.currentTimeMillis()));p.setString(5,approvedBy);p.executeUpdate();}catch(SQLException e){throw new DatabaseException("Could not record scholarship approval. The student may already have an approved scholarship.",e);}}
}
