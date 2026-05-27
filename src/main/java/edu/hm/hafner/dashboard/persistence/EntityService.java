package edu.hm.hafner.dashboard.persistence;

import edu.hm.hafner.analysis.Issue;
import edu.hm.hafner.analysis.Report;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Service to interact with a database to store and load {@link Issue} and {@link Report} objects.
 *
 * @author Michael Schmid
 */
public interface EntityService {
    /**
     * Inserts an {@link Issue} object into the database. Returns a new copy of the object with the values from the
     * database.
     *
     * @param issue
     *         the issue to insert into the database
     *
     * @return new instance of the issue with the values of the database
     */
    Issue insert(Issue issue);

    /**
     * Inserts a {@link Report} object into the database. Returns a new copy of the object with the values from the
     * database.
     *
     * @param report
     *         the report to insert into the database
     *
     * @return new instance of the report with the values of the database
     */
    Report insert(Report report);

    /**
     * Selects all issues that are stored in the database.
     *
     * @return all issues in the database
     */
    Set<Issue> selectAllIssues();

    /**
     * Selects a single issue identified by the ID.
     *
     * @param id
     *         the ID of the desired issue
     *
     * @return the selected issue if it is present in the database, otherwise an empty optional
     */
    Optional<Issue> selectIssue(int id);

    /**
     * Selects all reports that are stored in the database.
     *
     * @return all reports in the database
     */
    Set<Report> selectAllReports();

    /**
     * Selects a single report identified by the ID.
     *
     * @param id
     *         the ID of the desired report
     *
     * @return the selected report if it is present in the database, otherwise an empty optional
     */
    Optional<Report> selectReport(int id);

    /**
     * Selects a report for the specified tool ID and report file.
     *
     * @param toolId
     *         ID of the static analysis tool
     * @param originReportFile
     *         ID of the report
     *
     * @return the selected report if it is present in the database, otherwise an empty optional
     */
    Optional<Report> selectReportByToolIdAndOriginReportFile(String toolId, String originReportFile);

    /**
     * Returns the references of all persisted reports.
     *
     * @return the references
     */
    Set<String> findAllReferences();

    /**
     * Deletes all reports from the database.
     */
    void deleteAllReports();

    /**
     * Deletes all issues from the database.
     */
    void deleteAllIssues();

    /**
     * Selects issues from the database filtered by a specific property.
     *
     * @param toolId the tool ID
     * @param originFileName the origin file name
     * @param property the property to filter by
     * @param value the value to filter for
     * @return a list of mapped domain issues
     */
    List<Issue> selectIssuesByProperty(String toolId, String originFileName, String property, String value);
}
