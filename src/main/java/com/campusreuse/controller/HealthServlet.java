package com.campusreuse.controller;

import com.campusreuse.config.DatabaseConfig;
import com.campusreuse.util.JsonUtil;
import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Application health and monitoring endpoint (/health).
 * Performs a live JDBC check and exposes safe operational telemetry (zero secrets or PII).
 */
@WebServlet(urlPatterns = {"/health"})
public class HealthServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String, Object> body = new LinkedHashMap<>();
        boolean dbUp = false;
        long dbLatencyMs = -1;

        long t0 = System.nanoTime();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT 1")) {
            ps.executeQuery();
            dbUp = true;
            dbLatencyMs = (System.nanoTime() - t0) / 1_000_000L;
        } catch (Exception ignored) {
            dbUp = false;
        }

        Runtime rt = Runtime.getRuntime();
        long usedMb = (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024);
        long maxMb = rt.maxMemory() / (1024 * 1024);

        body.put("status", dbUp ? "UP" : "DEGRADED");
        body.put("service", "campus-reuse");
        body.put("database", dbUp ? "UP" : "DOWN");
        body.put("dbLatencyMs", dbLatencyMs);
        body.put("uptimeSeconds", ManagementFactory.getRuntimeMXBean().getUptime() / 1000L);
        body.put("heapUsedMb", usedMb);
        body.put("heapMaxMb", maxMb);

        if (DatabaseConfig.getDataSource() instanceof HikariDataSource hds && hds.getHikariPoolMXBean() != null) {
            HikariPoolMXBean mx = hds.getHikariPoolMXBean();
            body.put("poolActiveConnections", mx.getActiveConnections());
            body.put("poolIdleConnections", mx.getIdleConnections());
            body.put("poolTotalConnections", mx.getTotalConnections());
        }

        JsonUtil.writeJson(resp, dbUp ? 200 : 503, body);
    }
}
