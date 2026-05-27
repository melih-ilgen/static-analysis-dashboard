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

    @Test
    void shouldVerifyNumberOfIssuesPerSeverity() throws Exception {
        when(service.createDistributionBySeverity("tool", "reference"))
                .thenReturn(new BarChartModel(Map.entry("WARNING_HIGH", 5)));

        mockMvc.perform(get("/ajax/severity").param("tool", "tool").param("reference", "reference"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.labels").isArray())
                .andExpect(jsonPath("$.labels", Matchers.hasItem("WARNING_HIGH")))
                .andExpect(jsonPath("$.values").isArray())
                .andExpect(jsonPath("$.values", Matchers.hasItem(5)));
    }

    @Test
    void shouldVerifyNumberOfIssuesPerFileName() throws Exception {
        when(service.createDistributionByFileName("tool", "reference"))
                .thenReturn(new BarChartModel(Map.entry("Main.java", 10)));

        mockMvc.perform(get("/ajax/fileName").param("tool", "tool").param("reference", "reference"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.labels").isArray())
                .andExpect(jsonPath("$.labels", Matchers.hasItem("Main.java")))
                .andExpect(jsonPath("$.values").isArray())
                .andExpect(jsonPath("$.values", Matchers.hasItem(10)));
    }

    @Test
    void shouldVerifyNumberOfIssuesPerType() throws Exception {
        when(service.createDistributionByType("tool", "reference"))
                .thenReturn(new BarChartModel(Map.entry("CyclomaticComplexity", 5)));

        mockMvc.perform(get("/ajax/type").param("tool", "tool").param("reference", "reference"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.labels").isArray())
                .andExpect(jsonPath("$.labels", Matchers.hasItem("CyclomaticComplexity")))
                .andExpect(jsonPath("$.values").isArray())
                .andExpect(jsonPath("$.values", Matchers.hasItem(5)));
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

    @Test
    void shouldReturnIssuesView() throws Exception {
        mockMvc.perform(get("/issues")
                        .param("tool", "pmd")
                        .param("reference", "1")
                        .param("property", "category")
                        .param("value", "Design"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.view()
                        .name("issues"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.model()
                        .attribute("filterName", "Category"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.model()
                        .attribute("filterValue", "Design"));
    }

    @Test
    void shouldReturnAllIssuesView() throws Exception {
        mockMvc.perform(get("/allIssues"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.view()
                        .name("all-issues"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.model()
                        .attribute("filterName", "Database"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.model()
                        .attribute("filterValue", "All Issues"));
    }

    @Test
    void shouldReturnAjaxIssuesData() throws Exception {
        when(service.createIssuesTable("pmd", "1", "category", "Design"))
                .thenReturn(new edu.hm.hafner.dashboard.usecase.IssuesTable());

        mockMvc.perform(get("/ajax/issues")
                        .param("tool", "pmd")
                        .param("reference", "1")
                        .param("property", "category")
                        .param("value", "Design"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void shouldReturnAjaxAllIssuesData() throws Exception {
        when(service.createIssuesTable("", "", "all", ""))
                .thenReturn(new edu.hm.hafner.dashboard.usecase.IssuesTable());

        mockMvc.perform(get("/ajax/allIssues"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }
}
