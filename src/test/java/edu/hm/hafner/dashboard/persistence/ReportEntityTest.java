package edu.hm.hafner.dashboard.persistence;

import static org.assertj.core.api.Assertions.*;

import java.util.List;
import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Test;

class ReportEntityTest {
    private static final IssueEntity RED = new IssueEntity(1, 0, 0, 0, "", "", "", "", "", "", "", "", "", "", "", "");
    private static final IssueEntity BLUE = new IssueEntity(0, 0, 0, 0, "", "", "", "", "", "", "", "", "", "", "", "");

    @Test
    void shouldAdhereToEquals() {
        EqualsVerifier.forClass(ReportEntity.class)
                .withPrefabValues(IssueEntity.class, RED, BLUE)
                .verify();
    }

    @Test
    void shouldMapProperties() {
        var issues = List.of(RED, BLUE);
        var report = createReport(issues);

        assertThat(report.getToolId()).isEqualTo("id");
        assertThat(report.getToolName()).isEqualTo("name");
        assertThat(report.getOriginReportFile()).isEqualTo("origin");
        assertThat(report.getIssues()).isEqualTo(issues);

        var other = createReport(issues);
        assertThat(report).isEqualTo(other);
        assertThat(report.getId()).isEqualTo(other.getId()).isEqualTo(0);

        var withCustomId = new ReportEntity(100);

        assertThat(withCustomId.getId()).isEqualTo(100);
    }

    private ReportEntity createReport(final List<IssueEntity> issues) {
        return new ReportEntity.ReportEntityBuilder()
                .setToolId("id")
                .setToolName("name")
                .setOriginReportFile("origin")
                .setIssues(issues)
                .build();
    }
}
