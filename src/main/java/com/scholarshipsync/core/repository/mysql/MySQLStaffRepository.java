package com.scholarshipsync.core.repository.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import com.scholarshipsync.common.exception.DatabaseException;
import com.scholarshipsync.core.model.domain.Staff;
import com.scholarshipsync.core.model.enums.Role;
import com.scholarshipsync.core.repository.interfaces.StaffRepository;

public class MySQLStaffRepository extends JdbcRepositorySupport implements StaffRepository {
    @Override public Staff findByStaffId(String id) {
        String sql="SELECT u.user_id,u.full_name,u.email,u.role,s.designation FROM users u JOIN staff s ON s.user_id=u.user_id WHERE u.user_id=? AND u.is_active=1";
        try(Connection c=openConnection();PreparedStatement p=c.prepareStatement(sql)){p.setString(1,id);try(ResultSet r=p.executeQuery()){if(!r.next())return null;return new Staff(r.getString("user_id"),r.getString("full_name"),r.getString("email"),Role.valueOf(r.getString("role")),r.getString("designation"));}}
        catch(SQLException e){throw new DatabaseException("Could not retrieve staff profile.",e);}
    }
}
