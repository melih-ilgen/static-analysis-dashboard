package edu.hm.hafner.dashboard.web;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import edu.hm.hafner.analysis.registry.ParserDescriptor;
import edu.hm.hafner.analysis.registry.ParserRegistry;
import edu.hm.hafner.dashboard.usecase.IssuesService;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ConcurrentModel;

/**
 * Tests the class {@link AnalysisDashboardController}.
 *
 * @author Lukas Härtinger
 */
class AnalysisDashboardControllerTest {
    @Test
    void shouldCreateUpload() {
        // Given
        var model = new ConcurrentModel();

        var notSorted = new ParserRegistry().getAllDescriptors();
        Collections.shuffle(notSorted);

        var sorted = new ArrayList<>(notSorted);
        sorted.sort(Comparator.comparing(ParserDescriptor::getName));

        IssuesService issuesService = mock(IssuesService.class);
        when(issuesService.findAllTools()).thenReturn(notSorted);

        var controller = new AnalysisDashboardController(issuesService);

        // When
        String upload = controller.createUpload(model);

        // Then
        assertThat(upload).isEqualTo("upload");
        assertThat(model.containsAttribute("tools"))
                .as("model should contain attribute 'tools'")
                .isTrue();
        assertThat(model.getAttribute("tools")).isEqualTo(sorted);
    }

    @Test
    void shouldCreateDetails() {
        IssuesService issuesService = mock(IssuesService.class);
        var controller = new AnalysisDashboardController(issuesService);

        var model = new ConcurrentModel();
        String details = controller.createDetails("tool", "reference", model);

        // Then
        assertThat(details).isEqualTo("details");
        assertThat(model.getAttribute("tool")).isEqualTo("tool");
        assertThat(model.getAttribute("reference")).isEqualTo("reference");
    }
}
