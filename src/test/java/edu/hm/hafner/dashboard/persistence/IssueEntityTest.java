package edu.hm.hafner.dashboard.persistence;

import static org.assertj.core.api.Assertions.*;

import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Test;

class IssueEntityTest {
    @Test
    void shouldAdhereToEquals() {
        EqualsVerifier.forClass(IssueEntity.class).usingGetClass().verify();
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

        var withCustomId = new IssueEntity.Builder().setId(100).build();

        assertThat(withCustomId.getId()).isEqualTo(100);
    }

    @Test
    void shouldCreateDefaultEntity() {
        IssueEntity defaultEntity = new IssueEntity();

        assertThat(defaultEntity.getId()).isZero();
        assertThat(defaultEntity.getColumnStart()).isZero();
        assertThat(defaultEntity.getColumnEnd()).isZero();
        assertThat(defaultEntity.getLineStart()).isZero();
        assertThat(defaultEntity.getLineEnd()).isZero();

        assertThat(defaultEntity.getCategory()).isEmpty();
        assertThat(defaultEntity.getDescription()).isEmpty();
        assertThat(defaultEntity.getFileName()).isEmpty();
        assertThat(defaultEntity.getFingerprint()).isEmpty();
        assertThat(defaultEntity.getMessage()).isEmpty();
        assertThat(defaultEntity.getModuleName()).isEmpty();
        assertThat(defaultEntity.getOrigin()).isEmpty();
        assertThat(defaultEntity.getOriginName()).isEmpty();
        assertThat(defaultEntity.getPackageName()).isEmpty();
        assertThat(defaultEntity.getReference()).isEmpty();
        assertThat(defaultEntity.getSeverity()).isEmpty();
        assertThat(defaultEntity.getType()).isEmpty();
    }

    private IssueEntity createIssueEntity() {
        return new IssueEntity.Builder()
                .setColumnStart(1)
                .setColumnEnd(2)
                .setLineStart(3)
                .setLineEnd(4)
                .setCategory("category")
                .setDescription("description")
                .setFileName("fileName")
                .setFingerprint("fingerPrint")
                .setMessage("message")
                .setModuleName("moduleName")
                .setOrigin("origin")
                .setOriginName("originName")
                .setPackageName("packageName")
                .setReference("reference")
                .setSeverity("severity")
                .setType("type")
                .build();
    }
}
