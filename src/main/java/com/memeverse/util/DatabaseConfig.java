package com.memeverse.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class DatabaseConfig {
    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = DatabaseConfig.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException("db.properties not found on classpath");
            }
            PROPS.load(in);
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private DatabaseConfig() {}

    public static String jdbcUrl() { return PROPS.getProperty("jdbc.url"); }
    public static String jdbcUsername() { return PROPS.getProperty("jdbc.username"); }
    public static String jdbcPassword() { return PROPS.getProperty("jdbc.password"); }
    public static String jdbcDriver() { return PROPS.getProperty("jdbc.driver"); }
    public static String uploadBasePath() { return PROPS.getProperty("upload.basePath", "uploads"); }
    public static int sessionMaxInactiveMinutes() {
        return Integer.parseInt(PROPS.getProperty("session.maxInactiveMinutes", "60"));
    }
}
