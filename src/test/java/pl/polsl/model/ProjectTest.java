package pl.polsl.model;

import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.assertEquals;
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
 * Parameterized unit tests for {@link Project} verifying valid, boundary, and exceptional
 * scenarios for {@code addMember} and {@code addIssue}.
 *
 * @author Oleksandr Holobokov
 * @version 1.3
 */
class ProjectTest {

    private Project project;

    @BeforeEach
    void setUp() {
        project = Project.builder()
                .id(1L)
                .key("WEB")
                .name("Web Platform")
                .build();
    }

    /*
     * Verifies addMember for valid users ("jkowalski", "anowak") and boundary 1-character
     * user fields ("a", "B"), checking bidirectional synchronization with user.getProjects().
     */
    @ParameterizedTest
    @CsvSource({
        "jkowalski, Jan Kowalski",
        "anowak, Anna Nowak",
        "a, B"
    })
    void shouldAddMemberAndSynchronizeUserProjects(String username, String fullName) {
        User user = User.builder()
                .id(1L)
                .username(username)
                .fullName(fullName)
                .build();

        project.addMember(user);

        assertEquals(1, project.getMembers().size(), "Project should contain one added member.");
        assertTrue(project.getMembers().contains(user), "Project members list should contain the added user.");
        assertTrue(user.getProjects().contains(project), "User projects list should contain the project.");
    }

    /*
     * Verifies addMember for boundary repeated additions (2 and 4 times) of the same user,
     * confirming no duplicate members or duplicate project links are created.
     */
    @ParameterizedTest
    @ValueSource(ints = {2, 4})
    void shouldNotDuplicateMemberWhenAddedMultipleTimes(int repeatCount) {
        User user = User.builder().id(1L).username("u1").fullName("User One").build();

        for (int i = 0; i < repeatCount; i++) {
            project.addMember(user);
        }

        assertEquals(1, project.getMembers().size(),
                "Repeatedly adding the same member should keep a single entry in project members.");
        assertEquals(1, user.getProjects().size(),
                "Repeatedly adding the same member should keep a single project entry on the user.");
    }

    /*
     * Verifies addMember throws InvalidModelException when given a null user reference.
     */
    @ParameterizedTest
    @NullSource
    void shouldThrowExceptionWhenAddingNullMemberToProject(User invalidUser) {
        assertThrows(InvalidModelException.class,
                () -> project.addMember(invalidUser),
                "Adding a null member to a project should cause InvalidModelException.");
        assertTrue(project.getMembers().isEmpty(),
                "Project members list should remain empty after failed addMember call.");
    }

    /*
     * Verifies addIssue for valid issue keys ("WEB-1", "WEB-2", "WEB-10"), checking
     * project registration, issue back-reference binding, and board synchronization.
     */
    @ParameterizedTest
    @ValueSource(strings = {"WEB-1", "WEB-2", "WEB-10"})
    void shouldAddIssueAndSynchronizeProjectAndBoard(String issueKey) {
        Issue issue = Issue.builder()
                .id(1L)
                .issueKey(issueKey)
                .title("Implement module")
                .build();

        project.addIssue(issue);

        assertEquals(1, project.getIssues().size(), "Project should contain one added issue.");
        assertTrue(project.getIssues().contains(issue), "Project issues list should contain the added issue.");
        assertSame(project, issue.getProject(), "Issue should reference the project it was added to.");
        assertTrue(project.getBoard().getIssues().contains(issue),
                "Project board should automatically include the added issue.");
    }

    private static Stream<Issue> polymorphicIssuesForDuplicateCheck() {
        return Stream.of(
                Issue.builder().id(1L).issueKey("WEB-1").title("Base issue").build(),
                Task.builder().id(2L).issueKey("WEB-2").title("Zero-hour task").estimatedHours(0).build(),
                Bug.builder().id(3L).issueKey("WEB-3").title("UI defect")
                        .reproductionSteps("Open page")
                        .expectedBehavior("Aligned header")
                        .actualBehavior("Shifted header")
                        .build()
        );
    }

    /*
     * Verifies addIssue for boundary repeated additions of Issue, Task (0 estimated hours),
     * and Bug subtypes, ensuring idempotency across both project and board issue lists.
     */
    @ParameterizedTest
    @MethodSource("polymorphicIssuesForDuplicateCheck")
    void shouldNotDuplicateIssueAndShouldAcceptIssueSubtypes(Issue issue) {
        project.addIssue(issue);
        project.addIssue(issue);

        assertEquals(1, project.getIssues().size(),
                "Adding the same issue twice should keep a single entry in project issues.");
        assertEquals(1, project.getBoard().getIssues().size(),
                "Adding the same issue twice should keep a single entry on the project board.");
        assertSame(project, issue.getProject(), "Issue subtype should reference the owning project.");
    }

    /*
     * Verifies addIssue throws InvalidModelException when given a null issue reference.
     */
    @ParameterizedTest
    @NullSource
    void shouldThrowExceptionWhenAddingNullIssueToProject(Issue invalidIssue) {
        assertThrows(InvalidModelException.class,
                () -> project.addIssue(invalidIssue),
                "Adding a null issue to a project should cause InvalidModelException.");
        assertTrue(project.getIssues().isEmpty(),
                "Project issues list should remain empty after failed addIssue call.");
        assertTrue(project.getBoard().getIssues().isEmpty(),
                "Project board should remain empty after failed addIssue call.");
    }
}
