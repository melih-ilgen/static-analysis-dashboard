package edu.hm.hafner.dashboard.usecase;

import static org.assertj.core.api.Assertions.*;

import edu.hm.hafner.analysis.Report;
import java.util.List;
import org.junit.jupiter.api.Test;

class ReportTableTest {
    @Test
    void shouldCreateReporteModel() {
        var table = new ReportTable();

        assertThat(table.getData()).isEmpty();

        table.add(new Report());

        assertThat(table.getData()).containsExactly(List.of("-", "-", "-", "0", "0", "0", "0", "0"));
    }
}
