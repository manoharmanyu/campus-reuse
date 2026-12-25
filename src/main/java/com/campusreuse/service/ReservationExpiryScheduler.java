package com.campusreuse.service;

import com.campusreuse.config.DatabaseConfig;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Lifecycle listener that periodically releases expired reservations according to timeout policy
 * and cleanly closes the HikariCP pool on application shutdown.
 */
@WebListener
public class ReservationExpiryScheduler implements ServletContextListener {
    private static final Logger LOG = LoggerFactory.getLogger(ReservationExpiryScheduler.class);
    private ScheduledExecutorService executor;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        TransactionService txService = new TransactionService();
        executor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "campus-reuse-reservation-sweeper");
            t.setDaemon(true);
            return t;
        });
        executor.scheduleAtFixedRate(() -> {
            try {
                int released = txService.releaseExpiredReservations();
                if (released > 0) {
                    LOG.info("Released {} expired reservation(s) back to AVAILABLE.", released);
                }
            } catch (Exception e) {
                LOG.warn("Reservation expiry sweep encountered an error: {}", e.getMessage());
            }
        }, 1, 5, TimeUnit.MINUTES);
        LOG.info("Campus Reuse ReservationExpiryScheduler initialized.");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (executor != null) {
            executor.shutdownNow();
        }
        DatabaseConfig.shutdown();
    }
}
