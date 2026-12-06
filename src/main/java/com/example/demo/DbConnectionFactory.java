package com.example.demo;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Opens JDBC connections. The URL and credentials come from application.properties,
 * which reads them from environment variables (DB_URL, DB_USER, DB_PASSWORD),
 * so no password is stored in the source code.
 */
@Component
public class DbConnectionFactory {

    private final String url;
    private final String user;
    private final String password;

    public DbConnectionFactory(@Value("${app.db.url}") String url,
                               @Value("${app.db.user}") String user,
                               @Value("${app.db.password}") String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    /** Throws instead of returning null, so callers never get a NullPointerException. */
    public Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
