package com.scholarshipsync.common.database;

import java.sql.Connection;
import java.sql.SQLException;

/** Small helper for committing or rolling back a group of JDBC operations. */
public final class TransactionManager {
    private TransactionManager() { }
    public static void rollbackQuietly(Connection connection) {
        if (connection == null) return;
        try { connection.rollback(); } catch (SQLException ignored) { }
    }
}
