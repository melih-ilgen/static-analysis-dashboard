package edu.hm.hafner.dashboard.web;

import edu.hm.hafner.analysis.Issue;
import edu.hm.hafner.dashboard.usecase.BarChartModel;
import edu.hm.hafner.dashboard.usecase.IssuesService;
import edu.hm.hafner.dashboard.usecase.IssuesTable;
import edu.hm.hafner.dashboard.usecase.LoggingService;
import edu.hm.hafner.dashboard.usecase.MessagesTable;
import edu.hm.hafner.dashboard.usecase.ReportTable;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * Provides detail information for a specific set of {@link Issue issues}.
 *
 * @author Ullrich Hafner
 */
@Controller
@SuppressFBWarnings(value = "SPRING_ENDPOINT", justification = "is intentional")
public class IssuesDetailController {
    private final IssuesService issuesService;
    private final LoggingService logger;

    /**
     * Creates a new instance of {@link IssuesDetailController}.
     *
     * @param issuesService service to access the service layer
     * @param logger        logger service to use
     */
    public IssuesDetailController(final IssuesService issuesService, final LoggingService logger) {
        this.issuesService = issuesService;
        this.logger = logger;
    }

    /**
     * AJAX entry point: returns a table with statistics of the uploaded reports (as JSON object). The returned JSON
     * object is in the expected format for the {@code data} property of a DataTable.
     *
     * @return issues statistics of all uploaded reports
     */
    @GetMapping(path = "/ajax/reports", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    ResponseEntity<ReportTable> getReports() {
        return ResponseEntity.ok(issuesService.createReportStatistics());
    }

    /**
     * AJAX entry point: returns a table with all info messages. The returned JSON
     * object is in the expected format for the {@code data} property of a DataTable.
     *
     * @return issues statistics of all uploaded reports
     */
    @GetMapping(path = "/ajax/info", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    ResponseEntity<MessagesTable> getInfoMessages() {
        var model = new MessagesTable();

        logger.getInfoMessages().forEach(model::add);

        return ResponseEntity.ok(model);
    }

    /**
     * AJAX entry point: returns a table with all info messages. The returned JSON
     * object is in the expected format for the {@code data} property of a DataTable.
     *
     * @return issues statistics of all uploaded reports
     */
    @GetMapping(path = "/ajax/error", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    ResponseEntity<MessagesTable> getErrorMessages() {
        var model = new MessagesTable();

        logger.getErrorMessages().forEach(model::add);

        return ResponseEntity.ok(model);
    }

    /**
     * AJAX entry point: returns the number of issues per category (as JSON object). The returned JSON object is in the
     * expected format for the {@code data} property of a bar chart.
     *
     * <p>
     * Example:
     * </p>
     * <pre>
     *     { "labels" : ["Design","Documentation","Best Practices","Performance","Code Style","Error Prone"],
     *      "values" : [15,3,20,6,53,12]
     *     }
     * </pre>
     *
     * @param tool      the origin of the issues instance to show the details for
     * @param reference the reference of the issues instance to show the details for
     * @return the number of issues per category
     */
    @GetMapping(path = "/ajax/categories", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    ResponseEntity<BarChartModel> getCategories(@RequestParam final String tool, @RequestParam final String reference) {
        return ResponseEntity.ok(issuesService.createDistributionByCategory(tool, reference));
    }

    /**
     * AJAX entry point: returns the number of issues per severity (as JSON object).
     * The returned JSON object is in the expected format for the {@code data} property of a bar chart.
     *
     * @param tool      the origin of the issues instance to show the details for
     * @param reference the reference of the issues instance to show the details for
     * @return the number of issues per severity
     */
    @GetMapping(path = "/ajax/severity", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    ResponseEntity<BarChartModel> getSeverities(@RequestParam final String tool, @RequestParam final String reference) {
        return ResponseEntity.ok(issuesService.createDistributionBySeverity(tool, reference));
    }

    /**
     * AJAX entry point: returns the number of issues per file name (as JSON object).
     * The returned JSON object is in the expected format for the {@code data} property of a bar chart.
     *
     * @param tool      the origin of the issues instance to show the details for
     * @param reference the reference of the issues instance to show the details for
     * @return the number of issues per file name
     */
    @GetMapping(path = "/ajax/fileName", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    ResponseEntity<BarChartModel> getFileNames(@RequestParam final String tool, @RequestParam final String reference) {
        return ResponseEntity.ok(issuesService.createDistributionByFileName(tool, reference));
    }

    /**
     * AJAX entry point: returns the number of issues per type (as JSON object).
     * The returned JSON object is in the expected format for the {@code data} property of a bar chart.
     *
     * @param tool      the origin of the issues instance to show the details for
     * @param reference the reference of the issues instance to show the details for
     * @return the number of issues per type
     */
    @GetMapping(path = "/ajax/type", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    ResponseEntity<BarChartModel> getTypes(@RequestParam final String tool, @RequestParam final String reference) {
        return ResponseEntity.ok(issuesService.createDistributionByType(tool, reference));
    }

    /**
     * Shows the issues details page for a specific filter.
     *
     * @param tool      the origin of the issues instance
     * @param reference the reference of the issues instance
     * @param property  the property to filter by (e.g., category, type, severity, file)
     * @param value     the value of the property
     * @param model     the model to inject properties for the UI
     * @return the name of the Thymeleaf view
     */
    @GetMapping("/issues")
    public String getIssues(
            @RequestParam("tool") final String tool,
            @RequestParam("reference") final String reference,
            @RequestParam("property") final String property,
            @RequestParam("value") final String value,
            final Model model) {
        model.addAttribute("tool", tool);
        model.addAttribute("reference", reference);

        String filterName = "Unknown";
        if (!property.isEmpty()) {
            filterName = property.substring(0, 1).toUpperCase(java.util.Locale.ENGLISH) + property.substring(1);
        }

        model.addAttribute("filterName", filterName);
        model.addAttribute("filterValue", value);

        model.addAttribute("property", property);

        return "issues";
    }

    /**
     * Shows a page that displays all issues stored in the database.
     *
     * @param model the model to inject properties for the UI
     * @return the name of the Thymeleaf view
     */
    @GetMapping("/allIssues")
    public String getAllIssues(final Model model) {
        model.addAttribute("tool", "");
        model.addAttribute("reference", "");
        model.addAttribute("filterName", "Database");
        model.addAttribute("filterValue", "All Issues");
        return "all-issues";
    }

    /**
     * AJAX entry point: returns a table with filtered issues.
     *
     * @param tool      the origin of the issues instance
     * @param reference the reference of the issues instance
     * @param property  the property to filter by (e.g., category, type)
     * @param value     the value to filter for
     * @return filtered issues table
     */
    @GetMapping(path = "/ajax/issues", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    ResponseEntity<IssuesTable> getIssuesData(
            @RequestParam("tool") final String tool,
            @RequestParam("reference") final String reference,
            @RequestParam("property") final String property,
            @RequestParam("value") final String value) {
        return ResponseEntity.ok(issuesService.createIssuesTable(tool, reference, property, value));
    }

    /**
     * AJAX entry point: returns a table with all issues stored in the database.
     *
     * @return all issues table
     */
    @GetMapping(path = "/ajax/allIssues", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    ResponseEntity<IssuesTable> getAllIssuesData() {
        return ResponseEntity.ok(issuesService.createIssuesTable("", "", "all", ""));
    }
}
