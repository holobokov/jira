package pl.polsl.view;

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Editable table model backed by generic collections for inline user data entry.
 *
 * @author Oleksandr Holobokov
 * @version 1.2
 */
public class UsersTableModel extends AbstractTableModel {

    /** Default number of editable rows displayed in the users entry table. */
    private static final int DEFAULT_ROW_COUNT = 4;

    /** Column headers representing user attributes. */
    private final List<String> columns = List.of("Username", "Full name");

    /** Backing list of editable user entry rows. */
    private final List<UserRow> rows = new ArrayList<>();

    /**
     * Creates a user entry table model initialized with empty editable rows.
     */
    public UsersTableModel() {
        for (int i = 0; i < DEFAULT_ROW_COUNT; i++) {
            rows.add(new UserRow());
        }
    }

    /**
     * Returns the number of editable user rows.
     *
     * @return row count
     */
    @Override
    public int getRowCount() {
        return rows.size();
    }

    /**
     * Returns the number of user attribute columns.
     *
     * @return column count
     */
    @Override
    public int getColumnCount() {
        return columns.size();
    }

    /**
     * Returns the header title for the given column index.
     *
     * @param column zero-based column index
     * @return column header title, or an empty string if out of range
     */
    @Override
    public String getColumnName(int column) {
        if (column < 0 || column >= columns.size()) {
            return "";
        }
        return columns.get(column);
    }

    /**
     * Returns the value class edited and rendered by cells in the specified column.
     *
     * @param columnIndex zero-based column index
     * @return {@code String.class} for all user entry columns
     */
    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return String.class;
    }

    /**
     * Indicates whether the specified cell can be edited inline.
     *
     * @param rowIndex zero-based row index
     * @param columnIndex zero-based column index
     * @return {@code true} when indices refer to a valid table cell
     */
    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return rowIndex >= 0 && rowIndex < rows.size()
                && columnIndex >= 0 && columnIndex < columns.size();
    }

    /**
     * Returns the current text stored in the given cell.
     *
     * @param rowIndex zero-based row index
     * @param columnIndex zero-based column index
     * @return cell text or {@code null} when empty or out of bounds
     */
    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        if (!isCellEditable(rowIndex, columnIndex)) {
            return null;
        }
        UserRow row = rows.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> row.getUsername();
            case 1 -> row.getFullName();
            default -> null;
        };
    }

    /**
     * Updates the value stored in the given editable cell and notifies table listeners.
     *
     * @param aValue new cell value, or {@code null} to clear the cell
     * @param rowIndex zero-based row index
     * @param columnIndex zero-based column index
     */
    @Override
    public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
        if (!isCellEditable(rowIndex, columnIndex)) {
            return;
        }
        String text = aValue != null ? aValue.toString() : null;
        UserRow row = rows.get(rowIndex);
        switch (columnIndex) {
            case 0 -> row.setUsername(text);
            case 1 -> row.setFullName(text);
            default -> {
                return;
            }
        }
        fireTableCellUpdated(rowIndex, columnIndex);
    }

    /**
     * Mutable holder representing a single inline user-entry row.
     */
    @Getter
    @Setter
    @NoArgsConstructor
    private static final class UserRow {

        /** Entered username value. */
        private String username;
        /** Entered full name value. */
        private String fullName;
    }
}
