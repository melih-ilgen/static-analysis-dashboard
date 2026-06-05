package edu.hm.hafner.dashboard.web;

import static net.javacrumbs.jsonunit.assertj.JsonAssertions.assertThatJson;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import edu.hm.hafner.analysis.Issue;
import edu.hm.hafner.analysis.IssueBuilder;
import edu.hm.hafner.analysis.Report;
import edu.hm.hafner.analysis.Severity;
import edu.hm.hafner.dashboard.usecase.BarChartModel;
import edu.hm.hafner.dashboard.usecase.IssuesService;
import edu.hm.hafner.dashboard.usecase.IssuesTable;
import edu.hm.hafner.dashboard.usecase.MessagesTable;
import edu.hm.hafner.dashboard.usecase.PieChartModel;
import edu.hm.hafner.dashboard.usecase.ReportTable;
import edu.hm.hafner.dashboard.usecase.TransientLoggingService;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import net.javacrumbs.jsonunit.assertj.JsonAssertions;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.ConcurrentModel;

/**
 * Tests the class {@link IssuesDetailController}.
 *
 * @author Ullrich Hafner
 */
class IssuesDetailControllerTest {
    private static final String LABEL = "label";
    private static final String ORIGIN_CATEGORY = "origin-category";
    private static final String REFERENCE_CATEGORY = "reference-category";

    private static final BarChartModel EMPTY_DISTRIBUTION = new BarChartModel(new HashMap<>());
    private static final BarChartModel SINGLETON_DISTRIBUTION = new BarChartModel(entry(LABEL, 1));

    private static final String LABELS_JSON_PATH = "$.labels";
    private static final String FIRST_DATASET_JSON_PATH = "$.values";

    private static final String REPORT_ID = "REPORT_ID";
    private static final String REPORT_NAME = "REPORT_NAME";
    private static final String REPORT_ORIGIN_FILE = "REPORT_ORIGIN_FILE";

    private static final ReportTable EMPTY_REPORT_TABLE = new ReportTable();

    private static final IssueBuilder ISSUE_BUILDER = new IssueBuilder();
    private static final Issue ISSUE_HIGH = ISSUE_BUILDER
            .setMessage("issue-1")
            .setFileName("file-1")
            .setSeverity(Severity.WARNING_HIGH)
            .build();
    private static final Issue ISSUE_NORMAL = ISSUE_BUILDER
            .setMessage("issue-2")
            .setFileName("file-1")
            .setSeverity(Severity.WARNING_NORMAL)
            .build();
    private static final Issue ISSUE_LOW = ISSUE_BUILDER
            .setMessage("issue-4")
            .setFileName("file-2")
            .setSeverity(Severity.WARNING_LOW)
            .build();

    @Test
    void shouldHandleMessages() {
        var logger = new TransientLoggingService();
        var controller = new IssuesDetailController(mock(IssuesService.class), logger);

        assertThat(getErrorMessages(controller).getData()).isEmpty();
        assertThat(getInfoMessages(controller).getData()).isEmpty();

        logger.logInfo("info message");
        logger.logError("error message");

        assertThat(getErrorMessages(controller).getData()).containsExactly(List.of("error message"));
        assertThat(getInfoMessages(controller).getData()).containsExactly(List.of("info message"));
    }

    private MessagesTable getErrorMessages(final IssuesDetailController controller) {
        return assertThat(controller.getErrorMessages().getBody()).isNotNull().actual();
    }

    private MessagesTable getInfoMessages(final IssuesDetailController controller) {
        return assertThat(controller.getInfoMessages().getBody()).isNotNull().actual();
    }

    @Test
    void shouldReturnJsonOfPropertiesDistribution() {
        var issuesService = mock(IssuesService.class);
        when(issuesService.createDistributionByCategory(ORIGIN_CATEGORY, REFERENCE_CATEGORY))
                .thenReturn(EMPTY_DISTRIBUTION);

        var controller = createController(issuesService);

        ResponseEntity<?> empty = controller.getCategories(ORIGIN_CATEGORY, REFERENCE_CATEGORY);

        assertThat(empty.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThatJson(empty.getBody()).inPath(LABELS_JSON_PATH).isArray().isEmpty();
        assertThatJson(empty.getBody())
                .inPath(FIRST_DATASET_JSON_PATH)
                .isArray()
                .isEmpty();

        when(issuesService.createDistributionByCategory(ORIGIN_CATEGORY, REFERENCE_CATEGORY))
                .thenReturn(SINGLETON_DISTRIBUTION);

        ResponseEntity<?> categories = controller.getCategories(ORIGIN_CATEGORY, REFERENCE_CATEGORY);
        assertThat(categories.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThatJson(categories.getBody()).inPath(LABELS_JSON_PATH).isArray().containsExactly(LABEL);
        assertThatJson(categories.getBody())
                .inPath(FIRST_DATASET_JSON_PATH)
                .isArray()
                .containsExactly(1);
    }

    @Test
    void shouldReturnJsonOfSeverityDistribution() {
        var issuesService = mock(IssuesService.class);
        when(issuesService.createDistributionBySeverity(ORIGIN_CATEGORY, REFERENCE_CATEGORY))
                .thenReturn(EMPTY_DISTRIBUTION);

        var controller = createController(issuesService);

        ResponseEntity<?> empty = controller.getSeverities(ORIGIN_CATEGORY, REFERENCE_CATEGORY);

        assertThat(empty.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThatJson(empty.getBody()).inPath(LABELS_JSON_PATH).isArray().isEmpty();
        assertThatJson(empty.getBody())
                .inPath(FIRST_DATASET_JSON_PATH)
                .isArray()
                .isEmpty();

        when(issuesService.createDistributionBySeverity(ORIGIN_CATEGORY, REFERENCE_CATEGORY))
                .thenReturn(SINGLETON_DISTRIBUTION);

        ResponseEntity<?> severities = controller.getSeverities(ORIGIN_CATEGORY, REFERENCE_CATEGORY);
        assertThat(severities.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThatJson(severities.getBody()).inPath(LABELS_JSON_PATH).isArray().containsExactly(LABEL);
        assertThatJson(severities.getBody())
                .inPath(FIRST_DATASET_JSON_PATH)
                .isArray()
                .containsExactly(1);
    }

    @Test
    void shouldReturnJsonOfFileNameDistribution() {
        var issuesService = mock(IssuesService.class);
        when(issuesService.createDistributionByFileName(ORIGIN_CATEGORY, REFERENCE_CATEGORY))
                .thenReturn(EMPTY_DISTRIBUTION);

        var controller = createController(issuesService);

        ResponseEntity<?> empty = controller.getFileNames(ORIGIN_CATEGORY, REFERENCE_CATEGORY);

        assertThat(empty.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThatJson(empty.getBody()).inPath(LABELS_JSON_PATH).isArray().isEmpty();
        assertThatJson(empty.getBody())
                .inPath(FIRST_DATASET_JSON_PATH)
                .isArray()
                .isEmpty();

        when(issuesService.createDistributionByFileName(ORIGIN_CATEGORY, REFERENCE_CATEGORY))
                .thenReturn(SINGLETON_DISTRIBUTION);

        ResponseEntity<?> fileNames = controller.getFileNames(ORIGIN_CATEGORY, REFERENCE_CATEGORY);
        assertThat(fileNames.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThatJson(fileNames.getBody()).inPath(LABELS_JSON_PATH).isArray().containsExactly(LABEL);
        assertThatJson(fileNames.getBody())
                .inPath(FIRST_DATASET_JSON_PATH)
                .isArray()
                .containsExactly(1);
    }

    @Test
    void shouldReturnJsonOfTypesDistribution() {
        var issuesService = mock(IssuesService.class);
        when(issuesService.createDistributionByType(ORIGIN_CATEGORY, REFERENCE_CATEGORY))
                .thenReturn(EMPTY_DISTRIBUTION);

        var controller = createController(issuesService);

        ResponseEntity<?> empty = controller.getTypes(ORIGIN_CATEGORY, REFERENCE_CATEGORY);

        assertThat(empty.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThatJson(empty.getBody()).inPath(LABELS_JSON_PATH).isArray().isEmpty();
        assertThatJson(empty.getBody())
                .inPath(FIRST_DATASET_JSON_PATH)
                .isArray()
                .isEmpty();

        when(issuesService.createDistributionByType(ORIGIN_CATEGORY, REFERENCE_CATEGORY))
                .thenReturn(SINGLETON_DISTRIBUTION);

        ResponseEntity<?> types = controller.getTypes(ORIGIN_CATEGORY, REFERENCE_CATEGORY);
        assertThat(types.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThatJson(types.getBody()).inPath(LABELS_JSON_PATH).isArray().containsExactly(LABEL);
        assertThatJson(types.getBody())
                .inPath(FIRST_DATASET_JSON_PATH)
                .isArray()
                .containsExactly(1);
    }

    @Test
    void shouldReturnPieChartOfCategoriesDistribution() {
        var issuesService = mock(IssuesService.class);
        var controller = createController(issuesService);

        when(issuesService.createDistributionByCategory(ORIGIN_CATEGORY, REFERENCE_CATEGORY))
                .thenReturn(EMPTY_DISTRIBUTION);

        ResponseEntity<PieChartModel> empty = controller.getPieCategories(ORIGIN_CATEGORY, REFERENCE_CATEGORY);

        assertThat(empty.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThatJson(empty.getBody()).inPath("$.data").isArray().isEmpty();

        when(issuesService.createDistributionByCategory(ORIGIN_CATEGORY, REFERENCE_CATEGORY))
                .thenReturn(SINGLETON_DISTRIBUTION);

        ResponseEntity<PieChartModel> categories = controller.getPieCategories(ORIGIN_CATEGORY, REFERENCE_CATEGORY);

        assertThat(categories.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThatJson(categories.getBody()).inPath("$.data").isArray().hasSize(1);
        assertThatJson(categories.getBody()).inPath("$.data[0].name").isEqualTo(LABEL);
        assertThatJson(categories.getBody()).inPath("$.data[0].value").isEqualTo(1);
    }

    @Test
    void shouldReturnPieChartOfSeverityDistribution() {
        var issuesService = mock(IssuesService.class);
        var controller = createController(issuesService);

        when(issuesService.createDistributionBySeverity(ORIGIN_CATEGORY, REFERENCE_CATEGORY))
                .thenReturn(EMPTY_DISTRIBUTION);

        ResponseEntity<PieChartModel> empty = controller.getPieSeverities(ORIGIN_CATEGORY, REFERENCE_CATEGORY);

        assertThat(empty.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThatJson(empty.getBody()).inPath("$.data").isArray().isEmpty();

        when(issuesService.createDistributionBySeverity(ORIGIN_CATEGORY, REFERENCE_CATEGORY))
                .thenReturn(SINGLETON_DISTRIBUTION);

        ResponseEntity<PieChartModel> severities = controller.getPieSeverities(ORIGIN_CATEGORY, REFERENCE_CATEGORY);

        assertThat(severities.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThatJson(severities.getBody()).inPath("$.data").isArray().hasSize(1);
        assertThatJson(severities.getBody()).inPath("$.data[0].name").isEqualTo(LABEL);
        assertThatJson(severities.getBody()).inPath("$.data[0].value").isEqualTo(1);
    }

    @Test
    void shouldReturnPieChartOfFileNameDistribution() {
        var issuesService = mock(IssuesService.class);
        var controller = createController(issuesService);

        when(issuesService.createDistributionByFileName(ORIGIN_CATEGORY, REFERENCE_CATEGORY))
                .thenReturn(EMPTY_DISTRIBUTION);

        ResponseEntity<PieChartModel> empty = controller.getPieFileNames(ORIGIN_CATEGORY, REFERENCE_CATEGORY);

        assertThat(empty.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThatJson(empty.getBody()).inPath("$.data").isArray().isEmpty();

        when(issuesService.createDistributionByFileName(ORIGIN_CATEGORY, REFERENCE_CATEGORY))
                .thenReturn(SINGLETON_DISTRIBUTION);

        ResponseEntity<PieChartModel> fileNames = controller.getPieFileNames(ORIGIN_CATEGORY, REFERENCE_CATEGORY);

        assertThat(fileNames.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThatJson(fileNames.getBody()).inPath("$.data").isArray().hasSize(1);
        assertThatJson(fileNames.getBody()).inPath("$.data[0].name").isEqualTo(LABEL);
        assertThatJson(fileNames.getBody()).inPath("$.data[0].value").isEqualTo(1);
    }

    @Test
    void shouldReturnPieChartOfTypesDistribution() {
        var issuesService = mock(IssuesService.class);
        var controller = createController(issuesService);

        when(issuesService.createDistributionByType(ORIGIN_CATEGORY, REFERENCE_CATEGORY))
                .thenReturn(EMPTY_DISTRIBUTION);

        ResponseEntity<PieChartModel> empty = controller.getPieTypes(ORIGIN_CATEGORY, REFERENCE_CATEGORY);

        assertThat(empty.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThatJson(empty.getBody()).inPath("$.data").isArray().isEmpty();

        when(issuesService.createDistributionByType(ORIGIN_CATEGORY, REFERENCE_CATEGORY))
                .thenReturn(SINGLETON_DISTRIBUTION);

        ResponseEntity<PieChartModel> types = controller.getPieTypes(ORIGIN_CATEGORY, REFERENCE_CATEGORY);

        assertThat(types.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThatJson(types.getBody()).inPath("$.data").isArray().hasSize(1);
        assertThatJson(types.getBody()).inPath("$.data[0].name").isEqualTo(LABEL);
        assertThatJson(types.getBody()).inPath("$.data[0].value").isEqualTo(1);
    }

    @Test
    void shouldCreatePieChartModelsToCoverConstructors() {
        PieChartModel emptyModel = new PieChartModel(new HashMap<>());
        assertThat(emptyModel.getData()).isEmpty();

        PieChartModel singletonModel = new PieChartModel(entry(LABEL, 1));
        assertThat(singletonModel.getData()).hasSize(1);
        assertThat(singletonModel.getData().get(0).getName()).isEqualTo(LABEL);
        assertThat(singletonModel.getData().get(0).getValue()).isEqualTo(1);
    }

    @Test
    void shouldReturnSampleReport() {
        var table = new ReportTable();
        table.add(new Report());

        var issuesService = mock(IssuesService.class);
        when(issuesService.createReportStatistics()).thenReturn(table);

        var controller = createController(issuesService);

        assertThatResponseContainsReports(controller.getReports(), new Report());
    }

    @Test
    void shouldReturnMultipleReports() {
        var table = new ReportTable();
        var firstLineReport = new Report(REPORT_ID, REPORT_NAME, REPORT_ORIGIN_FILE);
        table.add(firstLineReport);
        var secondLineReport = new Report(REPORT_ID + "2", REPORT_NAME + "2", REPORT_ORIGIN_FILE + "2");
        table.add(secondLineReport);

        var issuesService = mock(IssuesService.class);
        var controller = createController(issuesService);

        when(issuesService.createReportStatistics()).thenReturn(table);

        assertThatResponseContainsReports(controller.getReports(), firstLineReport, secondLineReport);
    }

    @Test
    void shouldReturnEmptyJsonOfIssueTable() {
        var issuesService = mock(IssuesService.class);
        var controller = createController(issuesService);
        when(issuesService.createReportStatistics()).thenReturn(EMPTY_REPORT_TABLE);

        var response = controller.getReports();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThatJson(response.getBody()).inPath("$.data").isArray().isEmpty();
    }

    @Test
    void shouldReturnJsonOfIssueTable() {
        var issuesService = mock(IssuesService.class);
        var controller = createController(issuesService);

        var emptyReport = new Report("1", "emptyReport", "path1");
        var fullReport = new Report("2", "fullReport", "path2");
        fullReport.addAll(ISSUE_HIGH, ISSUE_NORMAL, ISSUE_LOW);

        var table = new ReportTable();
        table.add(emptyReport);
        table.add(fullReport);

        when(issuesService.createReportStatistics()).thenReturn(table);

        var response = controller.getReports();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThatJson(response.getBody()).inPath("$.data").isArray().hasSize(2);
        assertThatJson(response.getBody())
                .inPath("$.data[0]")
                .isArray()
                .containsExactly(asJson("1", "emptyReport", "path1", "0", "0", "0", "0", "0"));
        assertThatJson(response.getBody())
                .inPath("$.data[1]")
                .isArray()
                .containsExactly(asJson("2", "fullReport", "path2", "3", "0", "1", "1", "1"));
    }

    @Test
    void shouldReturnIssuesView() {
        var issuesService = mock(IssuesService.class);
        var controller = createController(issuesService);
        var model = new ConcurrentModel();

        var viewName = controller.getIssues("tool-id", "ref-id", "category", "Design", model);

        assertThat(viewName).isEqualTo("issues");
        assertThat(model.getAttribute("tool")).isEqualTo("tool-id");
        assertThat(model.getAttribute("reference")).isEqualTo("ref-id");
        assertThat(model.getAttribute("property")).isEqualTo("category");
        assertThat(model.getAttribute("filterName")).isEqualTo("Category");
        assertThat(model.getAttribute("filterValue")).isEqualTo("Design");
    }

    @Test
    void shouldReturnIssuesViewWithEmptyProperty() {
        var issuesService = mock(IssuesService.class);
        var controller = createController(issuesService);
        var model = new ConcurrentModel();

        var viewName = controller.getIssues("tool-id", "ref-id", "", "All", model);

        assertThat(viewName).isEqualTo("issues");
        assertThat(model.getAttribute("filterName")).isEqualTo("Unknown");
    }

    @Test
    void shouldReturnAllIssuesView() {
        var issuesService = mock(IssuesService.class);
        var controller = createController(issuesService);
        var model = new ConcurrentModel();

        var viewName = controller.getAllIssues(model);

        assertThat(viewName).isEqualTo("all-issues");
        assertThat(model.getAttribute("tool")).isEqualTo("");
        assertThat(model.getAttribute("reference")).isEqualTo("");
        assertThat(model.getAttribute("filterName")).isEqualTo("Database");
        assertThat(model.getAttribute("filterValue")).isEqualTo("All Issues");
    }

    @Test
    void shouldReturnAjaxIssuesData() {
        var issuesService = mock(IssuesService.class);
        var controller = createController(issuesService);

        var mockTable = mock(IssuesTable.class);
        when(issuesService.createIssuesTable("tool", "ref", "category", "Design"))
                .thenReturn(mockTable);

        var response = controller.getIssuesData("tool", "ref", "category", "Design");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(mockTable);
    }

    @Test
    void shouldReturnAjaxAllIssuesData() {
        var issuesService = mock(IssuesService.class);
        var controller = createController(issuesService);

        var mockTable = mock(IssuesTable.class);
        when(issuesService.createIssuesTable("", "", "all", "")).thenReturn(mockTable);

        var response = controller.getAllIssuesData();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(mockTable);
    }

    private String getDataJsonPath(final int index) {
        return "$.data[" + index + "]";
    }

    private void assertThatResponseContainsReports(final ResponseEntity<?> issues, final Report... reports) {
        assertThat(issues.getStatusCode()).isEqualTo(HttpStatus.OK);

        for (int i = 0; i < reports.length; i++) {
            var report = reports[i];

            assertThatJson(issues.getBody())
                    .inPath(getDataJsonPath(i))
                    .isArray()
                    .usingDefaultElementComparator()
                    .containsExactly(
                            report.getId(),
                            report.getName(),
                            report.getOriginReportFile(),
                            String.valueOf(report.getSize()),
                            String.valueOf(report.getSizeOf(Severity.ERROR)),
                            String.valueOf(report.getSizeOf(Severity.WARNING_HIGH)),
                            String.valueOf(report.getSizeOf(Severity.WARNING_NORMAL)),
                            String.valueOf(report.getSizeOf(Severity.WARNING_LOW)));
        }
    }

    private Object[] asJson(final String... value) {
        return Arrays.stream(value).map(JsonAssertions::value).toArray();
    }

    private IssuesDetailController createController(final IssuesService issuesService) {
        return new IssuesDetailController(issuesService, new TransientLoggingService());
    }
}
