package ems;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DB {
    private static final String URL  = env("DB_URL", "jdbc:mysql://127.0.0.1:3306/ems");
    private static final String USER = env("DB_USER", "ems_app");

    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return (value == null || value.isBlank()) ? fallback : value;
    }

    public static Connection connect() throws SQLException {
        String pass = System.getenv("DB_PASS");
        if (pass == null || pass.isEmpty()) {
            throw new SQLException("DB_PASS is not set. Run: export DB_PASS=your_password");
        }
        return DriverManager.getConnection(URL, USER, pass);
    }
}