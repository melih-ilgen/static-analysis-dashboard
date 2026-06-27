package edu.hm.hafner.dashboard.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

import org.junit.jupiter.api.Test;

/**
 * Tests for the class {@link IssueEntity.Builder}.
 *
 * @author Melih Ilgen
 */
class IssueEntityBuilderTest {
    @Test
    void shouldBuildIssueEntityWithAllProperties() {
        IssueEntity issueEntity = new IssueEntity.Builder()
                .setId(42)
                .setColumnStart(1)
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

        assertThat(issueEntity.getId()).isEqualTo(42);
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

    @Test
    void shouldThrowExceptionWhenCoordinatesAreNegative() {
        assertThatIllegalStateException()
                .isThrownBy(() -> new IssueEntity.Builder().setLineStart(-1).build());
        assertThatIllegalStateException()
                .isThrownBy(() -> new IssueEntity.Builder().setLineEnd(-1).build());
        assertThatIllegalStateException()
                .isThrownBy(() -> new IssueEntity.Builder().setColumnStart(-1).build());
        assertThatIllegalStateException()
                .isThrownBy(() -> new IssueEntity.Builder().setColumnEnd(-1).build());
    }

    @Test
    void shouldThrowExceptionWhenLineStartIsGreaterThanLineEnd() {
        assertThatIllegalStateException()
                .isThrownBy(() ->
                        new IssueEntity.Builder().setLineStart(10).setLineEnd(5).build());
    }

    @Test
    void shouldAllowLineStartGreaterThanZeroWhenLineEndIsZero() {
        IssueEntity issue =
                new IssueEntity.Builder().setLineStart(42).setLineEnd(0).build();

        assertThat(issue.getLineStart()).isEqualTo(42);
        assertThat(issue.getLineEnd()).isZero();
    }

    @Test
    @SuppressWarnings("NullAway")
    void shouldThrowExceptionWhenSettingNullValues() {
        IssueEntity.Builder builder = new IssueEntity.Builder();

        assertThatThrownBy(() -> builder.setCategory(null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> builder.setDescription(null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> builder.setFileName(null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> builder.setFingerprint(null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> builder.setMessage(null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> builder.setModuleName(null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> builder.setOrigin(null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> builder.setOriginName(null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> builder.setPackageName(null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> builder.setReference(null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> builder.setSeverity(null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> builder.setType(null)).isInstanceOf(NullPointerException.class);
    }
}
