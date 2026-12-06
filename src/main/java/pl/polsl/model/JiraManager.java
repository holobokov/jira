package pl.polsl.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import pl.polsl.enums.IssueStatus;
import pl.polsl.enums.Priority;
import pl.polsl.exceptions.InvalidModelException;

/**
 * Manages in-memory application state as well as automatic ID and issue key
 * generation.
 *
 * @author Oleksandr Holobokov
 * @version 1.0
 */
public class JiraManager {

    /** All projects registered in the application. */
    private final List<Project> projects;
    /** All users registered in the application. */
    private final List<User> users;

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
     * Creates and registers a new project with an automatically generated ID.
     *
     * @param key unique project key
     * @param name project name
     * @return created project
     * @throws InvalidModelException if project data is invalid
     */
    public Project addProject(String key, String name) {
        Project project = Project.builder()
                .id(nextProjectId)
                .key(key)
                .name(name)
                .build();
        nextProjectId++;
        projects.add(project);
        return project;
    }

    /**
     * Creates and registers a new user with an automatically generated ID.
     *
     * @param username unique username
     * @param fullName user's full name
     * @return created user
     * @throws InvalidModelException if user data is invalid
     */
    public User addUser(String username, String fullName) {
        User user = User.builder()
                .id(nextUserId)
                .username(username)
                .fullName(fullName)
                .build();
        nextUserId++;
        users.add(user);
        return user;
    }

    /**
     * Creates a new issue in the specified project, automatically assigning an ID
     * and an issue key formatted as {@code KEY-ID}.
     *
     * @param project target project
     * @param title issue title
     * @param priority issue priority
     * @param assignee assigned user (may be {@code null})
     * @return created issue
     * @throws InvalidModelException if project is missing or issue data is invalid
     */
    public Issue addIssue(Project project, String title, Priority priority, User assignee) {
        if (project == null) {
            throw new InvalidModelException("Należy wybrać projekt dla zadania");
        }

        String issueKey = project.getKey() + "-" + nextIssueId;
        Issue issue = Issue.builder()
                .id(nextIssueId)
                .issueKey(issueKey)
                .title(title)
                .status(IssueStatus.TO_DO)
                .priority(priority)
                .assignee(assignee)
                .project(project)
                .build();

        nextIssueId++;
        project.addIssue(issue);

        if (assignee != null) {
            List<Issue> updatedAssigned = new ArrayList<>(assignee.getAssignedIssues());
            updatedAssigned.add(issue);
            assignee.setAssignedIssues(updatedAssigned);
        }

        return issue;
    }

    /**
     * Assigns a user to a project when both entities are provided.
     *
     * @param project target project
     * @param user user to assign
     * @throws InvalidModelException if project or user is missing
     */
    public void assignUserToProject(Project project, User user) {
        if (project == null) {
            throw new InvalidModelException("Nie wybrano projektu");
        }
        if (user == null) {
            throw new InvalidModelException("Nie wybrano użytkownika");
        }
        project.addMember(user);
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