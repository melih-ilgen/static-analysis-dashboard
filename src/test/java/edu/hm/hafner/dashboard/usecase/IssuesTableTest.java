package edu.hm.hafner.dashboard.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import edu.hm.hafner.analysis.Issue;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Tests the class {@link IssuesTable}.
 */
class IssuesTableTest {
    @Test
    void shouldCreateIssuesModelWithSixColumns() {
        // Given
        var table = new IssuesTable();
        Issue issue = mock(Issue.class);

        when(issue.getPackageName()).thenReturn("edu.hm.hafner.package");
        when(issue.getFileName()).thenReturn("Main.java");
        when(issue.getLineStart()).thenReturn(42);
        when(issue.getCategory()).thenReturn("Design");
        when(issue.getType()).thenReturn("Coupling");
        when(issue.getMessage()).thenReturn("This is a warning message.");

        // When
        table.add(issue);

        // Then
        assertThat(table.getData()).hasSize(1);
        List<String> row = table.getData().getFirst();
        assertThat(row).hasSize(6);
        assertThat(row)
                .containsExactly(
                        "edu.hm.hafner.package", "Main.java", "42", "Design", "Coupling", "This is a warning message.");
    }

    @Test
    void shouldAddMultipleIssuesToTable() {
        // Given
        var table = new IssuesTable();
        Issue issue1 = mock(Issue.class);
        when(issue1.getPackageName()).thenReturn("package1");
        when(issue1.getFileName()).thenReturn("File1.java");
        when(issue1.getLineStart()).thenReturn(10);
        when(issue1.getCategory()).thenReturn("Category1");
        when(issue1.getType()).thenReturn("Type1");
        when(issue1.getMessage()).thenReturn("Message1");

        Issue issue2 = mock(Issue.class);
        when(issue2.getPackageName()).thenReturn("package2");
        when(issue2.getFileName()).thenReturn("File2.java");
        when(issue2.getLineStart()).thenReturn(20);
        when(issue2.getCategory()).thenReturn("Category2");
        when(issue2.getType()).thenReturn("Type2");
        when(issue2.getMessage()).thenReturn("Message2");

        // When
        table.add(issue1);
        table.add(issue2);

        // Then
        assertThat(table.getData()).hasSize(2);
        assertThat(table.getData().get(0))
                .containsExactly("package1", "File1.java", "10", "Category1", "Type1", "Message1");
        assertThat(table.getData().get(1))
                .containsExactly("package2", "File2.java", "20", "Category2", "Type2", "Message2");
    }

    @Test
    void shouldConvertLineStartToString() {
        // Given
        var table = new IssuesTable();
        Issue issue = mock(Issue.class);
        when(issue.getPackageName()).thenReturn("package");
        when(issue.getFileName()).thenReturn("File.java");
        when(issue.getLineStart()).thenReturn(12_345);
        when(issue.getCategory()).thenReturn("Category");
        when(issue.getType()).thenReturn("Type");
        when(issue.getMessage()).thenReturn("Message");

        // When
        table.add(issue);

        // Then
        List<String> row = table.getData().getFirst();
        assertThat(row.get(2)).isEqualTo("12345");
    }

    @Test
    void shouldHandleNullValues() {
        // Given
        var table = new IssuesTable();
        Issue issue = mock(Issue.class);

        // When
        table.add(issue);

        // Then
        assertThat(table.getData()).hasSize(1);
        List<String> row = table.getData().getFirst();
        assertThat(row).containsExactly(null, null, "0", null, null, null);
    }

    @Test
    void shouldCreateEmptyTable() {
        // Given
        var table = new IssuesTable();

        // When / Then
        assertThat(table.getData()).isEmpty();
    }
}
