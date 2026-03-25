package edu.hm.hafner.dashboard.usecase;

import edu.hm.hafner.analysis.Report;
import edu.hm.hafner.dashboard.persistence.EntityService;
import edu.hm.hafner.dashboard.util.InputStreamSourceReaderFactory;
import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.FileUrlResource;
import org.springframework.stereotype.Component;

/**
 * Populates the database with test data.
 */
@Component
@Profile("!docker")
public class IssuesTestData {
    private static final String TEST_PMD_FILE = "/test/pmd.xml";

    private final EntityService entityService;
    private final IssuesService issuesService;
    private final LoggingService logger;

    /**
     * Creates a new instance of {@link IssuesTestData}.
     *
     * @param entityService the entity service to use to store the issues
     * @param issuesService service to access the service layer
     * @param logger the logger to use for logging messages
     */
    public IssuesTestData(
            final EntityService entityService, final IssuesService issuesService, final LoggingService logger) {
        this.entityService = entityService;
        this.issuesService = issuesService;
        this.logger = logger;
    }

    /**
     * Initially populates the database with issues from a fake PMD file. This method is called after the bean has been
     * constructed. This test data is used to demonstrate the functionality of the dashboard without uploading a real
     * report.
     */
    @PostConstruct
    public void storeTestData() {
        var report = createTestData();
        entityService.insert(report);
        logger.logInfo("Created a test report with PMD warnings");
    }

    /**
     * Creates a set of issues. Reads the issues from a predefined PMD file.
     *
     * @return the issues
     */
    public Report createTestData() {
        return createTestData(TEST_PMD_FILE);
    }

    /**
     * Creates a set of issues. Reads the issues from the specified PMD file.
     *
     * @param reportFileName file name of the PMD report
     * @return the issues
     */
    public Report createTestData(final String reportFileName) {
        return issuesService.parse(
                "pmd",
                "Initial-Test-Report",
                new InputStreamSourceReaderFactory(
                        getTestReport(reportFileName), "Initial-Test-Report", StandardCharsets.UTF_8));
    }

    private FileUrlResource getTestReport(final String fileName) {
        return new FileUrlResource(Objects.requireNonNull(IssuesTestData.class.getResource(fileName)));
    }
}
