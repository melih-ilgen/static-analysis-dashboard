package edu.hm.hafner.dashboard.persistence;

import static org.assertj.core.api.Assertions.*;

import edu.hm.hafner.analysis.Issue;
import edu.hm.hafner.analysis.IssueBuilder;
import edu.hm.hafner.analysis.Report;
import edu.hm.hafner.analysis.Severity;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.Test;

/**
 * Tests the class {@link Mapper} for {@link Report} instances.
 *
 * @author Michael Schmid
 */
class ReportMapperTest {
    private static final IssueBuilder BUILDER = new IssueBuilder();
    private static final Issue HIGH = BUILDER.setMessage("issue-1")
            .setFileName("file-1")
            .setSeverity(Severity.WARNING_HIGH)
            .build();
    private static final Issue NORMAL_1 = BUILDER.setMessage("issue-2")
            .setFileName("file-1")
            .setSeverity(Severity.WARNING_NORMAL)
            .build();
    private static final Issue NORMAL_2 = BUILDER.setMessage("issue-3")
            .setFileName("file-1")
            .setSeverity(Severity.WARNING_NORMAL)
            .build();
    private static final Issue LOW_2_A = BUILDER.setMessage("issue-4")
            .setFileName("file-2")
            .setSeverity(Severity.WARNING_LOW)
            .build();
    private static final Issue LOW_2_B = BUILDER.setMessage("issue-5")
            .setFileName("file-2")
            .setSeverity(Severity.WARNING_LOW)
            .build();
    private static final Issue LOW_FILE_3 = BUILDER.setMessage("issue-6")
            .setFileName("file-3")
            .setSeverity(Severity.WARNING_LOW)
            .build();

    private static final String ID = "id";

    private static final Report REPORT =
            new Report(ID, "Name", "-").addAll(HIGH, NORMAL_1, NORMAL_2, LOW_2_A, LOW_2_B, LOW_FILE_3);

    @Test
    void mapIssuesToReportEntity() {
        var mapper = new Mapper();

        var result = mapper.map(REPORT);

        var softly = new SoftAssertions();
        assertIssuesAndEntityEqual(softly, result);
        softly.assertAll();
    }

    @Test
    void issuesRoundTrip() {
        var mapper = new Mapper();

        var entity = mapper.map(REPORT);

        var softly = new SoftAssertions();
        assertIssuesAndEntityEqual(softly, entity);

        var result = mapper.map(entity);

        assertRoundTrip(softly, result);
        softly.assertAll();
    }

    private void assertIssuesAndEntityEqual(final SoftAssertions softly, final ReportEntity entity) {
        softly.assertThat(entity.getToolName()).isEqualTo(REPORT.getName());
        softly.assertThat(entity.getOriginReportFile()).isEqualTo(REPORT.getOriginReportFile());
    }

    private void assertRoundTrip(final SoftAssertions softly, final Report result) {
        softly.assertThat(result.getName()).isEqualTo(REPORT.getName());
        softly.assertThat(result.getSizeOf(Severity.WARNING_LOW)).isEqualTo(REPORT.getSizeOf(Severity.WARNING_LOW));
        softly.assertThat(result.getSizeOf(Severity.WARNING_NORMAL))
                .isEqualTo(REPORT.getSizeOf(Severity.WARNING_NORMAL));
        softly.assertThat(result.getSizeOf(Severity.WARNING_HIGH)).isEqualTo(REPORT.getSizeOf(Severity.WARNING_HIGH));
        softly.assertThat(result.stream().count()).isEqualTo(REPORT.stream().count());

        assertThat(result.get(0))
                .usingRecursiveComparison()
                .ignoringFields("id")
                .isEqualTo(REPORT.get(0));
    }
}
