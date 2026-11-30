package ems;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DB {
    private static final String URL  = "jdbc:mysql://127.0.0.1:3306/ems";
    private static final String USER = "ems_app";
    private static final String PASS = "ems_pass123";

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}