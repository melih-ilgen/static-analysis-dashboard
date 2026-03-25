package edu.hm.hafner.dashboard.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import edu.hm.hafner.analysis.ParsingException;
import edu.hm.hafner.analysis.Report;
import edu.hm.hafner.dashboard.usecase.IssuesService;
import edu.hm.hafner.dashboard.usecase.TransientLoggingService;
import edu.hm.hafner.dashboard.util.InputStreamSourceReaderFactory;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.ui.ConcurrentModel;

/**
 * Tests the class {@link UploadController}.
 *
 * @author Lukas Härtinger
 */
class UploadControllerTest {
    @Test
    void shouldUploadReport() {
        // Given
        var issuesService = mock(IssuesService.class);
        var emptyReport = new Report("1", "emptyReport", "originReportFile");
        when(issuesService.parse(eq("tool"), eq("reference"), any(InputStreamSourceReaderFactory.class)))
                .thenReturn(emptyReport);

        var logger = mock(TransientLoggingService.class);
        var controller = new UploadController(issuesService, logger);
        var model = new ConcurrentModel();
        var file = new MockMultipartFile("name", "filename", "contentType", (byte[]) null);

        // When
        var url = controller.upload(file, "tool", "reference", model);

        // Then
        assertThat(url).isEqualTo("details");

        assertThat(model.containsAttribute("tool"))
                .as("model should contain attribute 'tool'")
                .isTrue();
        assertThat(model.getAttribute("tool")).isEqualTo(emptyReport.getId());

        assertThat(model.containsAttribute("reference"))
                .as("model should contain attribute 'reference'")
                .isTrue();
        assertThat(model.getAttribute("reference")).isEqualTo(emptyReport.getOriginReportFile());

        verify(issuesService).save(emptyReport);

        verify(logger).logInfo("Uploading report '%s' with %d issues", "reference", 0);
    }

    static Stream<Arguments> provideExceptions() {
        return Stream.of(
                Arguments.of(
                        Named.of("Exception without cause", new ParsingException("Error")),
                        List.of("Error while uploading report 'reference'")),
                Arguments.of(
                        Named.of(
                                "Exception with cause and no message",
                                new ParsingException(new IncompatibleClassChangeError(), "Error")),
                        List.of("Error while uploading report 'reference'")),
                Arguments.of(
                        Named.of(
                                "Exception with cause and message",
                                new ParsingException(new NumberFormatException("Cause is visible"))),
                        List.of("Error while uploading report 'reference'", "Cause is visible")));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideExceptions")
    @DisplayName("Should log error when parsing fails with exception")
    void shouldLogErrorWithoutCause(final ParsingException exception, final List<String> expectedErrors) {
        // Given
        var issuesService = mock(IssuesService.class);
        doThrow(exception)
                .when(issuesService)
                .parse(anyString(), anyString(), any(InputStreamSourceReaderFactory.class));

        var logger = new TransientLoggingService();
        var controller = new UploadController(issuesService, logger);
        var model = new ConcurrentModel();
        var file = new MockMultipartFile("name", "filename", "contentType", (byte[]) null);

        // When
        var url = controller.upload(file, "tool", "reference", model);

        // Then
        assertThat(url).isEqualTo("info");
        verify(issuesService, never()).save(any());

        assertThat(logger.getInfoMessages()).isEmpty();
        assertThat(logger.getErrorMessages()).isEqualTo(expectedErrors);
    }
}
