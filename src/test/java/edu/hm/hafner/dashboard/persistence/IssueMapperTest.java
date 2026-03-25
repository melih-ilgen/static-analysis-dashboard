package edu.hm.hafner.dashboard.persistence;

import edu.hm.hafner.analysis.Issue;
import edu.hm.hafner.analysis.IssueBuilder;
import edu.hm.hafner.analysis.Location;
import edu.hm.hafner.util.TreeString;
import java.util.List;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.Test;

/**
 * Tests the class {@link Mapper} for {@link Issue} instances.
 *
 * @author Michael Schmid
 */
class IssueMapperTest {
    @Test
    void mapIssueToIssueEntity() {
        try (IssueBuilder issueBuilder = new IssueBuilder()) {
            var issue = issueBuilder.build();

            var mapper = new Mapper();
            var entity = mapper.map(issue);

            var softly = new SoftAssertions();
            assertIssueAndEntityEqual(softly, entity, issue);
            softly.assertAll();
        }
    }

    @Test
    void issueRoundTrip() {
        try (IssueBuilder issueBuilder = new IssueBuilder()) {
            var issue = issueBuilder.build();

            var mapper = new Mapper();
            IssueEntity entity = mapper.map(issue);

            var softly = new SoftAssertions();
            assertIssueAndEntityEqual(softly, entity, issue);

            var result = mapper.map(entity);

            assertRoundTrip(softly, result, issue);
            softly.assertAll();
        }
    }

    @Test
    void issueRoundTripWithLineRangeList() {
        try (IssueBuilder builder = new IssueBuilder()) {
            var mapper = new Mapper();

            var primaryLocation = new Location(TreeString.valueOf("file.java"), 10, 11);
            var secondLocation = new Location(TreeString.valueOf("file.java"), 150, 151);

            builder.setLocations(List.of(primaryLocation, secondLocation));

            var issue = builder.build();
            var entity = mapper.map(issue);

            var softly = new SoftAssertions();
            assertIssueAndEntityEqual(softly, entity, issue);

            var result = mapper.map(entity);

            assertRoundTrip(softly, result, issue);

            softly.assertThat(result.getLocations()).containsExactly(primaryLocation); // locations are not persisted
            softly.assertAll();
        }
    }

    private void assertRoundTrip(final SoftAssertions softly, final Issue result, final Issue expected) {
        softly.assertThat(result.getCategory()).isEqualTo(expected.getCategory());
        softly.assertThat(result.getType()).isEqualTo(expected.getType());
        softly.assertThat(result.getSeverity()).isEqualTo(expected.getSeverity());
        softly.assertThat(result.getMessage()).isEqualTo(expected.getMessage());
        softly.assertThat(result.getLineStart()).isEqualTo(expected.getLineStart());
        softly.assertThat(result.getLineEnd()).isEqualTo(expected.getLineEnd());
        softly.assertThat(result.getColumnStart()).isEqualTo(expected.getColumnStart());
        softly.assertThat(result.getColumnEnd()).isEqualTo(expected.getColumnEnd());
        softly.assertThat(result.getDescription()).isEqualTo(expected.getDescription());
        softly.assertThat(result.getReference()).isEqualTo(expected.getReference());
        softly.assertThat(result.getOrigin()).isEqualTo(expected.getOrigin());
        softly.assertThat(result.getModuleName()).isEqualTo(expected.getModuleName());
        softly.assertThat(result.getPackageName()).isEqualTo(expected.getPackageName());
        softly.assertThat(result.getFileName()).isEqualTo(expected.getFileName());
        softly.assertThat(result.getFingerprint()).isEqualTo(expected.getFingerprint());
    }

    private void assertIssueAndEntityEqual(final SoftAssertions softly, final IssueEntity entity, final Issue issue) {
        softly.assertThat(entity.getCategory()).isEqualTo(issue.getCategory());
        softly.assertThat(entity.getType()).isEqualTo(issue.getType());
        softly.assertThat(entity.getSeverity()).isEqualTo(issue.getSeverity().getName());
        softly.assertThat(entity.getMessage()).isEqualTo(issue.getMessage());
        softly.assertThat(entity.getLineStart()).isEqualTo(issue.getLineStart());
        softly.assertThat(entity.getLineEnd()).isEqualTo(issue.getLineEnd());
        softly.assertThat(entity.getColumnStart()).isEqualTo(issue.getColumnStart());
        softly.assertThat(entity.getColumnEnd()).isEqualTo(issue.getColumnEnd());
        softly.assertThat(entity.getDescription()).isEqualTo(issue.getDescription());
        softly.assertThat(entity.getReference()).isEqualTo(issue.getReference());
        softly.assertThat(entity.getOrigin()).isEqualTo(issue.getOrigin());
        softly.assertThat(entity.getModuleName()).isEqualTo(issue.getModuleName());
        softly.assertThat(entity.getPackageName()).isEqualTo(issue.getPackageName());
        softly.assertThat(entity.getFileName()).isEqualTo(issue.getFileName());
        softly.assertThat(entity.getFingerprint()).isEqualTo(issue.getFingerprint());
    }
}
