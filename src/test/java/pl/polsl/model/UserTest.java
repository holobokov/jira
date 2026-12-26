package pl.polsl.model;

import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import pl.polsl.exceptions.InvalidModelException;

/**
 * Parameterized unit tests for {@link User} verifying valid, boundary, and exceptional
 * scenarios for {@code assignToProject}, {@code assignIssue}, {@code unassignIssue}, and {@code reportIssue}.
 *
 * @author Oleksandr Holobokov
 * @version 1.3
 */
class UserTest {

    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .username("jkowalski")
                .fullName("Jan Kowalski")
                .build();
    }

    /*
     * Verifies assignToProject for valid projects ("WEB", "API") and boundary 1-character
     * project key ("A"), checking presence in user.getProjects().
     */
    @ParameterizedTest
    @CsvSource({
        "WEB, Web Platform",
        "API, Backend API",
        "A, Single Letter Project"
    })
    void shouldAssignUserToValidProject(String key, String name) {
        Project project = Project.builder().id(1L).key(key).name(name).build();

        user.assignToProject(project);

        assertEquals(1, user.getProjects().size(), "User should belong to one assigned project.");
        assertTrue(user.getProjects().contains(project), "User projects list should contain the assigned project.");
    }

    /*
     * Verifies assignToProject for boundary repeated assignments (2 and 4 times) of the same project,
     * ensuring no duplicate entries are added.
     */
    @ParameterizedTest
    @ValueSource(ints = {2, 4})
    void shouldNotDuplicateProjectWhenAssignedMultipleTimes(int repeatCount) {
        Project project = Project.builder().id(1L).key("WEB").name("Web").build();

        for (int i = 0; i < repeatCount; i++) {
            user.assignToProject(project);
        }

        assertEquals(1, user.getProjects().size(),
                "Repeatedly assigning the same project should keep only one project entry.");
    }

    /*
     * Verifies assignToProject throws InvalidModelException when given a null project reference.
     */
    @ParameterizedTest
    @NullSource
    void shouldThrowExceptionWhenAssigningNullProjectToUser(Project invalidProject) {
        assertThrows(InvalidModelException.class,
                () -> user.assignToProject(invalidProject),
                "Assigning a null project to a user should cause InvalidModelException.");
        assertTrue(user.getProjects().isEmpty(),
                "User projects list should remain empty after failed assignToProject call.");
    }

    /*
     * Verifies assignIssue for valid issues ("WEB-1", "WEB-2", "A-1"),
     * checking presence in user.getAssignedIssues().
     */
    @ParameterizedTest
    @ValueSource(strings = {"WEB-1", "WEB-2", "A-1"})
    void shouldAssignValidIssueToUser(String issueKey) {
        Issue issue = Issue.builder().id(1L).issueKey(issueKey).title("Assigned task").build();

        user.assignIssue(issue);

        assertEquals(1, user.getAssignedIssues().size(), "User should have one assigned issue.");
        assertTrue(user.getAssignedIssues().contains(issue),
                "User assigned issues list should contain the assigned issue.");
    }

    /*
     * Verifies assignIssue for boundary repeated assignments (2 and 3 times) of the same issue,
     * confirming no duplicate entries are created.
     */
    @ParameterizedTest
    @ValueSource(ints = {2, 3})
    void shouldNotDuplicateAssignedIssueWhenAssignedMultipleTimes(int repeatCount) {
        Issue issue = Issue.builder().id(1L).issueKey("WEB-1").title("Task").build();

        for (int i = 0; i < repeatCount; i++) {
            user.assignIssue(issue);
        }

        assertEquals(1, user.getAssignedIssues().size(),
                "Repeatedly assigning the same issue should keep only one entry.");
    }

    /*
     * Verifies assignIssue throws InvalidModelException when given a null issue reference.
     */
    @ParameterizedTest
    @NullSource
    void shouldThrowExceptionWhenAssigningNullIssueToUser(Issue invalidIssue) {
        assertThrows(InvalidModelException.class,
                () -> user.assignIssue(invalidIssue),
                "Assigning a null issue to a user should cause InvalidModelException.");
        assertTrue(user.getAssignedIssues().isEmpty(),
                "Assigned issues list should remain empty after failed assignIssue call.");
    }

    /*
     * Verifies unassignIssue for valid existing issues ("WEB-1", "WEB-2"),
     * confirming removal of the target issue while keeping other assigned issues intact.
     */
    @ParameterizedTest
    @ValueSource(strings = {"WEB-1", "WEB-2"})
    void shouldUnassignExistingIssueFromUser(String targetKey) {
        Issue first = Issue.builder().id(1L).issueKey("WEB-1").title("First").build();
        Issue second = Issue.builder().id(2L).issueKey("WEB-2").title("Second").build();
        user.assignIssue(first);
        user.assignIssue(second);

        Issue toRemove = "WEB-1".equals(targetKey) ? first : second;
        user.unassignIssue(toRemove);

        assertEquals(1, user.getAssignedIssues().size(),
                "One assigned issue should remain after unassigning one of two issues.");
        assertFalse(user.getAssignedIssues().contains(toRemove),
                "Unassigned issue should no longer be present in user's assigned issues.");
    }

    /*
     * Verifies unassignIssue for boundary states: unassigning an absent issue when the user has
     * 0 assigned issues (empty list) or 1..2 other assigned issues leaves existing entries untouched.
     */
    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2})
    void shouldHandleUnassigningAbsentIssueOrFromEmptyList(int initialAssignedCount) {
        for (int i = 1; i <= initialAssignedCount; i++) {
            user.assignIssue(Issue.builder().id(i).issueKey("WEB-" + i).title("Issue " + i).build());
        }
        Issue absent = Issue.builder().id(99L).issueKey("ABSENT-1").title("Unassigned").build();

        user.unassignIssue(absent);

        assertEquals(initialAssignedCount, user.getAssignedIssues().size(),
                "Unassigning a non-assigned issue should not change the assigned issues count.");
    }

    /*
     * Verifies unassignIssue throws InvalidModelException when given a null issue reference.
     */
    @ParameterizedTest
    @NullSource
    void shouldThrowExceptionWhenUnassigningNullIssueFromUser(Issue invalidIssue) {
        assertThrows(InvalidModelException.class,
                () -> user.unassignIssue(invalidIssue),
                "Unassigning a null issue should cause InvalidModelException.");
    }

    /*
     * Verifies reportIssue for valid issues ("WEB-1", "BUG-2"),
     * confirming addition to user.getReportedIssues() and setting issue.getReporter().
     */
    @ParameterizedTest
    @ValueSource(strings = {"WEB-1", "BUG-2"})
    void shouldReportIssueAndBindReporterReference(String issueKey) {
        Issue issue = Issue.builder().id(1L).issueKey(issueKey).title("Reported issue").build();

        user.reportIssue(issue);

        assertEquals(1, user.getReportedIssues().size(), "User should have one reported issue.");
        assertTrue(user.getReportedIssues().contains(issue),
                "User reported issues list should contain the reported issue.");
        assertSame(user, issue.getReporter(), "Reported issue should reference the reporting user.");
    }

    private static Stream<Issue> reportableIssueSubtypes() {
        return Stream.of(
                Issue.builder().id(1L).issueKey("WEB-1").title("General issue").build(),
                Task.builder().id(2L).issueKey("WEB-2").title("Development task").estimatedHours(4).build(),
                Bug.builder().id(3L).issueKey("WEB-3").title("Crash on save")
                        .reproductionSteps("Click save")
                        .expectedBehavior("Saved")
                        .actualBehavior("Exception")
                        .build()
        );
    }

    /*
     * Verifies reportIssue for boundary repeated reporting of Issue, Task, and Bug subtypes,
     * ensuring no duplicate entries are added and reporter reference stays bound.
     */
    @ParameterizedTest
    @MethodSource("reportableIssueSubtypes")
    void shouldNotDuplicateReportedIssueAndShouldSupportSubtypes(Issue issue) {
        user.reportIssue(issue);
        user.reportIssue(issue);

        assertEquals(1, user.getReportedIssues().size(),
                "Reporting the same issue twice should keep only one entry.");
        assertSame(user, issue.getReporter(), "Reported issue subtype should reference the reporting user.");
    }

    /*
     * Verifies reportIssue throws InvalidModelException when given a null issue reference.
     */
    @ParameterizedTest
    @NullSource
    void shouldThrowExceptionWhenReportingNullIssue(Issue invalidIssue) {
        assertThrows(InvalidModelException.class,
                () -> user.reportIssue(invalidIssue),
                "Reporting a null issue should cause InvalidModelException.");
        assertTrue(user.getReportedIssues().isEmpty(),
                "Reported issues list should remain empty after failed reportIssue call.");
    }
}
