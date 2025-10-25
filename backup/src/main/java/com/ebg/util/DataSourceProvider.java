package com.ebg.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;

/**
 * Provides a singleton HikariCP DataSource configured from application.properties.
 */
public final class DataSourceProvider {
    private static volatile HikariDataSource dataSource;

    private DataSourceProvider() { }

    public static DataSource get() {
        if (dataSource == null) {
            synchronized (DataSourceProvider.class) {
                if (dataSource == null) {
                    dataSource = create();
                }
            }
        }
        return dataSource;
    }
    
    public static void reset() {
        synchronized (DataSourceProvider.class) {
            if (dataSource != null && !dataSource.isClosed()) {
                dataSource.close();
                dataSource = null;
            }
        }
    }

    private static HikariDataSource create() {
        HikariConfig cfg = new HikariConfig();
        String url = Config.get("db.url");
        String user = Config.get("db.user");
        String pass = Config.get("db.pass");
        
        System.out.println("Creating DataSource with:");
        System.out.println("URL: " + url);
        System.out.println("User: " + user);
        System.out.println("Password: " + (pass != null ? "***" : "null"));
        
        cfg.setJdbcUrl(url);
        cfg.setUsername(user);
        cfg.setPassword(pass);
        cfg.setMaximumPoolSize(3);
        cfg.setMinimumIdle(1);
        cfg.setPoolName("EBG-HikariPool");
        cfg.setConnectionTimeout(10000); // 10 seconds
        cfg.setIdleTimeout(300000); // 5 minutes
        cfg.setMaxLifetime(600000); // 10 minutes
        cfg.addDataSourceProperty("cachePrepStmts", "true");
        cfg.addDataSourceProperty("prepStmtCacheSize", "250");
        cfg.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
        cfg.addDataSourceProperty("useSSL", "false");
        cfg.addDataSourceProperty("allowPublicKeyRetrieval", "true");
        cfg.addDataSourceProperty("serverTimezone", "UTC");
        cfg.addDataSourceProperty("autoReconnect", "true");
        cfg.addDataSourceProperty("maxReconnects", "3");
        // Do not fail fast on app startup if DB is unreachable; delay until first query
        cfg.setInitializationFailTimeout(-1);
        return new HikariDataSource(cfg);
    }

    public static void close() {
        HikariDataSource ds = dataSource;
        if (ds != null) {
            ds.close();
            dataSource = null;
        }
    }
}


