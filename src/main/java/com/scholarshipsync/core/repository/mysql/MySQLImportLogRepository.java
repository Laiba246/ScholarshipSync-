package com.scholarshipsync.core.repository.mysql;

import com.scholarshipsync.common.exception.DatabaseException;
import com.scholarshipsync.core.repository.interfaces.ImportLogRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
public class MySQLImportLogRepository extends JdbcRepositorySupport implements ImportLogRepository {
    @Override public void record(String portalName,String importedBy,int received,int added,int updated,int skipped,String status,String message){String sql="INSERT INTO scholarship_import_logs(portal_name,imported_by,total_received,added_count,updated_count,skipped_count,import_status,message) VALUES(?,?,?,?,?,?,?,?)";try(Connection c=openConnection();PreparedStatement p=c.prepareStatement(sql)){p.setString(1,portalName);p.setString(2,importedBy);p.setInt(3,received);p.setInt(4,added);p.setInt(5,updated);p.setInt(6,skipped);p.setString(7,status);p.setString(8,message);p.executeUpdate();}catch(SQLException e){throw new DatabaseException("Could not record scholarship import history.",e);}}
}
