package edu.hm.hafner.dashboard.persistence;

import edu.hm.hafner.analysis.Issue;
import edu.hm.hafner.analysis.IssueBuilder;
import edu.hm.hafner.analysis.Report;
import edu.hm.hafner.analysis.Severity;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

/**
 * The {@link Mapper} is handling the mapping from DTO to Entity and vice versa. Enables the conversion from a
 * {@link Report} to a {@link ReportEntity} and vice versa. Enables the conversion from a {@link Issue} to a
 * {@link IssueEntity} and vice versa.
 *
 * @author Deniz Mardin
 */
@Service
class Mapper {
    /**
     * Converts a {@link ReportEntity} to a {@link Report}.
     *
     * @param reportEntity
     *         the {@link ReportEntity}
     *
     * @return the converted {@link Report}
     */
    Report map(final ReportEntity reportEntity) {
        List<Issue> issues = reportEntity.getIssues().stream().map(this::map).collect(Collectors.toList());

        return new ReportBuilder()
                .withToolId(reportEntity.getToolId())
                .withToolName(reportEntity.getToolName())
                .withOriginReportFile(reportEntity.getOriginReportFile())
                .build()
                .addAll(issues);
    }

    /**
     * Converts {@link Report} to a {@link ReportEntity}.
     *
     * @param report
     *         the {@link Report}
     *
     * @return the converted {@link ReportEntity}
     */
    ReportEntity map(final Report report) {
        var issues = report.stream().map(this::map).toList();

        return new ReportEntity.ReportEntityBuilder()
                .setToolId(report.getId())
                .setToolName(report.getName())
                .setOriginReportFile(report.getOriginReportFile())
                .setIssues(issues)
                .build();
    }

    /**
     * Converts a {@link Issue} to a {@link IssueEntity}.
     *
     * @param issue
     *         the {@link Issue}
     *
     * @return the converted {@link IssueEntity}
     */
    IssueEntity map(final Issue issue) {
        return new IssueEntity.Builder()
                .setColumnStart(issue.getColumnStart())
                .setColumnEnd(issue.getColumnEnd())
                .setLineStart(issue.getLineStart())
                .setLineEnd(issue.getLineEnd())
                .setMessage(issue.getMessage())
                .setDescription(issue.getDescription())
                .setCategory(issue.getCategory())
                .setType(issue.getType())
                .setSeverity(issue.getSeverity().getName())
                .setReference(issue.getReference())
                .setOrigin(issue.getOrigin())
                .setOriginName(issue.getOriginName())
                .setModuleName(issue.getModuleName())
                .setPackageName(issue.getPackageName())
                .setFileName(issue.getFileName())
                .setFingerprint(issue.getFingerprint())
                .build();
    }

    /**
     * Converts a {@link IssueEntity} to a {@link Issue}.
     *
     * @param issueEntity
     *         the {@link IssueEntity}
     *
     * @return the converted {@link Issue}
     */
    Issue map(final IssueEntity issueEntity) {
        try (IssueBuilder issueBuilder = new IssueBuilder()) {
            return issueBuilder
                    .setCategory(issueEntity.getCategory())
                    .setColumnEnd(issueEntity.getColumnEnd())
                    .setColumnStart(issueEntity.getColumnStart())
                    .setDescription(issueEntity.getDescription())
                    .setFileName(issueEntity.getFileName())
                    .setFingerprint(issueEntity.getFingerprint())
                    .setLineEnd(issueEntity.getLineEnd())
                    .setLineStart(issueEntity.getLineStart())
                    .setMessage(issueEntity.getMessage())
                    .setModuleName(issueEntity.getModuleName())
                    .setOrigin(issueEntity.getOrigin())
                    .setOriginName(issueEntity.getOriginName())
                    .setPackageName(issueEntity.getPackageName())
                    .setReference(issueEntity.getReference())
                    .setSeverity(Severity.valueOf(issueEntity.getSeverity()))
                    .setType(issueEntity.getType())
                    .build();
        }
    }

    /**
     * Builder for {@link Report} instances to replace direct constructor calls.
     */
    static class ReportBuilder {
        private String toolId = "-";
        private String toolName = "-";
        private String originReportFile = "-";

        /**
         * Sets the ID of the tool.
         *
         * @param id
         * the ID of the tool
         *
         * @return this builder
         */
        ReportBuilder withToolId(final String id) {
            this.toolId = id;
            return this;
        }

        /**
         * Sets the name of the tool.
         *
         * @param name
         * the name of the tool
         *
         * @return this builder
         */
        ReportBuilder withToolName(final String name) {
            this.toolName = name;
            return this;
        }

        /**
         * Sets the origin report file.
         *
         * @param file
         * the origin report file
         *
         * @return this builder
         */
        ReportBuilder withOriginReportFile(final String file) {
            this.originReportFile = file;
            return this;
        }

        /**
         * Builds the {@link Report} instance.
         *
         * @return the created report
         */
        Report build() {
            return new Report(toolId, toolName, originReportFile);
        }
    }
}
