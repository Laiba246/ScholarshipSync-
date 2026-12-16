
package com.scholarshipsync.app;

import com.scholarshipsync.common.database.DatabaseConnection;
import java.sql.Connection;
import java.sql.SQLException;

public class DatabaseConnectionTest {

    public static void main(String[] args) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            System.out.println("SUCCESS: Connected to MySQL!");
            System.out.println("Database: " + connection.getCatalog());

        } catch (SQLException e) {
            System.out.println("FAILED: Database connection error.");
            e.printStackTrace();
        }
    }
}


