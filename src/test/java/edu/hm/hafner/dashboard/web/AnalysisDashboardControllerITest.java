package edu.hm.hafner.dashboard.web;

import static org.assertj.core.api.AssertionsForClassTypes.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import edu.hm.hafner.analysis.registry.ParserRegistry;
import edu.hm.hafner.dashboard.usecase.IssuesService;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = AnalysisDashboardController.class)
class AnalysisDashboardControllerITest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IssuesService service;

    @Test
    void shouldVerifyEntryPage() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("text/html;charset=UTF-8"))
                .andExpect(view().name("index"));
    }

    @Test
    void shouldVerifyDetailsEndPoint() throws Exception {
        mockMvc.perform(get("/details").param("tool", "tool").param("reference", "reference"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("text/html;charset=UTF-8"))
                .andExpect(view().name("details"))
                .andExpect(model().attributeExists("tool", "reference"));
    }

    @Test
    void shouldVerifyDetailsEndPointMissingParams() throws Exception {
        String toolIsMissing = mockMvc.perform(get("/details"))
                .andExpect(status().is(400))
                .andReturn()
                .getResponse()
                .getErrorMessage();
        assertThat(toolIsMissing).isEqualTo("Required parameter 'tool' is not present.");

        String referenceIsMissing = mockMvc.perform(get("/details").param("tool", ""))
                .andExpect(status().is(400))
                .andReturn()
                .getResponse()
                .getErrorMessage();
        assertThat(referenceIsMissing).isEqualTo("Required parameter 'reference' is not present.");
    }

    @Test
    void shouldVerifyUploadedReports() throws Exception {
        mockMvc.perform(get("/reports"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("text/html;charset=UTF-8"))
                .andExpect(view().name("reports"));
    }

    @Test
    void shouldVerifyUploadingOfNewReport() throws Exception {
        when(service.findAllTools()).thenReturn(new ArrayList<>(new ParserRegistry().getAllDescriptors()));

        mockMvc.perform(get("/upload"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("text/html;charset=UTF-8"))
                .andExpect(view().name("upload"))
                .andExpect(model().attributeExists("tools"))
                .andExpect(model().attribute("tools", service.findAllTools()));
    }

    @Test
    void shouldVerifyTeamPage() throws Exception {
        mockMvc.perform(get("/team"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("text/html;charset=UTF-8"))
                .andExpect(view().name("team"));
    }
}
