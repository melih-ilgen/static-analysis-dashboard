package edu.hm.hafner.dashboard;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import edu.hm.hafner.dashboard.persistence.EntityService;
import java.io.IOException;
import java.util.Objects;
import org.apache.commons.io.IOUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

@SpringBootTest
@EntityScan(basePackages = "edu.hm.hafner.dashboard.persistence")
@AutoConfigureMockMvc
class AnalysisDashboardITest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EntityService service;

    @BeforeEach
    void setUp() {
        service.deleteAllReports();
        service.deleteAllIssues();
    }

    @Test
    void shouldVerifyUploadOfReports() throws Exception {
        assertThat(service.selectAllReports()).isEmpty();
        assertThat(service.selectAllIssues()).isEmpty();

        mockMvc.perform(MockMvcRequestBuilders.multipart("/upload")
                        .file("file", getFileContent())
                        .param("tool", "pmd")
                        .param("reference", "pmd.xml"))
                .andExpect(status().isOk())
                .andExpect(view().name("details"))
                .andExpect(model().attribute("tool", "pmd"))
                .andExpect(model().attribute("reference", "pmd.xml"));

        assertThat(service.selectAllReports()).hasSize(1);
        assertThat(service.selectAllReports().stream().findAny().get().getName())
                .isEqualTo("PMD");
        assertThat(service.selectAllIssues()).hasSize(109);
        assertThat(service.selectAllIssues().stream().filter(issue -> "Code Style".equals(issue.getCategory())))
                .hasSize(53);
    }

    private byte[] getFileContent() throws IOException {
        return IOUtils.toByteArray(Objects.requireNonNull(AnalysisDashboardITest.class.getResource("/test/pmd.xml")));
    }
}
