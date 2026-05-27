package edu.hm.hafner.dashboard.usecase;

import static net.javacrumbs.jsonunit.assertj.JsonAssertions.assertThatJson;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.gson.Gson;
import edu.hm.hafner.analysis.Issue;
import edu.hm.hafner.analysis.Report;
import edu.hm.hafner.analysis.registry.ParserDescriptor;
import edu.hm.hafner.dashboard.persistence.EntityService;
import edu.hm.hafner.dashboard.util.InputStreamSourceReaderFactory;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.core.io.FileUrlResource;

/**
 * Tests the class {@link DefaultIssuesService}.
 *
 * @author Ullrich Hafner
 */
class IssuesServiceTest {
    private static final String DUMMY_TOOL = "dummy-id";
    private static final String LABELS_JSON_PATH = "$.labels";
    private static final String FIRST_DATASET_JSON_PATH = "$.values";
    private static final String CATEGORY = "category";
    private static final String TYPE = "type";
    private static final String SEVERITY = "severity";
    private static final String FILE_NAME = "fileName";

    @Test
    void shouldDelegateSaveToPersistenceLayer() {
        var entityService = mock(EntityService.class);

        var service = new DefaultIssuesService(entityService);
        var report = readPmdReport(service);

        service.save(report);

        verify(entityService).insert(report);
    }

    @Test
    void shouldContainPmd() {
        var service = createService();

        assertThat(service.findAllTools())
                .isNotEmpty()
                .map(ParserDescriptor::getId)
                .contains("pmd");
    }

    @Test
    void shouldReadPmdReport() {
        var service = createService();

        var report = readPmdReport(service);
        assertThat(report.size()).isEqualTo(109);
        assertThat(report.getOriginReportFile()).isEqualTo("Initial-Test-Report");
        assertThat(report.getId()).isEqualTo("pmd");
        assertThat(report.getName()).isEqualTo("PMD");
        assertThat(report.stream()).map(Issue::getReference).containsOnly("reference");
    }

    private Report readPmdReport(final IssuesService service) {
        return service.parse(
                "pmd",
                "reference",
                new InputStreamSourceReaderFactory(getTestReport(), "Initial-Test-Report", StandardCharsets.UTF_8));
    }

    private FileUrlResource getTestReport() {
        return new FileUrlResource(Objects.requireNonNull(IssuesTestData.class.getResource("/test/pmd.xml")));
    }

    @Test
    void shouldCreateEmptyReportStatistics() {
        var service = createService();

        assertThat(toJson(service.createReportStatistics())).isEqualTo("{\"data\":[]}");
    }

    @Test
    void shouldCreateReportStatisticsForTestData() {
        var service = createService(true);

        assertThat(toJson(service.createReportStatistics()))
                .isEqualTo("{\"data\":[[\"pmd\",\"PMD\",\"Initial-Test-Report\",\"109\",\"0\",\"12\",\"97\",\"0\"]]}");
    }

    @Test
    void shouldCreateCategoryDistribution() {
        // Given
        var service = createService();

        // When
        var distribution = service.createDistributionByCategory(DUMMY_TOOL, "");

        // Then
        assertThat(toJson(distribution))
                .isEqualTo(
                        "{\"labels\":[\"Design\",\"Documentation\",\"Best Practices\",\"Performance\",\"Code Style\",\"Error Prone\"],\"values\":[15,3,20,6,53,12]}");
    }

    @Test
    void shouldCreateSeverityDistribution() {
        // Given
        var service = createService();

        // When
        var distribution = service.createDistributionBySeverity(DUMMY_TOOL, "");

        // Then
        assertThat(toJson(distribution)).isEqualTo("{\"labels\":[\"HIGH\",\"NORMAL\"],\"values\":[12,97]}");
    }

    @Test
    void shouldCreateFileNameDistribution() {
        // Given
        var service = createService();

        // When
        var distribution = service.createDistributionByFileName(DUMMY_TOOL, "");

        // Then
        assertThatJson(toJson(distribution)).inPath(LABELS_JSON_PATH).isArray().hasSize(43);
        assertThatJson(toJson(distribution))
                .inPath(FIRST_DATASET_JSON_PATH)
                .isArray()
                .hasSize(43);
    }

    @Test
    void shouldCreateTypeDistribution() {
        // Given
        var service = createService();

        // When
        var distribution = service.createDistributionByType(DUMMY_TOOL, "");

        // Then
        assertThatJson(toJson(distribution)).inPath(LABELS_JSON_PATH).isArray().hasSize(25);
    }

    private String toJson(final Object object) {
        var gson = new Gson();
        return gson.toJson(object);
    }

    private DefaultIssuesService createService() {
        return createService(false);
    }

    private DefaultIssuesService createService(final boolean includeReport) {
        var entityService = mock(EntityService.class);

        var issuesService = new DefaultIssuesService(entityService);
        var testData = createReport(entityService, issuesService);

        when(entityService.selectReportByToolIdAndOriginReportFile(anyString(), anyString()))
                .thenReturn(Optional.of(testData));
        when(entityService.selectAllReports()).thenReturn(includeReport ? Set.of(testData) : Set.of());

        return issuesService;
    }

    private Report createReport(final EntityService entityService, final IssuesService issuesService) {
        return new IssuesTestData(entityService, issuesService, new TransientLoggingService()).createTestData();
    }

    @Test
    void shouldThrowExceptionWhenReportIsNotFound() {
        var entityService = mock(EntityService.class);

        var service = new DefaultIssuesService(entityService);

        assertThatExceptionOfType(NoSuchElementException.class)
                .isThrownBy(() -> service.getPropertyDistribution("does-not-exist", "", Issue::getCategory));
    }

    @Test
    void shouldCreateIssuesTableWithFilteredIssues() {
        // Given
        var entityService = mock(EntityService.class);
        var service = new DefaultIssuesService(entityService);

        Issue issue = mock(Issue.class);
        when(issue.getPackageName()).thenReturn("pkg");
        when(issue.getFileName()).thenReturn("File.java");
        when(issue.getLineStart()).thenReturn(10);
        when(issue.getCategory()).thenReturn("Design");
        when(issue.getType()).thenReturn("Type");
        when(issue.getMessage()).thenReturn("Message");

        when(entityService.selectIssuesByProperty("pmd", "ref", "category", "Design"))
                .thenReturn(List.of(issue));

        // When
        IssuesTable table = service.createIssuesTable("pmd", "ref", "category", "Design");

        // Then
        assertThat(table).isNotNull();
        assertThat(table.getData()).hasSize(1);
        assertThat(table.getData().getFirst()).containsExactly("pkg", "File.java", "10", "Design", "Type", "Message");
    }

    @Test
    void shouldCreateEmptyIssuesTableWhenNoIssuesFound() {
        var entityService = mock(EntityService.class);
        var service = new DefaultIssuesService(entityService);

        when(entityService.selectIssuesByProperty("pmd", "ref", "category", "Design"))
                .thenReturn(List.of());

        IssuesTable table = service.createIssuesTable("pmd", "ref", "category", "Design");

        assertThat(table.getData()).isEmpty();
    }

    @ParameterizedTest(name = "{index} => propertyName \"{0}\" should produce {1} labels")
    @MethodSource("expectedLabelCountPerPropertyName")
    void shouldReturnCorrectPropertyDistribution(final String propertyName, final int expectedLabels) {
        // Given
        var service = createService();
        var propertiesMapper = Issue.getPropertyValueGetter(propertyName);

        // When
        var distribution = service.getPropertyDistribution(DUMMY_TOOL, "", propertiesMapper);

        // Then
        assertThatJson(toJson(distribution)).inPath(LABELS_JSON_PATH).isArray().hasSize(expectedLabels);
    }

    static Stream<Arguments> expectedLabelCountPerPropertyName() {
        return Stream.of(
                Arguments.of(CATEGORY, 6),
                Arguments.of(TYPE, 25),
                Arguments.of(SEVERITY, 2),
                Arguments.of(FILE_NAME, 43));
    }
}
