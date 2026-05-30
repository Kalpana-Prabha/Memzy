package com.memeverse.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConnection {
    static {
        try {
            Class.forName(DatabaseConfig.jdbcDriver());
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private DBConnection() {}

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                DatabaseConfig.jdbcUrl(),
                DatabaseConfig.jdbcUsername(),
                DatabaseConfig.jdbcPassword()
        );
    }
}
