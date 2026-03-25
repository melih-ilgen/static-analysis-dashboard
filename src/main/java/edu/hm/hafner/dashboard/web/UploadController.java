package edu.hm.hafner.dashboard.web;

import edu.hm.hafner.analysis.ParsingException;
import edu.hm.hafner.analysis.Report;
import edu.hm.hafner.dashboard.usecase.IssuesService;
import edu.hm.hafner.dashboard.usecase.LoggingService;
import edu.hm.hafner.dashboard.util.InputStreamSourceReaderFactory;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

/**
 * Uploads new issues reports.
 *
 * @author Ullrich Hafner
 */
@Controller
@SuppressFBWarnings(value = "SPRING_ENDPOINT", justification = "is intentional")
public class UploadController {
    private final IssuesService issuesService;
    private final LoggingService logger;

    /**
     * Creates a new instance of {@link UploadController}.
     *
     * @param issuesService
     *         service to access the service layer
     * @param logger
     *        logger service to use
     */
    public UploadController(final IssuesService issuesService, final LoggingService logger) {
        this.issuesService = issuesService;
        this.logger = logger;
    }

    /**
     * Uploads a static analysis report via curl or a web form.
     *
     * <p>
     * Example:
     * </p>
     * <pre>
     *     curl -F "file=@checkstyle-result.xml" -F"tool=checkstyle" http://localhost:8080/upload
     * </pre>
     *
     * @param file
     *         the analysis report
     * @param tool
     *         the ID of the static analysis tool
     * @param reference
     *         an optional reference to the report, e.g., a URL of the build, etc.
     *         If left empty, then the filename will be used as reference.
     * @param model
     *         the UI model will be filled with {@code tool} and {@code  reference}
     *
     * @return name of the details view
     */
    @PostMapping(path = "/upload", produces = MediaType.TEXT_HTML_VALUE)
    String upload(
            @RequestParam final MultipartFile file,
            @RequestParam final String tool,
            @RequestParam final String reference,
            final Model model) {
        var actualReference = getReference(file, reference);
        try {
            var report = parseAndSaveReport(file, tool, reference, actualReference);

            model.addAttribute("tool", report.getId());
            model.addAttribute("reference", report.getOriginReportFile());

            logger.logInfo("Uploading report '%s' with %d issues", actualReference, report.getSize());

            return "details"; // show the details for the uploaded report
        } catch (ParsingException exception) {
            logger.logError("Error while uploading report '%s'", actualReference);
            if (exception.getCause() != null) {
                var message = exception.getCause().getMessage();
                if (StringUtils.isNotBlank(message)) {
                    logger.logError("%s", message);
                }
            }

            return "info"; // show the info with all error messages
        }
    }

    private Report parseAndSaveReport(
            final MultipartFile file, final String tool, final String reference, final String actualReference) {
        var report = issuesService.parse(tool, actualReference, createReaderFactory(file, reference));
        issuesService.save(report);
        return report;
    }

    private String getReference(final MultipartFile file, final String reference) {
        return StringUtils.defaultIfBlank(reference, file.getOriginalFilename());
    }

    private InputStreamSourceReaderFactory createReaderFactory(final MultipartFile file, final String reference) {
        return new InputStreamSourceReaderFactory(
                file, StringUtils.defaultIfBlank(reference, file.getOriginalFilename()));
    }
}
