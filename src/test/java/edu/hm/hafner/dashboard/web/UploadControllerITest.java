package edu.hm.hafner.dashboard.web;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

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

@WebMvcTest(controllers = UploadController.class)
class UploadControllerITest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IssuesService service;

    @MockitoBean
    private LoggingService logger;

    @Test
    void shouldVerifyUploadOfAStaticAnalysisReport() throws Exception {
        when(service.parse(any(), any(), any())).thenReturn(getReport());

        mockMvc.perform(MockMvcRequestBuilders.multipart("/upload")
                        .file("file", "test".getBytes(StandardCharsets.UTF_8))
                        .param("tool", "checkstyle")
                        .param("reference", "reference"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("text/html;charset=UTF-8"))
                .andExpect(view().name("details"))
                .andExpect(model().attribute("tool", "checkstyle"))
                .andExpect(model().attribute("reference", "reference"));

        verify(logger).logInfo("Uploading report '%s' with %d issues", "reference", 1);
    }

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
