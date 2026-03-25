package edu.hm.hafner.dashboard;

import edu.umd.cs.findbugs.annotations.NonNull;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * Entry point for the Spring Boot Application.
 *
 * @author Ullrich Hafner
 */
@SpringBootApplication
public class AnalysisDashboard extends SpringBootServletInitializer {
    /**
     * Starts the application.
     *
     * @param args
     *         optional commandline arguments
     */
    public static void main(final String... args) {
        SpringApplication.run(AnalysisDashboard.class, args);
    }

    @Override
    @NonNull
    protected SpringApplicationBuilder configure(final SpringApplicationBuilder builder) {
        return builder.sources(AnalysisDashboard.class);
    }
}
