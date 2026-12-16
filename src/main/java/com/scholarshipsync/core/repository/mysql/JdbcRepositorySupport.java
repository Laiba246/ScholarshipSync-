package com.scholarshipsync.core.repository.mysql;

import com.scholarshipsync.common.database.DatabaseConnection;
import com.scholarshipsync.common.exception.DatabaseException;
import java.sql.Connection;
import java.sql.SQLException;
/** Shared JDBC connection helper for concrete MySQL repositories. */
abstract class JdbcRepositorySupport {
    protected Connection openConnection() {
        try { return DatabaseConnection.getConnection(); }
        catch (SQLException e) { throw new DatabaseException("Could not connect to the ScholarshipSync database.", e); }
    }
}
