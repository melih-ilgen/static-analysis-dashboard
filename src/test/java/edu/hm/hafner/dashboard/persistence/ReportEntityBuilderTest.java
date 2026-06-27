package edu.hm.hafner.dashboard.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import edu.hm.hafner.dashboard.persistence.ReportEntity.ReportEntityBuilder;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Tests the class {@link ReportEntityBuilder}.
 *
 * @author Ammar El Sadig
 */
class ReportEntityBuilderTest {
    @Test
    void shouldBuildReportEntityWithAllProperties() {
        // Given
        IssueEntity issue = new IssueEntity.Builder()
                .setFileName("Test.java")
                .setMessage("Test message")
                .build();
        List<IssueEntity> issues = List.of(issue);

        ReportEntityBuilder builder = new ReportEntityBuilder();

        // When
        ReportEntity entity = builder.setToolId("pmd")
                .setToolName("PMD")
                .setOriginReportFile("pmd.xml")
                .setIssues(issues)
                .build();

        // Then
        assertThat(entity.getToolId()).isEqualTo("pmd");
        assertThat(entity.getToolName()).isEqualTo("PMD");
        assertThat(entity.getOriginReportFile()).isEqualTo("pmd.xml");
        assertThat(entity.getIssues()).containsExactly(issue);
    }

    @Test
    void shouldBuildReportEntityWithDefaultValues() {
        // Given
        ReportEntityBuilder builder = new ReportEntityBuilder();

        // When
        ReportEntity entity = builder.build();

        // Then
        assertThat(entity.getToolId()).isEmpty();
        assertThat(entity.getToolName()).isEmpty();
        assertThat(entity.getOriginReportFile()).isEmpty();
        assertThat(entity.getIssues()).isEmpty();
    }

    @Test
    @SuppressWarnings("NullAway")
    void shouldThrowExceptionIfPropertiesAreNull() {
        // Given
        ReportEntityBuilder builder = new ReportEntityBuilder();

        // When & Then
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> builder.setToolId(null))
                .withMessage("toolId must not be null.");

        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> builder.setToolName(null))
                .withMessage("toolName must not be null.");

        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> builder.setOriginReportFile(null))
                .withMessage("originReportFile must not be null.");

        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> builder.setIssues(null))
                .withMessage("issues must not be null.");
    }
}
