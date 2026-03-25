package edu.hm.hafner.dashboard.web;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import edu.hm.hafner.analysis.Report;
import edu.hm.hafner.dashboard.usecase.BarChartModel;
import edu.hm.hafner.dashboard.usecase.IssuesService;
import edu.hm.hafner.dashboard.usecase.LoggingService;
import edu.hm.hafner.dashboard.usecase.ReportTable;
import java.util.List;
import java.util.Map;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = IssuesDetailController.class)
class IssuesDetailControllerITest {
    private static final String INFO = "info";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IssuesService service;

    @MockitoBean
    private LoggingService logger;

    @Test
    void shouldVerifyIssueStatisticsOfAllUploadedReports() throws Exception {
        when(service.createReportStatistics()).thenReturn(getIssuesTable());

        mockMvc.perform(get("/ajax/reports"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.data.size()", Matchers.is(1)))
                .andExpect(content().string(Matchers.containsString("checkstyle.xml")));
    }

    private ReportTable getIssuesTable() {
        var issuesTable = new ReportTable();
        issuesTable.add(new Report("checkstyle", "Checkstyle", "checkstyle.xml"));
        return issuesTable;
    }

    @Test
    void shouldVerifyNumberOfIssuesPerCategory() throws Exception {
        when(service.createDistributionByCategory("tool", "reference"))
                .thenReturn(new BarChartModel(Map.entry("Design", 2)));

        mockMvc.perform(get("/ajax/categories").param("tool", "tool").param("reference", "reference"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.labels").isArray())
                .andExpect(jsonPath("$.labels", Matchers.hasItem("Design")))
                .andExpect(jsonPath("$.values").isArray())
                .andExpect(jsonPath("$.values", Matchers.hasItem(2)));
    }

    @ParameterizedTest(name = "Should return messages for \"/ajax/{0}\"")
    @ValueSource(strings = {"info", "error"})
    void shouldLogMessages(final String url) throws Exception {
        var messages = List.of("one", "two");
        if (INFO.equals(url)) {
            when(logger.getInfoMessages()).thenReturn(messages);
        } else {
            when(logger.getErrorMessages()).thenReturn(messages);
        }

        mockMvc.perform(get("/ajax/" + url))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.data.size()", Matchers.is(2)))
                .andExpect(content().string(Matchers.containsString("[\"one\"],[\"two\"]")));
    }
}
