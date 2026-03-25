package edu.hm.hafner.dashboard.persistence;

import static org.assertj.core.api.Assertions.*;

import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Test;

class IssueEntityTest {
    @Test
    void shouldAdhereToEquals() {
        EqualsVerifier.forClass(IssueEntity.class).verify();
    }

    @Test
    void shouldMapProperties() {
        var entity = createIssueEntity();

        assertThat(entity.getId()).isEqualTo(0);
        assertThat(entity.getColumnStart()).isEqualTo(1);
        assertThat(entity.getColumnEnd()).isEqualTo(2);
        assertThat(entity.getLineStart()).isEqualTo(3);
        assertThat(entity.getLineEnd()).isEqualTo(4);
        assertThat(entity.getCategory()).isEqualTo("category");
        assertThat(entity.getDescription()).isEqualTo("description");
        assertThat(entity.getFileName()).isEqualTo("fileName");
        assertThat(entity.getFingerprint()).isEqualTo("fingerPrint");
        assertThat(entity.getMessage()).isEqualTo("message");
        assertThat(entity.getModuleName()).isEqualTo("moduleName");
        assertThat(entity.getOrigin()).isEqualTo("origin");
        assertThat(entity.getOriginName()).isEqualTo("originName");
        assertThat(entity.getPackageName()).isEqualTo("packageName");
        assertThat(entity.getReference()).isEqualTo("reference");
        assertThat(entity.getSeverity()).isEqualTo("severity");
        assertThat(entity.getType()).isEqualTo("type");

        var other = createIssueEntity();

        assertThat(entity).isEqualTo(other);
        assertThat(entity.getId()).isEqualTo(other.getId()).isZero();

        var withCustomId = new IssueEntity(100);

        assertThat(withCustomId.getId()).isEqualTo(100);
    }

    private IssueEntity createIssueEntity() {
        return new IssueEntity(
                1,
                2,
                3,
                4,
                "category",
                "description",
                "fileName",
                "fingerPrint",
                "message",
                "moduleName",
                "origin",
                "originName",
                "packageName",
                "reference",
                "severity",
                "type");
    }
}
