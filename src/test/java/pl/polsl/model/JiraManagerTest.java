package pl.polsl.model;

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
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import pl.polsl.enums.IssueStatus;
import pl.polsl.enums.Priority;
import pl.polsl.exceptions.InvalidModelException;

/**
 * Parameterized unit tests for {@link JiraManager} verifying valid, boundary, and exceptional
 * scenarios for {@code addProject}, {@code addUser}, {@code assignUserToProject},
 * {@code addIssue}, and {@code updateIssue}.
 *
 * @author Oleksandr Holobokov
 * @version 1.3
 */
class JiraManagerTest {

    private JiraManager manager;

    @BeforeEach
    void setUp() {
        manager = new JiraManager();
    }

    /*
     * Verifies addProject for valid keys/names ("WEB", "API2") and domain boundary data:
     * minimum 1-character key ("A") and name ("X"), maximum 10-character key ("A123456789"),
     * and lowercase/whitespace-padded inputs ("   mobile1  ").
     */
    @ParameterizedTest
    @CsvSource({
        "WEB, Web Platform, WEB, Web Platform",
        "API2, Backend Service, API2, Backend Service",
        "A, X, A, X",
        "A123456789, Max Key Length Project, A123456789, Max Key Length Project",
        "'   mobile1  ', '  Mobile Application  ', MOBILE1, Mobile Application"
    })
    void shouldAddProjectForValidAndBoundaryInputs(
            String inputKey, String inputName, String expectedKey, String expectedName) {
        Project created = manager.addProject(inputKey, inputName);

        assertNotNull(created, "Created project should not be null.");
        assertEquals(1L, created.getId(), "First created project should receive ID 1.");
        assertEquals(expectedKey, created.getKey(), "Project key should be trimmed and uppercased.");
        assertEquals(expectedName, created.getName(), "Project name should be trimmed.");
        assertNotNull(created.getBoard(), "Created project should have an initialized board.");
        assertEquals(1, manager.getProjects().size(), "Manager should contain exactly one registered project.");
        assertSame(created, manager.getProjects().get(0), "Registered project should match the returned instance.");
    }

    /*
     * Verifies addProject when registering multiple projects in sequence (2 and 4 projects),
     * checking consecutive ID generation and collection size.
     */
    @ParameterizedTest
    @ValueSource(ints = {2, 4})
    void shouldAssignSequentialIdsWhenAddingMultipleProjects(int projectCount) {
        for (int i = 1; i <= projectCount; i++) {
            Project project = manager.addProject("PRJ" + i, "Project " + i);
            assertEquals(i, project.getId(), "Project ID should increment sequentially.");
        }

        assertEquals(projectCount, manager.getProjects().size(),
                "Manager should store all sequentially created projects.");
    }

    /*
     * Verifies addProject throws InvalidModelException for invalid and boundary-exceeding keys:
     * null, empty, whitespace-only, starting with a digit ("1WEB", "9"), 11 characters ("A1234567890"),
     * and keys containing disallowed symbols ("WEB-1", "PL_1", "WEB!").
     */
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t\n", "1WEB", "9", "A1234567890", "WEB-1", "PL_1", "WEB!"})
    void shouldThrowExceptionWhenAddProjectKeyIsInvalid(String invalidKey) {
        assertThrows(InvalidModelException.class,
                () -> manager.addProject(invalidKey, "Valid Project Name"),
                "Invalid project key should cause InvalidModelException.");
        assertTrue(manager.getProjects().isEmpty(),
                "No project should be registered when key validation fails.");
    }

    /*
     * Verifies addProject throws InvalidModelException for invalid project names:
     * null, empty string, spaces, tab, and newline characters.
     */
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t", "\n"})
    void shouldThrowExceptionWhenAddProjectNameIsInvalid(String invalidName) {
        assertThrows(InvalidModelException.class,
                () -> manager.addProject("WEB", invalidName),
                "Null or blank project name should cause InvalidModelException.");
        assertTrue(manager.getProjects().isEmpty(),
                "No project should be registered when name validation fails.");
    }

    /*
     * Verifies addProject throws InvalidModelException for duplicate project keys,
     * including boundary case-insensitive and whitespace-padded variants ("WEB", "web", "WeB", "  web  ").
     */
    @ParameterizedTest
    @ValueSource(strings = {"WEB", "web", "WeB", "  web  "})
    void shouldThrowExceptionWhenProjectKeyAlreadyExists(String duplicateKey) {
        manager.addProject("WEB", "Initial Project");

        assertThrows(InvalidModelException.class,
                () -> manager.addProject(duplicateKey, "Duplicate Project"),
                "Duplicate project key should cause InvalidModelException.");
        assertEquals(1, manager.getProjects().size(),
                "Project count should remain unchanged after a duplicate key error.");
    }

    /*
     * Verifies addUser for valid data ("jkowalski", "user.name_1") and boundary data:
     * 1-character username and full name ("a", "B") and surrounding whitespace ("  olek  ").
     */
    @ParameterizedTest
    @CsvSource({
        "jkowalski, Jan Kowalski, jkowalski, Jan Kowalski",
        "a, B, a, B",
        "user.name_1, Anna Maria Nowak, user.name_1, Anna Maria Nowak",
        "'  olek  ', '  Oleksandr Holobokov  ', olek, Oleksandr Holobokov"
    })
    void shouldAddUserForValidAndBoundaryInputs(
            String inputUsername, String inputFullName, String expectedUsername, String expectedFullName) {
        User created = manager.addUser(inputUsername, inputFullName);

        assertNotNull(created, "Created user should not be null.");
        assertEquals(1L, created.getId(), "First created user should receive ID 1.");
        assertEquals(expectedUsername, created.getUsername(), "Username should be trimmed.");
        assertEquals(expectedFullName, created.getFullName(), "Full name should be trimmed.");
        assertEquals(1, manager.getUsers().size(), "Manager should contain exactly one registered user.");
        assertSame(created, manager.getUsers().get(0), "Registered user should match the returned instance.");
    }

    /*
     * Verifies addUser when registering multiple users in sequence (2 and 4 users),
     * confirming consecutive ID generation.
     */
    @ParameterizedTest
    @ValueSource(ints = {2, 4})
    void shouldAssignSequentialIdsWhenAddingMultipleUsers(int userCount) {
        for (int i = 1; i <= userCount; i++) {
            User user = manager.addUser("user" + i, "Full Name " + i);
            assertEquals(i, user.getId(), "User ID should increment sequentially.");
        }

        assertEquals(userCount, manager.getUsers().size(),
                "Manager should store all sequentially created users.");
    }

    /*
     * Verifies addUser throws InvalidModelException when username is null, empty, or whitespace-only.
     */
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t", "\n"})
    void shouldThrowExceptionWhenAddUserUsernameIsInvalid(String invalidUsername) {
        assertThrows(InvalidModelException.class,
                () -> manager.addUser(invalidUsername, "Jan Kowalski"),
                "Null or blank username should cause InvalidModelException.");
        assertTrue(manager.getUsers().isEmpty(),
                "No user should be registered when username validation fails.");
    }

    /*
     * Verifies addUser throws InvalidModelException when full name is null, empty, or whitespace-only.
     */
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t", "\n"})
    void shouldThrowExceptionWhenAddUserFullNameIsInvalid(String invalidFullName) {
        assertThrows(InvalidModelException.class,
                () -> manager.addUser("jkowalski", invalidFullName),
                "Null or blank full name should cause InvalidModelException.");
        assertTrue(manager.getUsers().isEmpty(),
                "No user should be registered when full name validation fails.");
    }

    /*
     * Verifies addUser throws InvalidModelException for duplicate usernames,
     * including boundary case-insensitive and whitespace-padded variants.
     */
    @ParameterizedTest
    @ValueSource(strings = {"jkowalski", "JKOWALSKI", "Jkowalski", "  jkowalski  "})
    void shouldThrowExceptionWhenUsernameAlreadyExists(String duplicateUsername) {
        manager.addUser("jkowalski", "Jan Kowalski");

        assertThrows(InvalidModelException.class,
                () -> manager.addUser(duplicateUsername, "Another Person"),
                "Duplicate username should cause InvalidModelException.");
        assertEquals(1, manager.getUsers().size(),
                "User count should remain unchanged after a duplicate username error.");
    }

    /*
     * Verifies assignUserToProject for valid single assignment (1 project, 1 user) and boundary
     * many-to-many cardinalities (1 project with multiple users, multiple projects for 1 user, and 2x2).
     */
    @ParameterizedTest
    @CsvSource({
        "1, 1",
        "1, 3",
        "3, 1",
        "2, 2"
    })
    void shouldAssignUsersToProjectsForValidAndBoundaryCounts(int projectCount, int userCount) {
        for (int p = 1; p <= projectCount; p++) {
            manager.addProject("PRJ" + p, "Project " + p);
        }
        for (int u = 1; u <= userCount; u++) {
            manager.addUser("user" + u, "User " + u);
        }

        for (Project project : manager.getProjects()) {
            for (User user : manager.getUsers()) {
                manager.assignUserToProject(project, user);
                assertTrue(project.getMembers().contains(user),
                        "Project members list should contain the assigned user.");
                assertTrue(user.getProjects().contains(project),
                        "User projects list should contain the assigned project.");
            }
            assertEquals(userCount, project.getMembers().size(),
                    "Project should contain all assigned users.");
        }

        for (User user : manager.getUsers()) {
            assertEquals(projectCount, user.getProjects().size(),
                    "User should belong to all assigned projects.");
        }
    }

    private static Stream<Arguments> invalidAssignUserToProjectArguments() {
        Project freshProject = Project.builder().id(1L).key("WEB").name("Web").build();
        User freshUser = User.builder().id(1L).username("jan").fullName("Jan Kowalski").build();

        Project projectWithMember = Project.builder().id(2L).key("API").name("API").build();
        User existingMember = User.builder().id(2L).username("anna").fullName("Anna Nowak").build();
        projectWithMember.addMember(existingMember);

        return Stream.of(
                Arguments.of(null, freshUser),
                Arguments.of(freshProject, null),
                Arguments.of(null, null),
                Arguments.of(projectWithMember, existingMember)
        );
    }

    /*
     * Verifies assignUserToProject throws InvalidModelException for invalid inputs:
     * null project, null user, both null, or assigning a user already belonging to the project.
     */
    @ParameterizedTest
    @MethodSource("invalidAssignUserToProjectArguments")
    void shouldThrowExceptionWhenAssignUserToProjectArgumentsAreInvalid(Project project, User user) {
        assertThrows(InvalidModelException.class,
                () -> manager.assignUserToProject(project, user),
                "Null entity or duplicate membership should cause InvalidModelException.");
    }

    /*
     * Verifies addIssue for valid inputs with an assigned project member across all Priority enum values,
     * checking default TO_DO status, key generation ("WEB-1"), board registration, and user assignment.
     */
    @ParameterizedTest
    @EnumSource(Priority.class)
    void shouldAddIssueWithAssignedMemberForAllPriorities(Priority priority) {
        Project project = manager.addProject("WEB", "Web App");
        User assignee = manager.addUser("jkowalski", "Jan Kowalski");
        manager.assignUserToProject(project, assignee);

        Issue issue = manager.addIssue(project, "Implement authentication", priority, assignee);

        assertNotNull(issue, "Created issue should not be null.");
        assertEquals(1L, issue.getId(), "First created issue should receive ID 1.");
        assertEquals("WEB-1", issue.getIssueKey(), "First issue in project WEB should have key WEB-1.");
        assertEquals("Implement authentication", issue.getTitle(), "Issue title should match input.");
        assertEquals(IssueStatus.TO_DO, issue.getStatus(), "Newly created issue should start in TO_DO status.");
        assertEquals(priority, issue.getPriority(), "Issue priority should match the requested priority.");
        assertSame(project, issue.getProject(), "Issue should reference its owning project.");
        assertSame(assignee, issue.getAssignee(), "Issue should reference the assigned project member.");
        assertTrue(project.getIssues().contains(issue), "Project should contain the created issue.");
        assertTrue(project.getBoard().getIssues().contains(issue), "Project board should contain the created issue.");
        assertTrue(assignee.getAssignedIssues().contains(issue), "Assignee should list the created issue.");
    }

    private static Stream<Arguments> boundaryAddIssueArguments() {
        return Stream.of(
                Arguments.of("  X  ", null, "X", Priority.LOW, 2, "WEB-2"),
                Arguments.of("  Configure CI  ", Priority.HIGHEST, "Configure CI", Priority.HIGHEST, 3, "WEB-3")
        );
    }

    /*
     * Verifies addIssue for boundary inputs: unassigned issue (assignee == null), omitted priority
     * defaulting to Priority.LOW, 1-character padded title ("  X  "), and independent per-project
     * key sequences (WEB-1..WEB-n vs API-1).
     */
    @ParameterizedTest
    @MethodSource("boundaryAddIssueArguments")
    void shouldAddIssueForBoundaryInputsAndIndependentProjectCounters(
            String rawTitle, Priority inputPriority, String expectedTitle,
            Priority expectedPriority, int webIssueCount, String expectedLastWebKey) {
        Project web = manager.addProject("WEB", "Web App");
        Project api = manager.addProject("API", "API App");

        Issue firstWebIssue = manager.addIssue(web, rawTitle, inputPriority, null);
        assertEquals("WEB-1", firstWebIssue.getIssueKey(), "First WEB issue key should be WEB-1.");
        assertEquals(expectedTitle, firstWebIssue.getTitle(), "Issue title should be trimmed.");
        assertEquals(expectedPriority, firstWebIssue.getPriority(), "Null priority should default to LOW.");
        assertNull(firstWebIssue.getAssignee(), "Unassigned issue should have null assignee.");

        Issue lastWebIssue = firstWebIssue;
        for (int i = 2; i <= webIssueCount; i++) {
            lastWebIssue = manager.addIssue(web, "Follow-up " + i, Priority.MID, null);
        }
        Issue firstApiIssue = manager.addIssue(api, "Initial API endpoint", Priority.LOW, null);

        assertEquals(expectedLastWebKey, lastWebIssue.getIssueKey(),
                "Subsequent issues in WEB should increment the WEB counter.");
        assertEquals("API-1", firstApiIssue.getIssueKey(),
                "Issues in a second project should start an independent sequence at API-1.");
        assertEquals(webIssueCount + 1L, firstApiIssue.getId(),
                "Global issue ID should continue incrementing across projects.");
    }

    private static Stream<Arguments> invalidAddIssueArguments() {
        Project validProject = Project.builder().id(1L).key("WEB").name("Web").build();
        User outsider = User.builder().id(1L).username("outsider").fullName("Outside User").build();

        return Stream.of(
                Arguments.of(null, "Valid Title", Priority.MID, null),
                Arguments.of(validProject, null, Priority.MID, null),
                Arguments.of(validProject, "", Priority.MID, null),
                Arguments.of(validProject, "   ", Priority.MID, null),
                Arguments.of(validProject, "Valid Title", Priority.HIGH, outsider)
        );
    }

    /*
     * Verifies addIssue throws InvalidModelException for invalid inputs:
     * null project, null/empty/blank title, or an assignee who is not a member of the project.
     */
    @ParameterizedTest
    @MethodSource("invalidAddIssueArguments")
    void shouldThrowExceptionWhenAddIssueArgumentsAreInvalid(
            Project project, String title, Priority priority, User assignee) {
        assertThrows(InvalidModelException.class,
                () -> manager.addIssue(project, title, priority, assignee),
                "Invalid addIssue parameters should cause InvalidModelException.");
    }

    /*
     * Verifies updateIssue for valid transitions across every IssueStatus value while reassigning
     * an issue from one project member to another and updating both users' assigned lists.
     */
    @ParameterizedTest
    @EnumSource(IssueStatus.class)
    void shouldUpdateIssueStatusAndReassignBetweenMembers(IssueStatus targetStatus) {
        Project project = manager.addProject("WEB", "Web App");
        User firstMember = manager.addUser("u1", "User One");
        User secondMember = manager.addUser("u2", "User Two");
        manager.assignUserToProject(project, firstMember);
        manager.assignUserToProject(project, secondMember);
        Issue issue = manager.addIssue(project, "Implement feature", Priority.MID, firstMember);

        manager.updateIssue(issue, targetStatus, secondMember);

        assertEquals(targetStatus, issue.getStatus(), "Issue status should be updated to target status.");
        assertSame(secondMember, issue.getAssignee(), "Issue assignee should change to the second member.");
        assertFalse(firstMember.getAssignedIssues().contains(issue),
                "Previous assignee should no longer contain the reassigned issue.");
        assertTrue(secondMember.getAssignedIssues().contains(issue),
                "New assignee should contain the reassigned issue.");
    }

    /*
     * Verifies updateIssue for boundary assignee transitions across every IssueStatus value:
     * keeping the same assignee (no duplicate entry), unassigning to null, and updating an already unassigned issue.
     */
    @ParameterizedTest
    @EnumSource(IssueStatus.class)
    void shouldHandleBoundaryAssigneeTransitionsOnUpdateIssue(IssueStatus targetStatus) {
        Project project = manager.addProject("WEB", "Web App");
        User member = manager.addUser("u1", "User One");
        manager.assignUserToProject(project, member);
        Issue issue = manager.addIssue(project, "Refactor service", Priority.HIGH, member);

        manager.updateIssue(issue, targetStatus, member);
        assertSame(member, issue.getAssignee(), "Assignee should remain unchanged when reassigned to self.");
        assertEquals(1, member.getAssignedIssues().size(),
                "Reassigning the same user should not duplicate the assigned issue.");

        manager.updateIssue(issue, targetStatus, null);
        assertNull(issue.getAssignee(), "Issue assignee should become null after unassignment.");
        assertTrue(member.getAssignedIssues().isEmpty(),
                "Unassigned user should have the issue removed from assigned issues.");

        manager.updateIssue(issue, targetStatus, null);
        assertEquals(targetStatus, issue.getStatus(), "Status should update even when issue remains unassigned.");
        assertNull(issue.getAssignee(), "Assignee should remain null.");
    }

    private static Stream<Arguments> invalidUpdateIssueArguments() {
        Project project = Project.builder().id(1L).key("WEB").name("Web").build();
        User member = User.builder().id(1L).username("member").fullName("Project Member").build();
        User outsider = User.builder().id(2L).username("outsider").fullName("Outside User").build();
        project.addMember(member);

        Issue projectIssue = Issue.builder().id(1L).issueKey("WEB-1").title("Task").project(project).build();
        Issue orphanIssue = Issue.builder().id(2L).issueKey("ORP-1").title("Orphan").build();

        return Stream.of(
                Arguments.of(null, IssueStatus.DONE, null),
                Arguments.of(projectIssue, null, member),
                Arguments.of(projectIssue, IssueStatus.DONE, outsider),
                Arguments.of(orphanIssue, IssueStatus.DONE, member)
        );
    }

    /*
     * Verifies updateIssue throws InvalidModelException for invalid inputs:
     * null issue, null status, assignee outside the issue's project, or non-null assignee on an orphan issue.
     */
    @ParameterizedTest
    @MethodSource("invalidUpdateIssueArguments")
    void shouldThrowExceptionWhenUpdateIssueArgumentsAreInvalid(
            Issue issue, IssueStatus newStatus, User newAssignee) {
        assertThrows(InvalidModelException.class,
                () -> manager.updateIssue(issue, newStatus, newAssignee),
                "Invalid updateIssue arguments should cause InvalidModelException.");
    }
}
