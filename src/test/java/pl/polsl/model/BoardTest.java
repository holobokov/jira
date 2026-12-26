package pl.polsl.model;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import pl.polsl.enums.IssueStatus;
import pl.polsl.exceptions.InvalidModelException;

/**
 * Parameterized unit tests for {@link Board} verifying valid, boundary, and exceptional
 * scenarios for {@code addIssue}, {@code removeIssue}, {@code findIssueByKey}, and {@code getColumns}.
 *
 * @author Oleksandr Holobokov
 * @version 1.3
 */
class BoardTest {

    private Project project;
    private Board board;

    @BeforeEach
    void setUp() {
        project = Project.builder()
                .id(1L)
                .key("WEB")
                .name("Web Platform")
                .build();
        board = project.getBoard();
    }

    /*
     * Verifies addIssue for valid issue instances ("WEB-1", "WEB-2", "A-10"),
     * checking registration on the board and synchronization with its owning project.
     */
    @ParameterizedTest
    @ValueSource(strings = {"WEB-1", "WEB-2", "A-10"})
    void shouldAddIssueToBoardAndSynchronizeProject(String issueKey) {
        Issue issue = Issue.builder()
                .id(1L)
                .issueKey(issueKey)
                .title("Sample issue")
                .build();

        board.addIssue(issue);

        assertEquals(1, board.getIssues().size(), "Board should contain one added issue.");
        assertTrue(board.getIssues().contains(issue), "Board issues list should contain the added issue.");
        assertTrue(project.getIssues().contains(issue), "Owning project should also contain the added issue.");
        assertSame(project, issue.getProject(), "Added issue should reference the board's project.");
    }

    /*
     * Verifies addIssue for boundary cases: adding the same issue multiple times (2 or 3 times)
     * without creating duplicates, both on a standalone board (project == null) and a project-bound board.
     */
    @ParameterizedTest
    @CsvSource({
        "ST-1, 2, false",
        "WEB-5, 3, true"
    })
    void shouldHandleDuplicateIssueAndStandaloneBoardOnAddIssue(
            String issueKey, int repeatCount, boolean attachToProject) {
        Board targetBoard = attachToProject
                ? board
                : Board.builder().id(2L).name("Standalone Board").build();
        Issue issue = Issue.builder().id(1L).issueKey(issueKey).title("Task").build();

        for (int i = 0; i < repeatCount; i++) {
            targetBoard.addIssue(issue);
        }

        assertEquals(1, targetBoard.getIssues().size(),
                "Repeatedly adding the same issue should keep only a single entry on the board.");
        if (attachToProject) {
            assertSame(project, issue.getProject(), "Project-bound board should link the issue to the project.");
        } else {
            assertNull(issue.getProject(), "Standalone board should leave issue project reference null.");
        }
    }

    /*
     * Verifies addIssue throws InvalidModelException when given a null issue reference.
     */
    @ParameterizedTest
    @NullSource
    void shouldThrowExceptionWhenAddingNullIssueToBoard(Issue invalidIssue) {
        assertThrows(InvalidModelException.class,
                () -> board.addIssue(invalidIssue),
                "Adding a null issue to the board should cause InvalidModelException.");
        assertTrue(board.getIssues().isEmpty(), "Board should remain empty after failed addIssue call.");
    }

    /*
     * Verifies removeIssue for valid existing issues ("WEB-1", "WEB-2"),
     * confirming true return value and preservation of remaining issues.
     */
    @ParameterizedTest
    @ValueSource(strings = {"WEB-1", "WEB-2"})
    void shouldRemoveExistingIssueFromBoard(String targetKey) {
        Issue first = Issue.builder().id(1L).issueKey("WEB-1").title("First").build();
        Issue second = Issue.builder().id(2L).issueKey("WEB-2").title("Second").build();
        board.addIssue(first);
        board.addIssue(second);

        Issue toRemove = "WEB-1".equals(targetKey) ? first : second;
        boolean removed = board.removeIssue(toRemove);

        assertTrue(removed, "Removing an existing issue should return true.");
        assertEquals(1, board.getIssues().size(), "Board should contain one remaining issue after removal.");
        assertFalse(board.getIssues().contains(toRemove), "Removed issue should no longer be on the board.");
    }

    /*
     * Verifies removeIssue for boundary states: removing an absent issue from an empty board (0 items)
     * or from a non-empty board (1 or 2 items) returns false without altering existing entries.
     */
    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2})
    void shouldReturnFalseWhenRemovingAbsentIssueOrFromEmptyBoard(int initialIssueCount) {
        for (int i = 1; i <= initialIssueCount; i++) {
            board.addIssue(Issue.builder().id(i).issueKey("WEB-" + i).title("Issue " + i).build());
        }
        Issue absent = Issue.builder().id(99L).issueKey("ABSENT-1").title("Absent").build();

        boolean removed = board.removeIssue(absent);

        assertFalse(removed, "Removing an issue not present on the board should return false.");
        assertEquals(initialIssueCount, board.getIssues().size(),
                "Board issue count should not change when removing an absent issue.");
    }

    /*
     * Verifies removeIssue throws InvalidModelException when given a null issue reference.
     */
    @ParameterizedTest
    @NullSource
    void shouldThrowExceptionWhenRemovingNullIssueFromBoard(Issue invalidIssue) {
        assertThrows(InvalidModelException.class,
                () -> board.removeIssue(invalidIssue),
                "Removing a null issue from the board should cause InvalidModelException.");
    }

    /*
     * Verifies findIssueByKey for valid exact keys ("WEB-1", "WEB-2") and boundary
     * whitespace-padded queries ("  WEB-1  ").
     */
    @ParameterizedTest
    @CsvSource({
        "WEB-1, WEB-1",
        "WEB-2, WEB-2",
        "'  WEB-1  ', WEB-1"
    })
    void shouldFindIssueByExactAndTrimmedKey(String queryKey, String expectedKey) {
        Issue first = Issue.builder().id(1L).issueKey("WEB-1").title("First").build();
        Issue second = Issue.builder().id(2L).issueKey("WEB-2").title("Second").build();
        board.addIssue(first);
        board.addIssue(second);

        Issue found = board.findIssueByKey(queryKey);

        assertNotNull(found, "Matching issue should be found for exact or trimmed key.");
        assertEquals(expectedKey, found.getIssueKey(), "Found issue should have the expected key.");
    }

    /*
     * Verifies findIssueByKey for boundary non-matching queries: searching on an empty board,
     * searching for a non-existent key ("WEB-99", "API-1"), and mismatched lowercase ("web-1").
     */
    @ParameterizedTest
    @ValueSource(strings = {"WEB-99", "web-1", "API-1"})
    void shouldReturnNullWhenIssueKeyIsNotFound(String missingKey) {
        assertNull(board.findIssueByKey(missingKey),
                "Searching an empty board should return null.");

        board.addIssue(Issue.builder().id(1L).issueKey("WEB-1").title("First").build());

        assertNull(board.findIssueByKey(missingKey),
                "Searching for an absent or differently cased key should return null.");
    }

    /*
     * Verifies findIssueByKey throws InvalidModelException when the searched key
     * is null, empty, or contains only whitespace characters.
     */
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t", "\n"})
    void shouldThrowExceptionWhenFindIssueByKeyInputIsInvalid(String invalidKey) {
        assertThrows(InvalidModelException.class,
                () -> board.findIssueByKey(invalidKey),
                "Null or blank issue key query should cause InvalidModelException.");
    }

    /*
     * Verifies getColumns for valid multi-status distributions (1,1,1,1 and 2,0,1,3)
     * as well as boundary board states: completely empty board (0,0,0,0) and single-column board (3,0,0,0).
     */
    @ParameterizedTest
    @CsvSource({
        "1, 1, 1, 1",
        "2, 0, 1, 3",
        "0, 0, 0, 0",
        "3, 0, 0, 0"
    })
    void shouldGroupIssuesIntoWorkflowStatusColumns(
            int toDoCount, int inProgressCount, int inReviewCount, int doneCount) {
        long nextId = 1L;
        for (int i = 0; i < toDoCount; i++) {
            board.addIssue(Issue.builder().id(nextId).issueKey("TD-" + nextId++).title("Todo")
                    .status(IssueStatus.TO_DO).build());
        }
        for (int i = 0; i < inProgressCount; i++) {
            board.addIssue(Issue.builder().id(nextId).issueKey("IP-" + nextId++).title("InProgress")
                    .status(IssueStatus.IN_PROGRESS).build());
        }
        for (int i = 0; i < inReviewCount; i++) {
            board.addIssue(Issue.builder().id(nextId).issueKey("IR-" + nextId++).title("InReview")
                    .status(IssueStatus.IN_REVIEW).build());
        }
        for (int i = 0; i < doneCount; i++) {
            board.addIssue(Issue.builder().id(nextId).issueKey("DN-" + nextId++).title("Done")
                    .status(IssueStatus.DONE).build());
        }

        BoardColumns columns = board.getColumns();

        assertEquals(toDoCount, columns.toDo().size(), "TO_DO column size should match added TO_DO issues.");
        assertEquals(inProgressCount, columns.inProgress().size(),
                "IN_PROGRESS column size should match added IN_PROGRESS issues.");
        assertEquals(inReviewCount, columns.inReview().size(),
                "IN_REVIEW column size should match added IN_REVIEW issues.");
        assertEquals(doneCount, columns.done().size(), "DONE column size should match added DONE issues.");
    }

    private static Stream<List<Issue>> corruptedBoardIssueLists() {
        Issue validIssue = Issue.builder().id(1L).issueKey("WEB-1").title("Valid").build();
        return Stream.of(
                Collections.singletonList(null),
                Arrays.asList(validIssue, null)
        );
    }

    /*
     * Verifies getColumns throws InvalidModelException when the board's internal issue list
     * contains a corrupted null reference (either as the sole element or alongside valid issues).
     */
    @ParameterizedTest
    @MethodSource("corruptedBoardIssueLists")
    void shouldThrowExceptionWhenBoardContainsNullIssueInGetColumns(List<Issue> corruptedIssues) {
        board.setIssues(corruptedIssues);

        assertThrows(InvalidModelException.class,
                () -> board.getColumns(),
                "Null element inside board issues should cause InvalidModelException in getColumns.");
    }
}
