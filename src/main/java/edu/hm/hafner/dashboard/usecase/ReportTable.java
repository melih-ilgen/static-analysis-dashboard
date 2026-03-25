package edu.hm.hafner.dashboard.usecase;

import edu.hm.hafner.analysis.Report;
import edu.hm.hafner.analysis.Severity;
import java.util.ArrayList;
import java.util.List;

/**
 * A table that shows the statistics of a report.
 *
 * @author Ullrich Hafner
 */
public class ReportTable extends DataTableModel {
    /**
     * Adds a new row to this table. Each row is represented as a list of strings that will be mapped in the UI view to
     * a table cell of the current row. Since the table is expected to be used with the DataTables library, the list
     * elements must match the expected columns in the HTML table.
     *
     * @param report
     *         the report to be added
     */
    public void add(final Report report) {
        List<String> row = new ArrayList<>();
        row.add(report.getId());
        row.add(report.getName());
        row.add(report.getOriginReportFile());
        row.add(String.valueOf(report.getSize()));
        row.add(String.valueOf(report.getSizeOf(Severity.ERROR)));
        row.add(String.valueOf(report.getSizeOf(Severity.WARNING_HIGH)));
        row.add(String.valueOf(report.getSizeOf(Severity.WARNING_NORMAL)));
        row.add(String.valueOf(report.getSizeOf(Severity.WARNING_LOW)));

        addRow(row);
    }
}
