package edu.hm.hafner.dashboard.usecase;

import edu.hm.hafner.analysis.Issue;
import edu.hm.hafner.analysis.ParsingCanceledException;
import edu.hm.hafner.analysis.ParsingException;
import edu.hm.hafner.analysis.Report;
import edu.hm.hafner.analysis.registry.ParserDescriptor;
import edu.hm.hafner.dashboard.util.InputStreamSourceReaderFactory;
import java.util.List;

/**
 * Provides services for {@link Report} and {@link Issue} instances.
 *
 * @author Ullrich Hafner
 */
public interface IssuesService {
    /**
     * Returns the number of issues per category.
     *
     * @param toolId
     *         the origin of the issues instance to show the details for
     * @param originFileName
     *         the reference of the issues instance to show the details for
     *
     * @return number of issues per category
     */
    BarChartModel createDistributionByCategory(String toolId, String originFileName);

    /**
     * Returns the number of issues per severity (Kritikalität).
     *
     * @param toolId
     * the origin of the issues instance to show the details for
     * @param originFileName
     * the reference of the issues instance to show the details for
     *
     * @return number of issues per severity
     */
    BarChartModel createDistributionBySeverity(String toolId, String originFileName);

    /**
     * Returns the number of issues per file name.
     *
     * @param toolId
     * the origin of the issues instance to show the details for
     * @param originFileName
     * the reference of the issues instance to show the details for
     *
     * @return number of issues per file
     */
    BarChartModel createDistributionByFileName(String toolId, String originFileName);

    /**
     * Returns the number of issues per type.
     *
     * @param toolId
     * the origin of the issues instance to show the details for
     * @param originFileName
     * the reference of the issues instance to show the details for
     *
     * @return number of issues per type
     */
    BarChartModel createDistributionByType(String toolId, String originFileName);

    /**
     * Returns the available static analysis tools.
     *
     * @return all tools
     */
    List<ParserDescriptor> findAllTools();

    /**
     * Parses the specified file with the parser with the given ID.
     *
     * @param tool
     *         ID of the static analysis tool
     * @param reference
     *         a reference to the report, e.g., a URL of the build, a file name, etc.
     * @param readerFactory
     *         the reader factory to read the issues from
     *
     * @return a report with the issues of the specified file
     * @throws ParsingException
     *         Signals that during parsing a non-recoverable error has been occurred
     * @throws ParsingCanceledException
     *         Signals that the user has aborted the parsing
     */
    Report parse(String tool, String reference, InputStreamSourceReaderFactory readerFactory);

    /**
     * Creates a table with the statistics of all reports. Each row shows the statistics of one uploaded report.
     *
     * @return a statistics table
     */
    ReportTable createReportStatistics();

    /**
     * Saves the {@link Report} in the database.
     *
     * @param report
     *         the report to save in the database
     */
    void save(Report report);

    /**
     * Creates a new {@link IssuesTable} that contains the issues of a report filtered by a specific property and value.
     * The filtering is performed directly in the database.
     *
     * @param toolId
     * the ID of the static analysis tool
     * @param originFileName
     * the reference of the report
     * @param property
     * the property to filter by (e.g., category, severity, type)
     * @param value
     * the value of the property
     * @return the prepared table model
     */
    IssuesTable createIssuesTable(String toolId, String originFileName, String property, String value);
}
