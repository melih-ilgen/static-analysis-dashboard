package edu.hm.hafner.dashboard.usecase;

import java.util.List;

/**
 * A table that shows logging messages.
 *
 * @author Ullrich Hafner
 */
public class MessagesTable extends DataTableModel {
    /**
     * Adds a new row to this table. Each row is represented as a single cell containing the message as a string.
     *
     * @param message the message to be added
     */
    public void add(final String message) {
        addRow(List.of(message));
    }
}
