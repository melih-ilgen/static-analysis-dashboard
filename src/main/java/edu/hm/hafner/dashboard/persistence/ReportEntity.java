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
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.apache.commons.lang3.StringUtils;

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

    private ReportEntity(final ReportEntityBuilder builder) {
        this.toolId = builder.toolId;
        this.toolName = builder.toolName;
        this.originReportFile = builder.originReportFile;
        this.issues = List.copyOf(builder.issues);
    }

    /**
     * Creates a new empty instance of {@link ReportEntity}. This constructor is required by JPA, you must not use it
     * in application code.
     */
    ReportEntity() {
        this(new ReportEntityBuilder());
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

    /**
     * Builder to create new {@link ReportEntity} instances.
     * Uses the fluent interface pattern to replace the telescopic constructor.
     */
    static class ReportEntityBuilder {
        private String toolId = StringUtils.EMPTY;
        private String toolName = StringUtils.EMPTY;
        private String originReportFile = StringUtils.EMPTY;
        private List<IssueEntity> issues = new ArrayList<>();

        ReportEntityBuilder setToolId(final String toolId) {
            this.toolId = Objects.requireNonNull(toolId, "toolId must not be null.");
            return this;
        }

        ReportEntityBuilder setToolName(final String toolName) {
            this.toolName = Objects.requireNonNull(toolName, "toolName must not be null.");
            return this;
        }

        ReportEntityBuilder setOriginReportFile(final String originReportFile) {
            this.originReportFile = Objects.requireNonNull(originReportFile, "originReportFile must not be null.");
            return this;
        }

        ReportEntityBuilder setIssues(final List<IssueEntity> issues) {
            Objects.requireNonNull(issues, "issues must not be null.");
            this.issues = new ArrayList<>(issues);
            return this;
        }

        ReportEntity build() {
            return new ReportEntity(this);
        }
    }
}
