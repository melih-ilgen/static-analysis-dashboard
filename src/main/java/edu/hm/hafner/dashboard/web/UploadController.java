package edu.hm.hafner.dashboard.web;

import edu.hm.hafner.analysis.ParsingException;
import edu.hm.hafner.analysis.Report;
import edu.hm.hafner.dashboard.usecase.IssuesService;
import edu.hm.hafner.dashboard.usecase.LoggingService;
import edu.hm.hafner.dashboard.util.InputStreamSourceReaderFactory;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.Optional;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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
     * service to access the service layer
     * @param logger
     * logger service to use
     */
    public UploadController(final IssuesService issuesService, final LoggingService logger) {
        this.issuesService = issuesService;
        this.logger = logger;
    }

    /**
     * Uploads a static analysis report via curl or a web form.
     *
     * @param file
     * the analysis report
     * @param tool
     * the ID of the static analysis tool
     * @param reference
     * an optional reference to the report
     * @param redirectAttributes
     * attributes to pass data across the redirect
     *
     * @return name of the details view or redirect URL
     */
    @PostMapping(path = "/upload", produces = MediaType.TEXT_HTML_VALUE)
    String upload(
            @RequestParam final MultipartFile file,
            @RequestParam final String tool,
            @RequestParam final String reference,
            final RedirectAttributes redirectAttributes) {
        String actualReference = getReference(file, reference);

        try {
            Report report = processUpload(file, tool, reference, actualReference);

            logger.logInfo("Uploading report '%s' with %d issues", actualReference, report.getSize());

            return String.format(
                    "redirect:/details?tool=%s&reference=%s", report.getId(), report.getOriginReportFile());
        } catch (IllegalArgumentException | ParsingException exception) {
            return handleUploadError(exception, tool, reference, actualReference, redirectAttributes);
        }
    }

    private Report processUpload(
            final MultipartFile file, final String tool, final String reference, final String actualReference) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Bitte wählen Sie eine Datei zum Hochladen aus.");
        }

        Report report = issuesService.parse(tool, actualReference, createReaderFactory(file, reference));
        issuesService.save(report);

        if (report.isEmpty()) {
            throw new IllegalArgumentException(
                    "Die Datei enthält keine Daten. Haben Sie das richtige Tool-Format ausgewählt?");
        }
        return report;
    }

    private String handleUploadError(
            final Exception exception,
            final String tool,
            final String reference,
            final String actualReference,
            final RedirectAttributes redirectAttributes) {
        String message = Optional.ofNullable(ExceptionUtils.getRootCause(exception))
                .map(Throwable::getMessage)
                .orElse(exception.getMessage());

        if (StringUtils.isBlank(message)) {
            message = "Ein unbekannter Fehler ist aufgetreten.";
        }

        logger.logError("Error while uploading report '%s': %s", actualReference, message);

        redirectAttributes.addFlashAttribute("error", message);
        redirectAttributes.addFlashAttribute("reference", reference);
        redirectAttributes.addFlashAttribute("tool", tool);

        return "redirect:/upload";
    }

    private String getReference(final MultipartFile file, final String reference) {
        return StringUtils.defaultIfBlank(reference, file.getOriginalFilename());
    }

    private InputStreamSourceReaderFactory createReaderFactory(final MultipartFile file, final String reference) {
        return new InputStreamSourceReaderFactory(
                file, StringUtils.defaultIfBlank(reference, file.getOriginalFilename()));
    }
}
