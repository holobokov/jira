package pl.polsl.model;

import java.util.List;

/**
 * Immutable snapshot of board issues grouped into workflow status columns.
 *
 * @param toDo issues in TO DO status
 * @param inProgress issues in IN PROGRESS status
 * @param inReview issues in IN REVIEW status
 * @param done issues in DONE status
 * @author Oleksandr Holobokov
 * @version 1.2
 */
public record BoardColumns(List<Issue> toDo,
                           List<Issue> inProgress,
                           List<Issue> inReview,
                           List<Issue> done) {

    /**
     * Creates defensive, unmodifiable copies of each column list and replaces
     * {@code null} references with empty lists.
     */
    public BoardColumns {
        toDo = toDo != null ? List.copyOf(toDo) : List.of();
        inProgress = inProgress != null ? List.copyOf(inProgress) : List.of();
        inReview = inReview != null ? List.copyOf(inReview) : List.of();
        done = done != null ? List.copyOf(done) : List.of();
    }

    /**
     * Returns an empty snapshot of board columns.
     *
     * @return empty board columns
     */
    public static BoardColumns empty() {
        return new BoardColumns(List.of(), List.of(), List.of(), List.of());
    }
}
