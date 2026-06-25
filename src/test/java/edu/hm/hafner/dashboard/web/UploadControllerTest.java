package edu.hm.hafner.dashboard.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import edu.hm.hafner.analysis.ParsingException;
import edu.hm.hafner.analysis.Report;
import edu.hm.hafner.dashboard.usecase.IssuesService;
import edu.hm.hafner.dashboard.usecase.LoggingService;
import edu.hm.hafner.dashboard.util.InputStreamSourceReaderFactory;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Unit tests for {@link UploadController}.
 */
class UploadControllerTest {
    /**
     * Verifies successful upload processing and redirection.
     */
    @Test
    @DisplayName("Should process successful upload and redirect to details")
    void shouldUploadReportAndRedirectToDetails() {
        // Given
        var issuesService = mock(IssuesService.class);
        var logger = mock(LoggingService.class);
        var redirectAttributes = mock(RedirectAttributes.class);

        var report = new Report("checkstyle-id", "file", "ref-file");
        try (var issueBuilder = new edu.hm.hafner.analysis.IssueBuilder()) {
            report.add(issueBuilder.build());
        }

        when(issuesService.parse(eq("tool"), anyString(), any(InputStreamSourceReaderFactory.class)))
                .thenReturn(report);

        var controller = new UploadController(issuesService, logger);
        var file =
                new MockMultipartFile("file", "filename.xml", "text/xml", "content".getBytes(StandardCharsets.UTF_8));

        // When
        var url = controller.upload(file, "tool", "reference", redirectAttributes);

        // Then
        assertThat(url).isEqualTo("redirect:/details?tool=checkstyle-id&reference=ref-file");
        verify(issuesService).save(report);
        verify(logger).logInfo(anyString(), anyString(), eq(1));
    }

    /**
     * Verifies that the original filename is used if no reference is provided.
     */
    @Test
    @DisplayName("Should fallback to filename if reference is blank")
    void shouldFallbackToFilenameIfReferenceIsBlank() {
        // Given
        var issuesService = mock(IssuesService.class);
        var logger = mock(LoggingService.class);
        var redirectAttributes = mock(RedirectAttributes.class);

        var report = new Report("tool", "file", "filename.xml");
        try (var issueBuilder = new edu.hm.hafner.analysis.IssueBuilder()) {
            report.add(issueBuilder.build());
        }

        when(issuesService.parse(eq("tool"), eq("filename.xml"), any(InputStreamSourceReaderFactory.class)))
                .thenReturn(report);

        var controller = new UploadController(issuesService, logger);
        var file =
                new MockMultipartFile("file", "filename.xml", "text/xml", "content".getBytes(StandardCharsets.UTF_8));

        // When (passing a blank reference)
        controller.upload(file, "tool", "   ", redirectAttributes);

        // Then
        verify(issuesService).parse(eq("tool"), eq("filename.xml"), any(InputStreamSourceReaderFactory.class));
    }

    /**
     * Verifies error handling for empty file uploads.
     */
    @Test
    @DisplayName("Should reject empty file and redirect back to upload")
    void shouldRejectEmptyFile() {
        // Given
        var issuesService = mock(IssuesService.class);
        var logger = mock(LoggingService.class);
        var redirectAttributes = mock(RedirectAttributes.class);

        var controller = new UploadController(issuesService, logger);
        // File without content (0 bytes)
        var emptyFile = new MockMultipartFile("file", "empty.xml", "text/xml", new byte[0]);

        // When
        var url = controller.upload(emptyFile, "tool", "reference", redirectAttributes);

        // Then
        assertThat(url).isEqualTo("redirect:/upload");
        verify(redirectAttributes).addFlashAttribute("error", "Bitte wählen Sie eine Datei zum Hochladen aus.");
        verify(issuesService, never()).parse(anyString(), anyString(), any());
    }

    /**
     * Verifies error handling for reports containing no issues.
     */
    @Test
    @DisplayName("Should reject empty report and redirect back to upload")
    void shouldRejectEmptyReport() {
        // Given
        var issuesService = mock(IssuesService.class);
        var logger = mock(LoggingService.class);
        var redirectAttributes = mock(RedirectAttributes.class);

        // Report without issues
        var emptyReport = new Report("tool", "file", "ref");
        when(issuesService.parse(anyString(), anyString(), any())).thenReturn(emptyReport);

        var controller = new UploadController(issuesService, logger);
        var file =
                new MockMultipartFile("file", "filename.xml", "text/xml", "content".getBytes(StandardCharsets.UTF_8));

        // When
        var url = controller.upload(file, "tool", "reference", redirectAttributes);

        // Then
        assertThat(url).isEqualTo("redirect:/upload");
        verify(redirectAttributes)
                .addFlashAttribute(
                        "error", "Die Datei enthält keine Daten. Haben Sie das richtige Tool-Format ausgewählt?");
    }

    /**
     * Verifies that a generic fallback message is used if the exception has no message.
     */
    @Test
    @DisplayName("Should handle exception with blank message gracefully")
    void shouldHandleExceptionWithBlankMessage() {
        // Given
        var issuesService = mock(IssuesService.class);
        var logger = mock(LoggingService.class);
        var redirectAttributes = mock(RedirectAttributes.class);

        // Exception with a blank string as message
        doThrow(new IllegalArgumentException("   ")).when(issuesService).parse(anyString(), anyString(), any());

        var controller = new UploadController(issuesService, logger);
        var file =
                new MockMultipartFile("file", "filename.xml", "text/xml", "content".getBytes(StandardCharsets.UTF_8));

        // When
        var url = controller.upload(file, "tool", "reference", redirectAttributes);

        // Then
        assertThat(url).isEqualTo("redirect:/upload");
        verify(redirectAttributes).addFlashAttribute("error", "Ein unbekannter Fehler ist aufgetreten.");
    }

    /**
     * Provides test arguments for the exception test.
     *
     * @return a stream of arguments containing an exception and the expected error message
     */
    static Stream<Arguments> provideExceptions() {
        return Stream.of(
                Arguments.of(Named.of("Parsing error", new ParsingException("Direkter Fehler")), "Direkter Fehler"),
                Arguments.of(Named.of("Argument error", new IllegalArgumentException("Die Ursache")), "Die Ursache"),
                Arguments.of(
                        Named.of(
                                "Wrapped error",
                                new IllegalArgumentException("Außen", new Exception("Versteckte innere Ursache"))),
                        "Versteckte innere Ursache"));
    }

    /**
     * Verifies that errors during parsing lead to a redirect with appropriate flash attributes.
     *
     * @param exception       the exception thrown by the service
     * @param expectedMessage the expected message inside the flash attribute
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("provideExceptions")
    @DisplayName("Should redirect to upload page and set flash attributes on error")
    void shouldRedirectToUploadOnError(final Exception exception, final String expectedMessage) {
        // Given
        var issuesService = mock(IssuesService.class);
        var logger = mock(LoggingService.class);
        var redirectAttributes = mock(RedirectAttributes.class);

        doThrow(exception).when(issuesService).parse(anyString(), anyString(), any());

        var controller = new UploadController(issuesService, logger);
        var file =
                new MockMultipartFile("file", "filename.xml", "text/xml", "content".getBytes(StandardCharsets.UTF_8));

        // When
        var url = controller.upload(file, "tool", "reference", redirectAttributes);

        // Then
        assertThat(url).isEqualTo("redirect:/upload");
        verify(redirectAttributes).addFlashAttribute("error", expectedMessage);
        verify(redirectAttributes).addFlashAttribute("tool", "tool");
        verify(redirectAttributes).addFlashAttribute("reference", "reference");
        verify(logger).logError(anyString(), anyString(), anyString());
    }
}
