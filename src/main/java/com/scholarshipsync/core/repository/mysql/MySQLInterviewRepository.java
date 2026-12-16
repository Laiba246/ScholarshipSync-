package com.scholarshipsync.core.repository.mysql;

import com.scholarshipsync.common.exception.DatabaseException;
import com.scholarshipsync.core.repository.interfaces.InterviewRepository;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
public class MySQLInterviewRepository extends JdbcRepositorySupport implements InterviewRepository {
    @Override public void saveForApplication(String applicationId,String date,String time,String mode,String venue) {
        String sql="INSERT INTO interviews(application_id,interview_date,interview_time,interview_mode,venue) VALUES(?,?,?,?,?) ON DUPLICATE KEY UPDATE interview_date=VALUES(interview_date),interview_time=VALUES(interview_time),interview_mode=VALUES(interview_mode),venue=VALUES(venue)";
        try(Connection c=openConnection();PreparedStatement p=c.prepareStatement(sql)){p.setString(1,applicationId);p.setDate(2,Date.valueOf(LocalDate.parse(date)));p.setTime(3,java.sql.Time.valueOf(time.length()==5?time+":00":time));p.setString(4,mode);p.setString(5,venue);p.executeUpdate();}
        catch(SQLException|RuntimeException e){throw new DatabaseException("Could not save interview details.",e);}
    }
}
