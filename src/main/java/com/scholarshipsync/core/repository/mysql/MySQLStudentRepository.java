package com.scholarshipsync.core.repository.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import com.scholarshipsync.common.exception.DatabaseException;
import com.scholarshipsync.core.model.domain.Student;
import com.scholarshipsync.core.repository.interfaces.StudentRepository;

public class MySQLStudentRepository extends JdbcRepositorySupport implements StudentRepository {
    @Override public Student findByRegistrationNumber(String id) {
        String sql="SELECT u.user_id,u.full_name,u.email,s.academic_program,s.current_cgpa,s.family_income,s.scholarship_status FROM users u JOIN students s ON s.user_id=u.user_id WHERE u.user_id=? AND u.is_active=1";
        try(Connection c=openConnection();PreparedStatement p=c.prepareStatement(sql)){p.setString(1,id);try(ResultSet r=p.executeQuery()){if(!r.next())return null;return new Student(r.getString("user_id"),r.getString("full_name"),r.getString("email"),r.getString("academic_program"),r.getDouble("current_cgpa"),r.getDouble("family_income"),r.getString("scholarship_status"));}}
        catch(SQLException e){throw new DatabaseException("Could not retrieve student profile.",e);}
    }
}
