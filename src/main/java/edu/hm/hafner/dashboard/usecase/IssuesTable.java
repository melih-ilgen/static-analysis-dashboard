package edu.hm.hafner.dashboard.usecase;

import edu.hm.hafner.analysis.Issue;
import java.util.ArrayList;
import java.util.List;

/**
 * A table that shows the details of the issues for the DataTables view.
 *
 * @author Melih Ilgen
 */
public class IssuesTable extends DataTableModel {
    /**
     * Adds a new row to this table. Each row is represented as a list of strings that will be mapped in the UI view to
     * a table cell of the current row. Since the table is expected to be used with the DataTables library, the list
     * elements must match the expected columns in the HTML table.
     *
     * @param issue
     *          the issue to be added
     */
    public void add(final Issue issue) {
        List<String> row = new ArrayList<>();

        row.add(issue.getPackageName());
        row.add(issue.getFileName());
        row.add(String.valueOf(issue.getLineStart()));
        row.add(issue.getCategory());
        row.add(issue.getType());
        row.add(issue.getMessage());

        addRow(row);
    }
}
