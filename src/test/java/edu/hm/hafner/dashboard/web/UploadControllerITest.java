package edu.hm.hafner.dashboard.web;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.hm.hafner.analysis.IssueBuilder;
import edu.hm.hafner.analysis.Report;
import edu.hm.hafner.dashboard.usecase.IssuesService;
import edu.hm.hafner.dashboard.usecase.LoggingService;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

/**
 * Integration tests for the {@link UploadController} using MockMvc.
 */
@WebMvcTest(controllers = UploadController.class)
class UploadControllerITest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IssuesService service;

    @MockitoBean
    private LoggingService logger;

    /**
     * Verifies that a valid report upload results in a redirect to the details page.
     *
     * @throws Exception if the request fails
     */
    @Test
    void shouldVerifyUploadOfAStaticAnalysisReport() throws Exception {
        // Given: The service returns a valid report
        when(service.parse(any(), any(), any())).thenReturn(getReport());

        // When: We fire a multipart POST request
        mockMvc.perform(MockMvcRequestBuilders.multipart("/upload")
                        .file("file", "test".getBytes(StandardCharsets.UTF_8))
                        .param("tool", "checkstyle")
                        .param("reference", "reference"))

                // Then: We expect a redirection status (302) instead of OK (200)
                .andExpect(status().is3xxRedirection())

                // And: Verify that the target URL is constructed correctly
                .andExpect(redirectedUrl("/details?tool=checkstyle&reference=reference"));

        // Verify that the logger was called
        verify(logger).logInfo("Uploading report '%s' with %d issues", "reference", 1);
    }

    /**
     * Creates a sample report for testing.
     *
     * @return the report
     */
    private Report getReport() {
        try (IssueBuilder builder = new IssueBuilder()) {
            var report = new Report("checkstyle", "file", "reference");
            return report.add(builder.setFileName("myFile.java")
                    .setLineStart(10)
                    .setLineEnd(10)
                    .setMessage("line is too long")
                    .build());
        }
    }
}
