package edu.hm.hafner.dashboard.persistence;

import edu.hm.hafner.analysis.Report;
import edu.hm.hafner.util.VisibleForTesting;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.List;
import java.util.Objects;

/**
 * POJO to store a {@link Report} in the database.
 */
@Entity
@Table(name = "report")
@SuppressWarnings({"PMD.DataClass", "JpaObjectClassSignatureInspection"})
final class ReportEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private final String toolId;
    private final String toolName;
    private final String originReportFile;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "report_id")
    private final List<IssueEntity> issues;

    ReportEntity(
            final String toolId, final String toolName, final String originReportFile, final List<IssueEntity> issues) {
        this.toolId = toolId;
        this.toolName = toolName;
        this.originReportFile = originReportFile;
        this.issues = List.copyOf(issues);
    }

    /**
     * Creates a new empty instance of {@link ReportEntity}. This constructor is required by JPA, you must not use it
     * in application code.
     */
    ReportEntity() {
        this("", "", "", List.of());
    }

    @VisibleForTesting
    ReportEntity(final int customId) {
        this();

        this.id = customId;
    }

    /**
     * Returns the ID of this {@link Report}.
     *
     * @return the ID
     */
    int getId() {
        return id;
    }

    /**
     * Returns the ID of the tool that created this {@link Report}.
     *
     * @return the tool ID
     */
    String getToolId() {
        return toolId;
    }

    /**
     * Returns the name of the tool that created this {@link Report}.
     *
     * @return the tool name
     */
    String getToolName() {
        return toolName;
    }

    /**
     * Returns the name of the analysis report file.
     *
     * @return the analysis report file name
     */
    String getOriginReportFile() {
        return originReportFile;
    }

    /**
     * Returns the issues of the {@link ReportEntity}.
     *
     * @return the issues
     */
    List<IssueEntity> getIssues() {
        return issues;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        var that = (ReportEntity) o;
        return Objects.equals(toolId, that.toolId)
                && Objects.equals(toolName, that.toolName)
                && Objects.equals(originReportFile, that.originReportFile)
                && Objects.equals(issues, that.issues);
    }

    @Override
    public int hashCode() {
        int result = Objects.hashCode(toolId);
        result = 31 * result + Objects.hashCode(toolName);
        result = 31 * result + Objects.hashCode(originReportFile);
        result = 31 * result + Objects.hashCode(issues);
        return result;
    }
}
