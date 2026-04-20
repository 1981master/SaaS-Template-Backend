package com.master.saas.config.DBConfig;

import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

@Component
public class H2Shutdown {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private Environment environment;  // To access the active profiles

    private final Logger logger = LoggerFactory.getLogger(H2Shutdown.class);

    @PreDestroy
    public void shutdown() {
        // Check if the active profile is 'dev'
        String[] activeProfiles = environment.getActiveProfiles();
        boolean isDevProfile = false;

        for (String profile : activeProfiles) {
            if ("dev".equalsIgnoreCase(profile)) {
                isDevProfile = true;
                break;
            }
        }

        // Only shut down H2 gracefully in the 'dev' profile
        if (isDevProfile) {
            try (Connection connection = dataSource.getConnection()) {
                // Ensure to shutdown H2 gracefully
                connection.createStatement().execute("SHUTDOWN");
                logger.info("H2 shutdown cleanly.");
            } catch (SQLException e) {
                e.printStackTrace();
                logger.error("Error during H2 shutdown: " + e.getMessage());
            }
        } else {
            logger.info("Skipping H2 shutdown because the active profile is not 'dev'.");
        }
    }
}