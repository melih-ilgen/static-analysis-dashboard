package edu.hm.hafner.dashboard.persistence;

import static org.assertj.core.api.Assertions.*;

import edu.hm.hafner.analysis.Issue;
import edu.hm.hafner.analysis.IssueBuilder;
import edu.hm.hafner.analysis.Report;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;

@DataJpaTest
@EntityScan(basePackages = "edu.hm.hafner.dashboard.persistence")
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@Import({DefaultEntityService.class, Mapper.class})
class EntityServiceITest {
    @Autowired
    private EntityService service;

    @Autowired
    private IssueRepository issueRepository;

    @Autowired
    private ReportRepository reportRepository;

    private static final int FIRST_ID = 1;
    private static final int UNUSED_ID = 2;

    private static final Report REPORT = new Mapper.ReportBuilder()
            .withToolId("reportID")
            .withToolName("reportOne")
            .withOriginReportFile("origin")
            .build();
    private static final IssueBuilder ISSUE_BUILDER = new IssueBuilder();
    private static final Issue ISSUE =
            ISSUE_BUILDER.setLineStart(FIRST_ID).setLineEnd(4).build();

    @BeforeEach
    void setUp() {
        issueRepository.deleteAll();
        reportRepository.deleteAll();
    }

    @Test
    void shouldVerifyInsertionOfReportsAndIssuesIntoTheDatabase() {
        assertThat(service.selectAllReports()).isEmpty();
        assertThat(service.selectAllIssues()).isEmpty();

        service.insert(REPORT);
        service.insert(ISSUE);

        assertThat(service.selectAllReports()).hasSize(FIRST_ID);
        assertThat(service.selectAllReports()).containsOnly(REPORT);
        assertThat(service.selectAllIssues()).hasSize(FIRST_ID);
        assertThat(service.selectAllIssues()).containsOnly(ISSUE);
    }

    @Test
    void shouldVerifySelectionOfAReportOrAnIssueById() {
        var report = service.insert(REPORT);
        var issue = service.insert(ISSUE);

        assertThat(service.selectReport(FIRST_ID)).contains(report);
        assertThat(service.selectIssue(FIRST_ID)).contains(issue);

        assertThat(service.selectReport(UNUSED_ID)).isEmpty();
        assertThat(service.selectIssue(UNUSED_ID)).isEmpty();
    }

    @Test
    void shouldVerifySelectionOfAReportByToolIdAndOriginReportFile() {
        var report = service.insert(REPORT);

        assertThat(service.selectReportByToolIdAndOriginReportFile("reportID", "origin"))
                .contains(report);
        assertThat(service.selectReportByToolIdAndOriginReportFile("someId", "someOrigin"))
                .isEmpty();
    }

    @Test
    void shouldVerifyFindAllReferences() {
        assertThat(service.findAllReferences()).isEmpty();

        service.insert(REPORT);
        service.insert(new Mapper.ReportBuilder()
                .withToolId("reportId2")
                .withToolName("report2")
                .build());
        assertThat(service.findAllReferences()).containsExactlyInAnyOrder("origin", "-");
    }

    @Test
    void shouldCoverAllSwitchBranchesAndAllLogic() {
        service.insert(REPORT);
        String toolId = REPORT.getId();
        String fileName = REPORT.getOriginReportFile();

        try (IssueBuilder builder = new IssueBuilder()) {
            builder.setOrigin(toolId).setReference(fileName);

            service.insert(builder.setCategory("Design")
                    .setSeverity(edu.hm.hafner.analysis.Severity.WARNING_NORMAL)
                    .setType("")
                    .setFileName("-")
                    .setMessage("cat")
                    .build());

            service.insert(builder.setCategory("Other1")
                    .setSeverity(edu.hm.hafner.analysis.Severity.WARNING_HIGH)
                    .setType("")
                    .setFileName("-")
                    .setMessage("sev")
                    .build());

            service.insert(builder.setCategory("Other2")
                    .setSeverity(edu.hm.hafner.analysis.Severity.WARNING_NORMAL)
                    .setType("Complexity")
                    .setFileName("-")
                    .setMessage("type")
                    .build());

            service.insert(builder.setCategory("Other3")
                    .setSeverity(edu.hm.hafner.analysis.Severity.WARNING_NORMAL)
                    .setType("")
                    .setFileName("Unique.java")
                    .setMessage("file")
                    .build());
        }

        assertThat(service.selectIssuesByProperty(toolId, fileName, "category", "Design"))
                .hasSize(1)
                .extracting("message")
                .containsExactly("cat");

        assertThat(service.selectIssuesByProperty(toolId, fileName, "severity", "HIGH"))
                .hasSize(1)
                .extracting("message")
                .containsExactly("sev");

        assertThat(service.selectIssuesByProperty(toolId, fileName, "type", "Complexity"))
                .hasSize(1)
                .extracting("message")
                .containsExactly("type");

        assertThat(service.selectIssuesByProperty(toolId, fileName, "file", "Unique.java"))
                .hasSize(1)
                .extracting("message")
                .containsExactly("file");

        assertThat(service.selectIssuesByProperty(toolId, fileName, "unknown", ""))
                .hasSize(4);

        assertThat(service.selectIssuesByProperty("", "", "all", "")).hasSize(4);
    }
}
