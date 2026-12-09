package pl.polsl.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import pl.polsl.enums.IssueStatus;
import pl.polsl.enums.Priority;
import pl.polsl.exceptions.InvalidModelException;

/**
 * Manages in-memory application state as well as automatic ID and per-project
 * issue key sequence generation.
 *
 * @author Oleksandr Holobokov
 * @version 1.1
 */
public class JiraManager {

    /** Pattern required for normalized project keys (1-10 uppercase alphanumeric characters starting with a letter). */
    private static final String PROJECT_KEY_PATTERN = "[A-Z][A-Z0-9]{0,9}";

    /** All projects registered in the application. */
    private final List<Project> projects;
    /** All users registered in the application. */
    private final List<User> users;

    /** Next issue sequence number tracked independently per project ID. */
    private final Map<Long, Long> projectIssueCounters = new HashMap<>();

    /** Next identifier assigned to a new project. */
    private long nextProjectId;
    /** Next identifier assigned to a new user. */
    private long nextUserId;
    /** Next identifier assigned to a new issue. */
    private long nextIssueId;

    /**
     * Creates an empty manager with ID counters starting at 1.
     */
    public JiraManager() {
        this.projects = new ArrayList<>();
        this.users = new ArrayList<>();
        this.nextProjectId = 1L;
        this.nextUserId = 1L;
        this.nextIssueId = 1L;
    }

    /**
     * Creates and registers a new project with a normalized unique key and an
     * automatically generated ID.
     *
     * @param key unique project key (e.g., {@code WEB})
     * @param name project name
     * @return created project
     * @throws InvalidModelException if project data is missing, malformed, or duplicates an existing key
     */
    public Project addProject(String key, String name) {
        if (key == null || key.isBlank()) {
            throw new InvalidModelException("Project key cannot be empty.");
        }
        String normalizedKey = key.trim().toUpperCase();
        if (!normalizedKey.matches(PROJECT_KEY_PATTERN)) {
            throw new InvalidModelException(
                    "Project key must be 1-10 alphanumeric characters starting with a letter (e.g., WEB).");
        }
        for (Project existing : projects) {
            if (normalizedKey.equalsIgnoreCase(existing.getKey().trim())) {
                throw new InvalidModelException("Project key already exists: " + normalizedKey);
            }
        }

        String normalizedName = name != null ? name.trim() : null;
        Project project = Project.builder()
                .id(nextProjectId)
                .key(normalizedKey)
                .name(normalizedName)
                .build();
        nextProjectId++;
        projects.add(project);
        return project;
    }

    /**
     * Creates and registers a new user with a unique username and an
     * automatically generated ID.
     *
     * @param username unique username
     * @param fullName user's full name
     * @return created user
     * @throws InvalidModelException if user data is missing or username already exists
     */
    public User addUser(String username, String fullName) {
        String normalizedUsername = username != null ? username.trim() : null;
        String normalizedFullName = fullName != null ? fullName.trim() : null;

        if (normalizedUsername != null && !normalizedUsername.isEmpty()) {
            for (User existing : users) {
                if (normalizedUsername.equalsIgnoreCase(existing.getUsername().trim())) {
                    throw new InvalidModelException("Username already exists: " + normalizedUsername);
                }
            }
        }

        User user = User.builder()
                .id(nextUserId)
                .username(normalizedUsername)
                .fullName(normalizedFullName)
                .build();
        nextUserId++;
        users.add(user);
        return user;
    }

    /**
     * Creates a new issue in the specified project, automatically assigning a
     * global ID and an independent per-project issue key formatted as {@code KEY-SEQ}.
     *
     * @param project target project
     * @param title issue title
     * @param priority issue priority
     * @param assignee assigned user (may be {@code null})
     * @return created issue
     * @throws InvalidModelException if project is missing, assignee is not a project member, or issue data is invalid
     */
    public Issue addIssue(Project project, String title, Priority priority, User assignee) {
        if (project == null) {
            throw new InvalidModelException("Select a project for the issue.");
        }
        if (assignee != null && !isUserAssignedToProject(project, assignee)) {
            throw new InvalidModelException("User is not assigned to the selected project.");
        }

        long nextNumForProject = projectIssueCounters.getOrDefault(project.getId(), 1L);
        String issueKey = project.getKey() + "-" + nextNumForProject;
        String normalizedTitle = title != null ? title.trim() : null;

        Issue issue = Issue.builder()
                .id(nextIssueId)
                .issueKey(issueKey)
                .title(normalizedTitle)
                .status(IssueStatus.TO_DO)
                .priority(priority)
                .assignee(assignee)
                .project(project)
                .build();

        nextIssueId++;
        projectIssueCounters.put(project.getId(), nextNumForProject + 1L);
        project.addIssue(issue);

        if (assignee != null) {
            assignee.assignIssue(issue);
        }

        return issue;
    }

    /**
     * Updates the workflow status and assignee of an existing issue while
     * enforcing project membership rules and maintaining bidirectional user links.
     *
     * @param issue issue to update
     * @param newStatus new workflow status
     * @param newAssignee new assigned user, or {@code null} to unassign
     * @throws InvalidModelException if {@code issue} or {@code newStatus} is {@code null},
     *                               or {@code newAssignee} is not a member of the issue's project
     */
    public void updateIssue(Issue issue, IssueStatus newStatus, User newAssignee) {
        if (issue == null) {
            throw new InvalidModelException("Select an issue to update.");
        }
        if (newStatus == null) {
            throw new InvalidModelException("Issue status cannot be null.");
        }
        Project project = issue.getProject();
        if (newAssignee != null && (project == null || !isUserAssignedToProject(project, newAssignee))) {
            throw new InvalidModelException("User is not assigned to the selected project.");
        }

        User oldAssignee = issue.getAssignee();
        if (oldAssignee != null && !oldAssignee.equals(newAssignee)) {
            oldAssignee.unassignIssue(issue);
        }
        if (newAssignee != null) {
            newAssignee.assignIssue(issue);
        }

        issue.setStatus(newStatus);
        issue.setAssignee(newAssignee);
    }

    /**
     * Assigns a user to a project when both entities are provided and the user
     * is not already a member.
     *
     * @param project target project
     * @param user user to assign
     * @throws InvalidModelException if project or user is missing, or user is already a member
     */
    public void assignUserToProject(Project project, User user) {
        if (project == null) {
            throw new InvalidModelException("Select a project.");
        }
        if (user == null) {
            throw new InvalidModelException("Select a user.");
        }
        if (isUserAssignedToProject(project, user)) {
            throw new InvalidModelException("User is already assigned to the selected project.");
        }
        project.addMember(user);
    }

    /**
     * Checks whether the given user is assigned to the specified project.
     *
     * @param project target project
     * @param user user to check
     * @return {@code true} if the user is a member of the project
     */
    private boolean isUserAssignedToProject(Project project, User user) {
        return project.getMembers().contains(user);
    }

    /**
     * Returns an unmodifiable view of all projects.
     *
     * @return list of projects
     */
    public List<Project> getProjects() {
        return Collections.unmodifiableList(projects);
    }

    /**
     * Returns an unmodifiable view of all users.
     *
     * @return list of users
     */
    public List<User> getUsers() {
        return Collections.unmodifiableList(users);
    }
}
