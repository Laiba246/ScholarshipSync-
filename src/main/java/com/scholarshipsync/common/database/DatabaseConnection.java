package com.scholarshipsync.common.database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Creates JDBC connections from the developer-local database.properties file. */
public final class DatabaseConnection {
    private static final String CONFIG_FILE = "/database.properties";
    private DatabaseConnection() { }

    public static Connection getConnection() throws SQLException {
        Properties properties = new Properties();
        try (InputStream input = DatabaseConnection.class.getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                throw new SQLException("database.properties was not found. Copy database.properties.example and configure it.");
            }
            properties.load(input);
        } catch (IOException e) {
            throw new SQLException("Could not read database configuration.", e);
        }
        String url = properties.getProperty("db.url");
        String username = properties.getProperty("db.username");
        String password = properties.getProperty("db.password", "");
        if (url == null || username == null) {
            throw new SQLException("Database URL or username is missing from database.properties.");
        }
        return DriverManager.getConnection(url, username, password);
    }
}
