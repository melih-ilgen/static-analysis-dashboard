package edu.hm.hafner.dashboard.usecase;

import java.util.ArrayList;
import java.util.List;

/**
 * Model for a two-dimensional datatable in the user interface. Each row in the table is represented as a list of
 * strings. Each of these strings will be mapped to a table cell in the UI view. Since the table is expected to be used
 * with the DataTables library, the list elements must match the expected columns in the HTML table.
 *
 * @author Ullrich Hafner
 * @see <a href="https://datatables.net/">DataTables</a>
 */
public class DataTableModel {
    private final List<List<String>> data = new ArrayList<>();

    public final List<List<String>> getData() {
        return data;
    }

    /**
     * Adds a new row to this table. Each row is represented as a list of strings that will be mapped in the UI view to
     * a table cell of the current row. Since the table is expected to be used with the DataTables library, the list
     * elements must match the expected columns in the HTML table.
     *
     * @param cells the cells of the row
     */
    protected final void addRow(final List<String> cells) {
        data.add(cells);
    }
}
