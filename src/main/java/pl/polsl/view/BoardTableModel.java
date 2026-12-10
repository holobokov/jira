package pl.polsl.view;

import java.util.List;
import javax.swing.table.AbstractTableModel;
import pl.polsl.model.Issue;

/**
 * Table model displaying pre-grouped issues across four workflow status columns.
 *
 * @author Oleksandr Holobokov
 * @version 1.1
 */
public class BoardTableModel extends AbstractTableModel {

    /** Column headers representing workflow statuses. */
    private final List<String> columns = List.of("TO DO", "IN PROGRESS", "IN REVIEW", "DONE");

    /** Issues in TO DO column. */
    private List<Issue> toDoIssues = List.of();
    /** Issues in IN PROGRESS column. */
    private List<Issue> inProgressIssues = List.of();
    /** Issues in IN REVIEW column. */
    private List<Issue> inReviewIssues = List.of();
    /** Issues in DONE column. */
    private List<Issue> doneIssues = List.of();

    /**
     * Creates an empty Kanban board table model.
     */
    public BoardTableModel() {
    }

    /**
     * Updates displayed column lists using defensive copies and refreshes the table.
     *
     * @param toDo issues in TO DO status
     * @param inProgress issues in IN PROGRESS status
     * @param inReview issues in IN REVIEW status
     * @param done issues in DONE status
     */
    public void setData(List<Issue> toDo, List<Issue> inProgress,
                        List<Issue> inReview, List<Issue> done) {
        this.toDoIssues = toDo != null ? List.copyOf(toDo) : List.of();
        this.inProgressIssues = inProgress != null ? List.copyOf(inProgress) : List.of();
        this.inReviewIssues = inReview != null ? List.copyOf(inReview) : List.of();
        this.doneIssues = done != null ? List.copyOf(done) : List.of();
        fireTableDataChanged();
    }

    /**
     * Returns the issue located at the given cell position, or {@code null} if empty.
     *
     * @param row row index in the model
     * @param col column index in the model
     * @return issue at position or {@code null}
     */
    public Issue getIssueAt(int row, int col) {
        List<Issue> targetList = getColumnList(col);
        if (targetList == null || row < 0 || row >= targetList.size()) {
            return null;
        }
        return targetList.get(row);
    }

    /**
     * Returns the number of rows required to display the longest status column.
     *
     * @return number of rows in the table model
     */
    @Override
    public int getRowCount() {
        int max = Math.max(toDoIssues.size(), inProgressIssues.size());
        max = Math.max(max, inReviewIssues.size());
        return Math.max(max, doneIssues.size());
    }

    /**
     * Returns the number of workflow status columns on the board.
     *
     * @return number of columns in the table model
     */
    @Override
    public int getColumnCount() {
        return columns.size();
    }

    /**
     * Returns the header title for the given status column index.
     *
     * @param column zero-based column index
     * @return column header name, or an empty string if out of range
     */
    @Override
    public String getColumnName(int column) {
        if (column < 0 || column >= columns.size()) {
            return "";
        }
        return columns.get(column);
    }

    /**
     * Returns the value class rendered by cells in the specified column.
     *
     * @param columnIndex zero-based column index
     * @return {@code String.class} for all board columns
     */
    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return String.class;
    }

    /**
     * Indicates whether the specified board cell can be edited inline.
     *
     * @param rowIndex zero-based row index
     * @param columnIndex zero-based column index
     * @return always {@code false} because board cells are read-only
     */
    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }

    /**
     * Returns the formatted {@code KEY: Title} text for the issue at the given cell,
     * or an empty string when the cell has no issue.
     *
     * @param rowIndex zero-based row index
     * @param columnIndex zero-based column index
     * @return formatted issue label or an empty string
     */
    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Issue issue = getIssueAt(rowIndex, columnIndex);
        if (issue == null) {
            return "";
        }
        return issue.getIssueKey() + ": " + issue.getTitle();
    }

    /**
     * Returns the issue list matching the given column index.
     *
     * @param col column index
     * @return issue list for the column, or {@code null} if out of range
     */
    private List<Issue> getColumnList(int col) {
        return switch (col) {
            case 0 -> toDoIssues;
            case 1 -> inProgressIssues;
            case 2 -> inReviewIssues;
            case 3 -> doneIssues;
            default -> null;
        };
    }
}
