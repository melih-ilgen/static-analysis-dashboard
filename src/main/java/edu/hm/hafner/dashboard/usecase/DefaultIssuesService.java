package edu.hm.hafner.dashboard.usecase;

import edu.hm.hafner.analysis.Issue;
import edu.hm.hafner.analysis.Report;
import edu.hm.hafner.analysis.registry.ParserDescriptor;
import edu.hm.hafner.analysis.registry.ParserRegistry;
import edu.hm.hafner.dashboard.persistence.EntityService;
import edu.hm.hafner.dashboard.util.InputStreamSourceReaderFactory;
import edu.hm.hafner.util.VisibleForTesting;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.Function;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Provides services for {@link Report} and {@link Issue} instances.
 *
 * @author Ullrich Hafner
 */
@Service
class DefaultIssuesService implements IssuesService {
    private static final ParserRegistry PARSER_REGISTRY = new ParserRegistry();

    private final EntityService entityService;

    /**
     * Creates a new instance of {@link DefaultIssuesService}.
     *
     * @param entityService
     * service to access the DB layer
     */
    @Autowired
    DefaultIssuesService(final EntityService entityService) {
        this.entityService = entityService;
    }

    @Override
    public BarChartModel createDistributionByCategory(final String toolId, final String originFileName) {
        return getPropertyDistribution(toolId, originFileName, Issue::getCategory);
    }

    @Override
    public BarChartModel createDistributionBySeverity(final String toolId, final String originFileName) {
        return getPropertyDistribution(
                toolId, originFileName, issue -> issue.getSeverity().toString());
    }

    @Override
    public BarChartModel createDistributionByFileName(final String toolId, final String originFileName) {
        return getPropertyDistribution(toolId, originFileName, Issue::getFileName);
    }

    @Override
    public BarChartModel createDistributionByType(final String toolId, final String originFileName) {
        return getPropertyDistribution(toolId, originFileName, Issue::getType);
    }

    @VisibleForTesting
    BarChartModel getPropertyDistribution(
            final String toolId, final String originFileName, final Function<Issue, String> propertiesMapper) {
        var issues = entityService.selectReportByToolIdAndOriginReportFile(toolId, originFileName);
        if (issues.isPresent()) {
            var counts = issues.get().getPropertyCount(propertiesMapper);

            return new BarChartModel(counts);
        }
        throw new NoSuchElementException("No report with origin %s and filename %s".formatted(originFileName, toolId));
    }

    @Override
    public List<ParserDescriptor> findAllTools() {
        return PARSER_REGISTRY.getAllDescriptors();
    }

    @Override
    public Report parse(final String tool, final String reference, final InputStreamSourceReaderFactory readerFactory) {
        var descriptor = PARSER_REGISTRY.get(tool);
        var parser = descriptor.createParser();
        var report = parser.parse(readerFactory);
        report.setReference(reference);
        return report;
    }

    @Override
    public ReportTable createReportStatistics() {
        var reports = entityService.selectAllReports();
        var statistics = new ReportTable();
        for (Report report : reports) {
            statistics.add(report);
        }
        return statistics;
    }

    @Override
    public void save(final Report report) {
        entityService.insert(report);
    }

    /**
     * Creates a new {@link IssuesTable} that contains the issues of a report filtered by a specific property and value.
     * The filtering is performed directly in the database.
     *
     * @param toolId         the ID of the static analysis tool
     * @param originFileName the reference of the report
     * @param property       the property to filter by (e.g., category, severity, type)
     * @param value          the value of the property
     * @return the prepared table model
     */
    @Override
    public IssuesTable createIssuesTable(
            final String toolId, final String originFileName, final String property, final String value) {
        List<Issue> filteredIssues = entityService.selectIssuesByProperty(toolId, originFileName, property, value);

        IssuesTable table = new IssuesTable();
        for (Issue issue : filteredIssues) {
            table.add(issue);
        }
        return table;
    }
}
