package edu.hm.hafner.dashboard.persistence;

import edu.hm.hafner.analysis.Issue;
import edu.hm.hafner.util.VisibleForTesting;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.Objects;
import org.apache.commons.lang3.StringUtils;

/**
 * POJO to store an {@link Issue} in the database.
 *
 * @author Deniz Mardin
 */
@Entity
@Table(name = "issues")
@SuppressWarnings({"JpaObjectClassSignatureInspection", "PMD.DataClass"})
final class IssueEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private final String category;
    private final int columnStart;
    private final int columnEnd;
    private final String description;
    private final String fileName;
    private final String fingerprint;
    private final int lineStart;
    private final int lineEnd;

    @Column(length = 1024)
    private final String message;

    private final String moduleName;
    private final String origin;
    private final String originName;
    private final String packageName;
    private final String reference;
    private final String severity;
    private final String type;

    @SuppressWarnings("checkstyle:ParameterNumber")
    IssueEntity(
            final int columnStart,
            final int columnEnd,
            final int lineStart,
            final int lineEnd,
            final String category,
            final String description,
            final String fileName,
            final String fingerprint,
            final String message,
            final String moduleName,
            final String origin,
            final String originName,
            final String packageName,
            final String reference,
            final String severity,
            final String type) {
        this.category = category;
        this.columnStart = columnStart;
        this.columnEnd = columnEnd;
        this.description = description;
        this.fileName = fileName;
        this.fingerprint = fingerprint;
        this.lineStart = lineStart;
        this.lineEnd = lineEnd;
        this.message = message;
        this.moduleName = moduleName;
        this.origin = origin;
        this.originName = originName;
        this.packageName = packageName;
        this.reference = reference;
        this.severity = severity;
        this.type = type;
    }

    /**
     * Creates a new empty instance of {@link IssueEntity}. This constructor is required by JPA, you must not use it in
     * application code.
     */
    IssueEntity() {
        this(
                0,
                0,
                0,
                0,
                StringUtils.EMPTY,
                StringUtils.EMPTY,
                StringUtils.EMPTY,
                StringUtils.EMPTY,
                StringUtils.EMPTY,
                StringUtils.EMPTY,
                StringUtils.EMPTY,
                StringUtils.EMPTY,
                StringUtils.EMPTY,
                StringUtils.EMPTY,
                StringUtils.EMPTY,
                StringUtils.EMPTY);
    }

    @VisibleForTesting
    IssueEntity(final int customId) {
        this();

        this.id = customId;
    }

    /**
     * Returns the ID of the {@link IssueEntity}.
     *
     * @return the ID
     */
    int getId() {
        return id;
    }

    /**
     * Returns the category of the {@link IssueEntity}.
     *
     * @return the category
     */
    String getCategory() {
        return category;
    }

    /**
     * Returns the end of the column for the {@link IssueEntity}.
     *
     * @return the end of the column
     */
    int getColumnEnd() {
        return columnEnd;
    }

    /**
     * Returns the start of the column for the {@link IssueEntity}.
     *
     * @return the start of the column
     */
    int getColumnStart() {
        return columnStart;
    }

    /**
     * Returns the description for the {@link IssueEntity}.
     *
     * @return the description
     */
    String getDescription() {
        return description;
    }

    /**
     * Returns the file name of the {@link IssueEntity}.
     *
     * @return the file name
     */
    String getFileName() {
        return fileName;
    }

    /**
     * Returns the fingerprint of the {@link IssueEntity}.
     *
     * @return the fingerprint
     */
    String getFingerprint() {
        return fingerprint;
    }

    /**
     * Returns the end of line for the {@link IssueEntity}.
     *
     * @return the end of the line
     */
    int getLineEnd() {
        return lineEnd;
    }

    /**
     * Returns the start of the line for the {@link IssueEntity}.
     *
     * @return the start of the line
     */
    int getLineStart() {
        return lineStart;
    }

    /**
     * Returns the message of the {@link IssueEntity}.
     *
     * @return the message
     */
    String getMessage() {
        return message;
    }

    /**
     * Returns the module name of the {@link IssueEntity}.
     *
     * @return the module name
     */
    String getModuleName() {
        return moduleName;
    }

    /**
     * Returns the origin of the {@link IssueEntity}.
     *
     * @return the origin
     */
    String getOrigin() {
        return origin;
    }

    /**
     * Returns the name of the origin of the {@link IssueEntity}.
     *
     * @return the origin name
     */
    String getOriginName() {
        return originName;
    }

    /**
     * Returns the package name of the {@link IssueEntity}.
     *
     * @return the package
     */
    String getPackageName() {
        return packageName;
    }

    /**
     * Returns the reference of the {@link IssueEntity}.
     *
     * @return the reference
     */
    String getReference() {
        return reference;
    }

    /**
     * Returns the severity of the {@link IssueEntity}.
     *
     * @return the severity
     */
    String getSeverity() {
        return severity;
    }

    /**
     * Returns the type of the {@link IssueEntity}.
     *
     * @return the type
     */
    String getType() {
        return type;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        var that = (IssueEntity) o;
        return columnStart == that.columnStart
                && columnEnd == that.columnEnd
                && lineStart == that.lineStart
                && lineEnd == that.lineEnd
                && Objects.equals(category, that.category)
                && Objects.equals(description, that.description)
                && Objects.equals(fileName, that.fileName)
                && Objects.equals(fingerprint, that.fingerprint)
                && Objects.equals(message, that.message)
                && Objects.equals(moduleName, that.moduleName)
                && Objects.equals(origin, that.origin)
                && Objects.equals(originName, that.originName)
                && Objects.equals(packageName, that.packageName)
                && Objects.equals(reference, that.reference)
                && Objects.equals(severity, that.severity)
                && Objects.equals(type, that.type);
    }

    @Override
    public int hashCode() {
        int result = Objects.hashCode(category);
        result = 31 * result + columnStart;
        result = 31 * result + columnEnd;
        result = 31 * result + Objects.hashCode(description);
        result = 31 * result + Objects.hashCode(fileName);
        result = 31 * result + Objects.hashCode(fingerprint);
        result = 31 * result + lineStart;
        result = 31 * result + lineEnd;
        result = 31 * result + Objects.hashCode(message);
        result = 31 * result + Objects.hashCode(moduleName);
        result = 31 * result + Objects.hashCode(origin);
        result = 31 * result + Objects.hashCode(originName);
        result = 31 * result + Objects.hashCode(packageName);
        result = 31 * result + Objects.hashCode(reference);
        result = 31 * result + Objects.hashCode(severity);
        result = 31 * result + Objects.hashCode(type);
        return result;
    }
}
