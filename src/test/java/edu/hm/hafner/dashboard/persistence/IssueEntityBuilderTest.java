package edu.hm.hafner.dashboard.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/**
 * Tests for the class {@link IssueEntityBuilder}.
 *
 * @author Melih Ilgen
 */
class IssueEntityBuilderTest {
    @Test
    void shouldBuildIssueEntityWithAllProperties() {
        // Given
        IssueEntityBuilder builder = new IssueEntityBuilder();

        // When
        IssueEntity issueEntity = builder.setColumnStart(1)
                .setColumnEnd(2)
                .setLineStart(3)
                .setLineEnd(4)
                .setMessage("Message")
                .setDescription("Description")
                .setCategory("Category")
                .setType("Type")
                .setSeverity("HIGH")
                .setReference("Reference")
                .setOrigin("Origin")
                .setOriginName("OriginName")
                .setModuleName("ModuleName")
                .setPackageName("PackageName")
                .setFileName("FileName")
                .setFingerprint("Fingerprint")
                .build();

        // Then
        assertThat(issueEntity.getColumnStart()).isEqualTo(1);
        assertThat(issueEntity.getColumnEnd()).isEqualTo(2);
        assertThat(issueEntity.getLineStart()).isEqualTo(3);
        assertThat(issueEntity.getLineEnd()).isEqualTo(4);
        assertThat(issueEntity.getMessage()).isEqualTo("Message");
        assertThat(issueEntity.getDescription()).isEqualTo("Description");
        assertThat(issueEntity.getCategory()).isEqualTo("Category");
        assertThat(issueEntity.getType()).isEqualTo("Type");
        assertThat(issueEntity.getSeverity()).isEqualTo("HIGH");
        assertThat(issueEntity.getReference()).isEqualTo("Reference");
        assertThat(issueEntity.getOrigin()).isEqualTo("Origin");
        assertThat(issueEntity.getOriginName()).isEqualTo("OriginName");
        assertThat(issueEntity.getModuleName()).isEqualTo("ModuleName");
        assertThat(issueEntity.getPackageName()).isEqualTo("PackageName");
        assertThat(issueEntity.getFileName()).isEqualTo("FileName");
        assertThat(issueEntity.getFingerprint()).isEqualTo("Fingerprint");
    }
}
