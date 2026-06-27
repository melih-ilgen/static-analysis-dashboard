package edu.hm.hafner.dashboard.persistence;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import edu.hm.hafner.analysis.Issue;
import edu.hm.hafner.analysis.IssueBuilder;
import edu.hm.hafner.analysis.Report;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Tests the class {@link DefaultEntityService}.
 *
 * @author Michael Schmid
 */
class DefaultEntityServiceTest {
    private static final Mapper MAPPER = new Mapper();
    private static final int EXAMPLE_UUID = 1234;
    private static final String EXAMPLE_ORIGIN = "origin";
    private static final String EXAMPLE_REFERENCE = "1";

    private static final Report REPORT = new Mapper.ReportBuilder().build();
    private static final IssueBuilder ISSUE_BUILDER = new IssueBuilder();
    private static final Issue FIRST_ISSUE = ISSUE_BUILDER.setLineStart(1).build();
    private static final Issue SECOND_ISSUE = ISSUE_BUILDER.setLineStart(2).build();

    static {
        REPORT.setOrigin(EXAMPLE_ORIGIN, EXAMPLE_REFERENCE);
        REPORT.add(FIRST_ISSUE);
        REPORT.add(SECOND_ISSUE);
    }

    @Test
    void shouldReturnSelectedIssue() {
        var issueRepository = mock(IssueRepository.class);
        var service = createEntityService(issueRepository);

        assertThat(service.selectIssue(EXAMPLE_UUID)).isNotPresent();

        when(issueRepository.findById(EXAMPLE_UUID)).thenReturn(Optional.of(MAPPER.map(FIRST_ISSUE)));

        assertThat(service.selectIssue(EXAMPLE_UUID)).isPresent().contains(FIRST_ISSUE);
    }

    @Test
    void insertIssueShouldReturnCopyOfIssue() {
        var issueRepository = mock(IssueRepository.class);
        var service = createEntityService(issueRepository);

        var entity = MAPPER.map(FIRST_ISSUE);
        when(issueRepository.save(entity)).thenReturn(entity);

        var issue = service.insert(FIRST_ISSUE);

        assertThat(issue).isEqualTo(FIRST_ISSUE);
    }

    @Test
    void shouldReturnSelectedReport() {
        var issueRepository = mock(IssueRepository.class);
        var reportRepository = mock(ReportRepository.class);
        var service = createEntityService(issueRepository, reportRepository);

        assertThat(service.selectReport(EXAMPLE_UUID)).isNotPresent();

        when(reportRepository.findById(EXAMPLE_UUID)).thenReturn(Optional.of(MAPPER.map(REPORT)));

        assertThat(service.selectReport(EXAMPLE_UUID)).isPresent().contains(REPORT);
    }

    @Test
    void selectReportByPropertiesShouldReturnAReport() {
        var issueRepository = mock(IssueRepository.class);
        var reportRepository = mock(ReportRepository.class);
        var service = createEntityService(issueRepository, reportRepository);

        var id = "id";
        var file = "file";
        when(reportRepository.findByToolIdAndOriginReportFile(id, file)).thenReturn(Optional.of(MAPPER.map(REPORT)));

        var optionalResult = service.selectReportByToolIdAndOriginReportFile(id, file);

        assertThat(optionalResult).isPresent().contains(REPORT);
    }

    @Test
    void insertNotExistingIssues() {
        var issueRepository = mock(IssueRepository.class);
        var reportRepository = mock(ReportRepository.class);
        var service = createEntityService(issueRepository, reportRepository);
        when(issueRepository.findById(1)).thenReturn(Optional.of(MAPPER.map(FIRST_ISSUE)));

        var entity = MAPPER.map(REPORT);
        when(reportRepository.save(entity)).thenReturn(entity);

        var saved = service.insert(REPORT);
        assertThat(saved).isEqualTo(REPORT);

        verify(reportRepository, times(1)).save(entity);

        verifyNoMoreInteractions(reportRepository);
        verifyNoMoreInteractions(issueRepository);
    }

    @Test
    void shouldSelectAllIssues() {
        var repository = mock(IssueRepository.class);

        var service = createEntityService(repository);

        assertThat(service.selectAllIssues()).isEmpty();

        when(repository.findAll()).thenReturn(List.of(MAPPER.map(FIRST_ISSUE), MAPPER.map(SECOND_ISSUE)));

        assertThat(service.selectAllIssues()).containsExactlyInAnyOrder(FIRST_ISSUE, SECOND_ISSUE);

        service.deleteAllIssues();

        verify(repository).deleteAll();
    }

    @Test
    void shouldSelectAllReports() {
        var repository = mock(ReportRepository.class);

        var service = createEntityService(mock(IssueRepository.class), repository);

        assertThat(service.selectAllReports()).isEmpty();

        when(repository.findAll()).thenReturn(List.of(MAPPER.map(REPORT)));

        assertThat(service.selectAllReports()).containsExactlyInAnyOrder(REPORT);

        service.deleteAllReports();

        verify(repository).deleteAll();
    }

    @ParameterizedTest(name = "Branch {0} should call correct repository method")
    @CsvSource({"category, category", "severity, severity", "type, type", "file, file", "unknown, default", "all, all"})
    void shouldCallCorrectRepositoryMethodBasedOnProperty(final String property, final String expectedBranch) {
        var repository = mock(IssueRepository.class);
        var service =
                new DefaultEntityService(repository, mock(ReportRepository.class), MAPPER, mock(EntityManager.class));

        String toolId = "pmd";
        String originFileName = "ref123";
        String value = "testValue";
        var entityList = List.of(MAPPER.map(FIRST_ISSUE));

        Map<String, Runnable> setups = Map.of(
                "all", () -> when(repository.findAll()).thenReturn(entityList),
                "category",
                        () -> when(repository.findAllByOriginAndReferenceAndCategory(toolId, originFileName, value))
                                .thenReturn(entityList),
                "severity",
                        () -> when(repository.findAllByOriginAndReferenceAndSeverity(toolId, originFileName, value))
                                .thenReturn(entityList),
                "type",
                        () -> when(repository.findAllByOriginAndReferenceAndType(toolId, originFileName, value))
                                .thenReturn(entityList),
                "file",
                        () -> when(repository.findAllByOriginAndReferenceAndFileName(toolId, originFileName, value))
                                .thenReturn(entityList),
                "default",
                        () -> when(repository.findAllByOriginAndReference(toolId, originFileName))
                                .thenReturn(entityList));

        Objects.requireNonNull(setups.getOrDefault(expectedBranch, setups.get("default")))
                .run();
        // When
        var result = service.selectIssuesByProperty(toolId, originFileName, property, value);

        // Then
        assertThat(result).containsExactly(FIRST_ISSUE);

        Map<String, Runnable> verifications = Map.of(
                "all", () -> verify(repository).findAll(),
                "category",
                        () -> verify(repository).findAllByOriginAndReferenceAndCategory(toolId, originFileName, value),
                "severity",
                        () -> verify(repository).findAllByOriginAndReferenceAndSeverity(toolId, originFileName, value),
                "type", () -> verify(repository).findAllByOriginAndReferenceAndType(toolId, originFileName, value),
                "file", () -> verify(repository).findAllByOriginAndReferenceAndFileName(toolId, originFileName, value),
                "default", () -> verify(repository).findAllByOriginAndReference(toolId, originFileName));

        Objects.requireNonNull(verifications.getOrDefault(expectedBranch, verifications.get("default")))
                .run();
    }

    @Test
    void shouldCallFindAllIfToolAndOriginAreBothEmpty() {
        var repository = mock(IssueRepository.class);
        var service =
                new DefaultEntityService(repository, mock(ReportRepository.class), MAPPER, mock(EntityManager.class));

        service.selectIssuesByProperty("", "", "category", "value");

        verify(repository).findAll();
    }

    @Test
    void shouldFallThroughToSwitchIfOnlyToolIsEmpty() {
        var repository = mock(IssueRepository.class);
        var service =
                new DefaultEntityService(repository, mock(ReportRepository.class), MAPPER, mock(EntityManager.class));

        service.selectIssuesByProperty("", "ref", "category", "value");

        verify(repository).findAllByOriginAndReferenceAndCategory("", "ref", "value");
    }

    private EntityService createEntityService(final IssueRepository issueRepository) {
        return new DefaultEntityService(
                issueRepository, mock(ReportRepository.class), MAPPER, mock(EntityManager.class));
    }

    private EntityService createEntityService(
            final IssueRepository issueRepository, final ReportRepository reportRepository) {
        return new DefaultEntityService(issueRepository, reportRepository, MAPPER, mock(EntityManager.class));
    }
}
