package com.scholarshipsync.core.repository.mysql;

import com.scholarshipsync.common.exception.DatabaseException;
import com.scholarshipsync.core.model.domain.SubmittedDocument;
import com.scholarshipsync.core.repository.interfaces.DocumentRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
public class MySQLDocumentRepository extends JdbcRepositorySupport implements DocumentRepository {
    @Override public List<SubmittedDocument> findByApplicationId(String applicationId) {
        List<SubmittedDocument> docs=new ArrayList<>();
        try(Connection c=openConnection();PreparedStatement p=c.prepareStatement("SELECT document_type,file_name,verification_status FROM submitted_documents WHERE application_id=? ORDER BY document_id")) {
            p.setString(1,applicationId);try(ResultSet r=p.executeQuery()){while(r.next())docs.add(new SubmittedDocument(r.getString("document_type"),r.getString("file_name"),r.getString("verification_status")));}return docs;
        } catch(SQLException e){throw new DatabaseException("Could not retrieve submitted documents.",e);}
    }
    @Override public void saveAll(String applicationId,List<SubmittedDocument> documents) {
        String sql="INSERT INTO submitted_documents(application_id,document_type,file_name,verification_status) VALUES(?,?,?,?) ON DUPLICATE KEY UPDATE file_name=VALUES(file_name),verification_status=VALUES(verification_status)";
        try(Connection c=openConnection();PreparedStatement p=c.prepareStatement(sql)){for(SubmittedDocument d:documents){p.setString(1,applicationId);p.setString(2,d.getType());p.setString(3,d.getFileName());p.setString(4,d.getStatus());p.addBatch();}p.executeBatch();}
        catch(SQLException e){throw new DatabaseException("Could not save submitted documents.",e);}
    }
    @Override public void updateStatus(long documentId,String status){try(Connection c=openConnection();PreparedStatement p=c.prepareStatement("UPDATE submitted_documents SET verification_status=? WHERE document_id=?")){p.setString(1,status);p.setLong(2,documentId);p.executeUpdate();}catch(SQLException e){throw new DatabaseException("Could not update document verification status.",e);}}
}
