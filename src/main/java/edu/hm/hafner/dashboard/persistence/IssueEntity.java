package edu.hm.hafner.dashboard.persistence;

import edu.hm.hafner.analysis.Issue;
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
 * @author Melih Ilgen
 */
@Entity
@Table(name = "issues")
@SuppressWarnings({"PMD.DataClass", "JpaObjectClassSignatureInspection"})
class IssueEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private final int id;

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

    /**
     * JPA standard constructor. Required by Hibernate to instantiate entities.
     * Uses the Builder to initialize all default values.
     */
    IssueEntity() {
        this(new Builder());
    }

    /**
     * Creates a new {@link IssueEntity} using the specified {@link Builder}.
     *
     * @param builder the builder containing the properties
     */
    private IssueEntity(final Builder builder) {
        this.id = builder.id;
        this.category = builder.category;
        this.columnStart = builder.columnStart;
        this.columnEnd = builder.columnEnd;
        this.description = builder.description;
        this.fileName = builder.fileName;
        this.fingerprint = builder.fingerprint;
        this.lineStart = builder.lineStart;
        this.lineEnd = builder.lineEnd;
        this.message = builder.message;
        this.moduleName = builder.moduleName;
        this.origin = builder.origin;
        this.originName = builder.originName;
        this.packageName = builder.packageName;
        this.reference = builder.reference;
        this.severity = builder.severity;
        this.type = builder.type;
    }

    int getId() {
        return id;
    }

    String getCategory() {
        return category;
    }

    int getColumnStart() {
        return columnStart;
    }

    int getColumnEnd() {
        return columnEnd;
    }

    String getDescription() {
        return description;
    }

    String getFileName() {
        return fileName;
    }

    String getFingerprint() {
        return fingerprint;
    }

    int getLineStart() {
        return lineStart;
    }

    int getLineEnd() {
        return lineEnd;
    }

    String getMessage() {
        return message;
    }

    String getModuleName() {
        return moduleName;
    }

    String getOrigin() {
        return origin;
    }

    String getOriginName() {
        return originName;
    }

    String getPackageName() {
        return packageName;
    }

    String getReference() {
        return reference;
    }

    String getSeverity() {
        return severity;
    }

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
        IssueEntity that = (IssueEntity) o;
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
        return Objects.hash(
                category,
                columnStart,
                columnEnd,
                description,
                fileName,
                fingerprint,
                lineStart,
                lineEnd,
                message,
                moduleName,
                origin,
                originName,
                packageName,
                reference,
                severity,
                type);
    }

    /**
     * Builder to create new {@link IssueEntity} instances.
     */
    @SuppressWarnings("PMD.TooManyFields")
    static class Builder {
        private int id;
        private String category = StringUtils.EMPTY;
        private int columnStart;
        private int columnEnd;
        private String description = StringUtils.EMPTY;
        private String fileName = StringUtils.EMPTY;
        private String fingerprint = StringUtils.EMPTY;
        private int lineStart;
        private int lineEnd;
        private String message = StringUtils.EMPTY;
        private String moduleName = StringUtils.EMPTY;
        private String origin = StringUtils.EMPTY;
        private String originName = StringUtils.EMPTY;
        private String packageName = StringUtils.EMPTY;
        private String reference = StringUtils.EMPTY;
        private String severity = StringUtils.EMPTY;
        private String type = StringUtils.EMPTY;

        Builder setId(final int id) {
            this.id = id;
            return this;
        }

        Builder setCategory(final String category) {
            this.category = Objects.requireNonNull(category);
            return this;
        }

        Builder setColumnStart(final int columnStart) {
            this.columnStart = columnStart;
            return this;
        }

        Builder setColumnEnd(final int columnEnd) {
            this.columnEnd = columnEnd;
            return this;
        }

        Builder setDescription(final String description) {
            this.description = Objects.requireNonNull(description);
            return this;
        }

        Builder setFileName(final String fileName) {
            this.fileName = Objects.requireNonNull(fileName);
            return this;
        }

        Builder setFingerprint(final String fingerprint) {
            this.fingerprint = Objects.requireNonNull(fingerprint);
            return this;
        }

        Builder setLineStart(final int lineStart) {
            this.lineStart = lineStart;
            return this;
        }

        Builder setLineEnd(final int lineEnd) {
            this.lineEnd = lineEnd;
            return this;
        }

        Builder setMessage(final String message) {
            this.message = Objects.requireNonNull(message);
            return this;
        }

        Builder setModuleName(final String moduleName) {
            this.moduleName = Objects.requireNonNull(moduleName);
            return this;
        }

        Builder setOrigin(final String origin) {
            this.origin = Objects.requireNonNull(origin);
            return this;
        }

        Builder setOriginName(final String originName) {
            this.originName = Objects.requireNonNull(originName);
            return this;
        }

        Builder setPackageName(final String packageName) {
            this.packageName = Objects.requireNonNull(packageName);
            return this;
        }

        Builder setReference(final String reference) {
            this.reference = Objects.requireNonNull(reference);
            return this;
        }

        Builder setSeverity(final String severity) {
            this.severity = Objects.requireNonNull(severity);
            return this;
        }

        Builder setType(final String type) {
            this.type = Objects.requireNonNull(type);
            return this;
        }

        /**
         * Builds the {@link IssueEntity} by passing the builder to the private constructor.
         *
         * @return the created entity
         */
        IssueEntity build() {
            if (lineStart < 0 || lineEnd < 0 || columnStart < 0 || columnEnd < 0) {
                throw new IllegalStateException("Line and column parameters coordinates cannot be negative.");
            }
            if (lineStart > lineEnd && lineEnd != 0) {
                throw new IllegalStateException("Line start cannot be greater than line end.");
            }

            return new IssueEntity(this);
        }
    }
}
