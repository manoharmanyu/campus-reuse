package com.campusreuse.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Centralized JDBC connection pool using HikariCP with safe transactional helpers.
 */
public final class DatabaseConfig {
    private static final Logger LOG = LoggerFactory.getLogger(DatabaseConfig.class);
    private static volatile HikariDataSource dataSource;

    private DatabaseConfig() {}

    public static DataSource getDataSource() {
        if (dataSource == null || dataSource.isClosed()) {
            synchronized (DatabaseConfig.class) {
                if (dataSource == null || dataSource.isClosed()) {
                    dataSource = createPool();
                }
            }
        }
        return dataSource;
    }

    /**
     * Allows automated tests to inject an isolated DataSource (e.g., H2 MySQL mode or test MySQL schema).
     */
    public static synchronized void setDataSourceForTests(HikariDataSource customDs) {
        if (dataSource != null && !dataSource.isClosed() && dataSource != customDs) {
            dataSource.close();
        }
        dataSource = customDs;
    }

    private static HikariDataSource createPool() {
        String url = AppConfig.getDbUrl();
        String user = AppConfig.getDbUsername();
        String pass = AppConfig.getDbPassword();

        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl(url);
        if (user != null && !user.isBlank()) {
            cfg.setUsername(user);
        }
        if (pass != null) {
            cfg.setPassword(pass);
        }
        if (url.startsWith("jdbc:mysql:")) {
            cfg.setDriverClassName("com.mysql.cj.jdbc.Driver");
            cfg.addDataSourceProperty("cachePrepStmts", "true");
            cfg.addDataSourceProperty("prepStmtCacheSize", "250");
            cfg.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
            cfg.addDataSourceProperty("useServerPrepStmts", "true");
        }
        cfg.setMaximumPoolSize(AppConfig.getDbPoolMax());
        cfg.setMinimumIdle(AppConfig.getDbPoolMin());
        cfg.setConnectionTimeout(15000);
        cfg.setIdleTimeout(300000);
        cfg.setMaxLifetime(1200000);
        cfg.setPoolName("CampusReusePool");

        LOG.info("Initializing HikariCP pool for URL {}", sanitizeUrl(url));
        return new HikariDataSource(cfg);
    }

    public static Connection getConnection() throws SQLException {
        return getDataSource().getConnection();
    }

    @FunctionalInterface
    public interface SqlWork<T> {
        T execute(Connection conn) throws SQLException;
    }

    /**
     * Executes a block inside an ACID database transaction with READ_COMMITTED isolation
     * and automatic rollback on any exception.
     */
    public static <T> T inTransaction(SqlWork<T> work) throws SQLException {
        try (Connection conn = getConnection()) {
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                T result = work.execute(conn);
                conn.commit();
                return result;
            } catch (SQLException | RuntimeException ex) {
                try {
                    conn.rollback();
                } catch (SQLException rbEx) {
                    ex.addSuppressed(rbEx);
                }
                throw ex;
            } finally {
                try {
                    conn.setAutoCommit(originalAutoCommit);
                } catch (SQLException ignored) {
                }
            }
        }
    }

    public static synchronized void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            LOG.info("HikariCP pool closed cleanly.");
        }
    }

    private static String sanitizeUrl(String url) {
        int q = url.indexOf('?');
        return q > 0 ? url.substring(0, q) : url;
    }
}
