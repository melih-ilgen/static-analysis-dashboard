package edu.hm.hafner.dashboard.persistence;

import org.apache.commons.lang3.StringUtils;

/**
 * Builder to create new {@link IssueEntity} instances.
 * Uses the fluent interface pattern to replace the telescopic constructor.
 *
 * @author Melih Ilgen
 */
@SuppressWarnings("PMD.TooManyFields")
class IssueEntityBuilder {
    private int columnStart;
    private int columnEnd;
    private int lineStart;
    private int lineEnd;
    private String message = StringUtils.EMPTY;
    private String description = StringUtils.EMPTY;
    private String category = StringUtils.EMPTY;
    private String type = StringUtils.EMPTY;
    private String severity = StringUtils.EMPTY;
    private String reference = StringUtils.EMPTY;
    private String origin = StringUtils.EMPTY;
    private String originName = StringUtils.EMPTY;
    private String moduleName = StringUtils.EMPTY;
    private String packageName = StringUtils.EMPTY;
    private String fileName = StringUtils.EMPTY;
    private String fingerprint = StringUtils.EMPTY;

    /**
     * Sets the starting column of the issue.
     *
     * @param columnStart the column start
     * @return this builder
     */
    IssueEntityBuilder setColumnStart(final int columnStart) {
        this.columnStart = columnStart;
        return this;
    }

    /**
     * Sets the ending column of the issue.
     *
     * @param columnEnd the column end
     * @return this builder
     */
    IssueEntityBuilder setColumnEnd(final int columnEnd) {
        this.columnEnd = columnEnd;
        return this;
    }

    /**
     * Sets the starting line of the issue.
     *
     * @param lineStart the line start
     * @return this builder
     */
    IssueEntityBuilder setLineStart(final int lineStart) {
        this.lineStart = lineStart;
        return this;
    }

    /**
     * Sets the ending line of the issue.
     *
     * @param lineEnd the line end
     * @return this builder
     */
    IssueEntityBuilder setLineEnd(final int lineEnd) {
        this.lineEnd = lineEnd;
        return this;
    }

    /**
     * Sets the detailed message of the issue.
     *
     * @param message the message
     * @return this builder
     */
    IssueEntityBuilder setMessage(final String message) {
        this.message = message;
        return this;
    }

    /**
     * Sets the description of the issue.
     *
     * @param description the description
     * @return this builder
     */
    IssueEntityBuilder setDescription(final String description) {
        this.description = description;
        return this;
    }

    /**
     * Sets the category of the issue.
     *
     * @param category the category
     * @return this builder
     */
    IssueEntityBuilder setCategory(final String category) {
        this.category = category;
        return this;
    }

    /**
     * Sets the type of the issue.
     *
     * @param type the type
     * @return this builder
     */
    IssueEntityBuilder setType(final String type) {
        this.type = type;
        return this;
    }

    /**
     * Sets the severity of the issue.
     *
     * @param severity the severity
     * @return this builder
     */
    IssueEntityBuilder setSeverity(final String severity) {
        this.severity = severity;
        return this;
    }

    /**
     * Sets the reference of the issue.
     *
     * @param reference the reference
     * @return this builder
     */
    IssueEntityBuilder setReference(final String reference) {
        this.reference = reference;
        return this;
    }

    /**
     * Sets the origin (tool ID) of the issue.
     *
     * @param origin the origin
     * @return this builder
     */
    IssueEntityBuilder setOrigin(final String origin) {
        this.origin = origin;
        return this;
    }

    /**
     * Sets the name of the origin tool.
     *
     * @param originName the origin name
     * @return this builder
     */
    IssueEntityBuilder setOriginName(final String originName) {
        this.originName = originName;
        return this;
    }

    /**
     * Sets the module name where the issue occurred.
     *
     * @param moduleName the module name
     * @return this builder
     */
    IssueEntityBuilder setModuleName(final String moduleName) {
        this.moduleName = moduleName;
        return this;
    }

    /**
     * Sets the package name where the issue occurred.
     *
     * @param packageName the package name
     * @return this builder
     */
    IssueEntityBuilder setPackageName(final String packageName) {
        this.packageName = packageName;
        return this;
    }

    /**
     * Sets the file name where the issue occurred.
     *
     * @param fileName the file name
     * @return this builder
     */
    IssueEntityBuilder setFileName(final String fileName) {
        this.fileName = fileName;
        return this;
    }

    /**
     * Sets the fingerprint (unique identifier) of the issue.
     *
     * @param fingerprint the fingerprint
     * @return this builder
     */
    IssueEntityBuilder setFingerprint(final String fingerprint) {
        this.fingerprint = fingerprint;
        return this;
    }

    /**
     * Creates a new {@link IssueEntity} based on the properties set in this builder.
     *
     * @return the created issue entity
     */
    IssueEntity build() {
        return new IssueEntity(
                columnStart,
                columnEnd,
                lineStart,
                lineEnd,
                category,
                description,
                fileName,
                fingerprint,
                message,
                moduleName,
                origin,
                originName,
                packageName,
                reference,
                severity,
                type);
    }
}
