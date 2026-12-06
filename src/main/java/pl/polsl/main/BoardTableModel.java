package pl.polsl.main;

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;
import pl.polsl.model.Issue;

/**
 * Table model displaying pre-grouped issues across four status columns.
 *
 * @author Oleksandr Holobokov
 * @version 1.0
 */
public class BoardTableModel extends AbstractTableModel {

    /** Column headers representing workflow statuses. */
    private final String[] columns = {"TO DO", "IN PROGRESS", "IN REVIEW", "DONE"};

    /** Issues in TO DO column. */
    private List<Issue> toDoIssues = new ArrayList<>();
    /** Issues in IN PROGRESS column. */
    private List<Issue> inProgressIssues = new ArrayList<>();
    /** Issues in IN REVIEW column. */
    private List<Issue> inReviewIssues = new ArrayList<>();
    /** Issues in DONE column. */
    private List<Issue> doneIssues = new ArrayList<>();

    /**
     * Updates displayed column lists and refreshes the table.
     *
     * @param toDo issues in TO DO status
     * @param inProgress issues in IN PROGRESS status
     * @param inReview issues in IN REVIEW status
     * @param done issues in DONE status
     */
    public void setData(List<Issue> toDo, List<Issue> inProgress,
                        List<Issue> inReview, List<Issue> done) {
        this.toDoIssues = toDo != null ? toDo : new ArrayList<>();
        this.inProgressIssues = inProgress != null ? inProgress : new ArrayList<>();
        this.inReviewIssues = inReview != null ? inReview : new ArrayList<>();
        this.doneIssues = done != null ? done : new ArrayList<>();
        fireTableDataChanged();
    }

    /**
     * Returns the issue located at the given cell position, or {@code null} if empty.
     *
     * @param row row index
     * @param col column index
     * @return issue at position or {@code null}
     */
    public Issue getIssueAt(int row, int col) {
        List<Issue> targetList = getColumnList(col);
        if (targetList == null || row < 0 || row >= targetList.size()) {
            return null;
        }
        return targetList.get(row);
    }

    @Override
    public int getRowCount() {
        int max = Math.max(toDoIssues.size(), inProgressIssues.size());
        max = Math.max(max, inReviewIssues.size());
        return Math.max(max, doneIssues.size());
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        if (column < 0 || column >= columns.length) {
            return "";
        }
        return columns[column];
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }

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