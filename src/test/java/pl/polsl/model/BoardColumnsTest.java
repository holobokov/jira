package pl.polsl.model;

import java.util.List;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import pl.polsl.enums.IssueStatus;

/**
 * Parameterized unit tests for {@link BoardColumns#empty()} verifying valid empty lists,
 * boundary equivalence with null/empty constructor inputs, and unmodifiable list enforcement.
 *
 * @author Oleksandr Holobokov
 * @version 1.3
 */
class BoardColumnsTest {

    private static List<Issue> selectColumn(BoardColumns columns, IssueStatus status) {
        return switch (status) {
            case TO_DO -> columns.toDo();
            case IN_PROGRESS -> columns.inProgress();
            case IN_REVIEW -> columns.inReview();
            case DONE -> columns.done();
        };
    }

    /*
     * Verifies BoardColumns.empty() creates a non-null, empty list for every IssueStatus column.
     */
    @ParameterizedTest
    @EnumSource(IssueStatus.class)
    void shouldCreateEmptyColumnForEveryWorkflowStatus(IssueStatus status) {
        BoardColumns empty = BoardColumns.empty();
        List<Issue> column = selectColumn(empty, status);

        assertNotNull(column, "Column list for status " + status + " should not be null.");
        assertTrue(column.isEmpty(), "Column list for status " + status + " should be empty.");
    }

    private static Stream<BoardColumns> equivalentEmptySnapshots() {
        return Stream.of(
                new BoardColumns(null, null, null, null),
                new BoardColumns(List.of(), List.of(), List.of(), List.of())
        );
    }

    /*
     * Verifies boundary equivalence between BoardColumns.empty() and snapshots constructed
     * explicitly with null references or empty lists.
     */
    @ParameterizedTest
    @MethodSource("equivalentEmptySnapshots")
    void shouldEqualSnapshotsConstructedWithNullOrEmptyLists(BoardColumns expectedEquivalent) {
        assertEquals(expectedEquivalent, BoardColumns.empty(),
                "BoardColumns.empty() should equal snapshots built from null or empty lists.");
    }

    /*
     * Verifies that attempting to modify any column returned by BoardColumns.empty()
     * throws UnsupportedOperationException across all IssueStatus columns.
     */
    @ParameterizedTest
    @EnumSource(IssueStatus.class)
    void shouldThrowExceptionWhenMutatingEmptyColumns(IssueStatus status) {
        BoardColumns empty = BoardColumns.empty();
        List<Issue> column = selectColumn(empty, status);
        Issue sample = Issue.builder().id(1L).issueKey("WEB-1").title("Sample").build();

        assertThrows(UnsupportedOperationException.class,
                () -> column.add(sample),
                "Mutating an empty BoardColumns list should cause UnsupportedOperationException.");
    }
}
