package edu.hm.hafner.dashboard.web;

import edu.hm.hafner.analysis.registry.ParserDescriptor;
import edu.hm.hafner.dashboard.usecase.IssuesService;
import edu.hm.hafner.util.SuppressMutation;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.Comparator;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Entry point for all direct web requests. Refer to {@link IssuesDetailController} in order to see the Ajax entry
 * points.
 *
 * @author Ullrich Hafner
 */
@Controller
@SuppressFBWarnings(value = "SPRING_ENDPOINT", justification = "is intentional")
public class AnalysisDashboardController {
    private final IssuesService issuesService;

    /**
     * Creates a new instance of {@link AnalysisDashboardController}.
     *
     * @param issuesService
     *         service to access the service layer
     */
    public AnalysisDashboardController(final IssuesService issuesService) {
        this.issuesService = issuesService;
    }

    /**
     * Returns the main page, served as "index.html".
     *
     * @return the main page
     */
    @GetMapping(value = "/", produces = MediaType.TEXT_HTML_VALUE)
    @SuppressMutation(justification = "too trivial to justify a test")
    String index() {
        return "index";
    }

    /**
     * Shows the details for one static analysis run.
     *
     * @param tool
     *         the tool ID that has been used to create the report
     * @param reference
     *         the reference of the report instance to show the details for
     * @param model
     *         UI model, that will be filled with {@code tool} and {@code  reference}
     *
     * @return the URL for the details page
     */
    @GetMapping(value = "/details", produces = MediaType.TEXT_HTML_VALUE)
    String createDetails(@RequestParam final String tool, @RequestParam final String reference, final Model model) {
        model.addAttribute("tool", tool);
        model.addAttribute("reference", reference);

        return "details";
    }

    /**
     * Shows a table with the uploaded reports.
     *
     * @return the URL for the report statistics page
     */
    @GetMapping(value = "/info", produces = MediaType.TEXT_HTML_VALUE)
    @SuppressMutation(justification = "too trivial to justify a test")
    String createInfoView() {
        return "info";
    }

    /**
     * Shows a table with the uploaded reports.
     *
     * @return the URL for the report statistics page
     */
    @GetMapping(value = "/reports", produces = MediaType.TEXT_HTML_VALUE)
    @SuppressMutation(justification = "too trivial to justify a test")
    String createReports() {
        return "reports";
    }

    /**
     * Shows a form to upload a new report.
     *
     * @param model
     *         UI model, that will be filled with {@code tools}
     *
     * @return the URL for the upload page
     */
    @GetMapping(value = "/upload", produces = MediaType.TEXT_HTML_VALUE)
    String createUpload(final Model model) {
        var allTools = issuesService.findAllTools();
        allTools.sort(Comparator.comparing(ParserDescriptor::getName));
        model.addAttribute("tools", allTools);
        return "upload";
    }

    /**
     * Shows Pictures of the Teammembers and a short description.
     *
     * @return the URL for the Team Page
     */
    @GetMapping(value = "/team", produces = MediaType.TEXT_HTML_VALUE)
    // ! is following needed or usefull
    @SuppressMutation(justification = "too trivial to justify a test")
    String createTeamView() {
        return "team";
    }
}
