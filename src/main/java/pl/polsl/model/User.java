package pl.polsl.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.Singular;
import lombok.ToString;
import pl.polsl.exceptions.InvalidModelException;

/**
 * Represents an application user who can participate in projects and issues.
 *
 * @author Oleksandr Holobokov
 * @version 1.3
 */
@Getter
@ToString
public class User {

    /** User identifier. */
    private final long id;
    /** Unique username. */
    private String username;
    /** User's full name. */
    private String fullName;
    /** Optional user email address. */
    @Setter
    private String email;
    /** Projects assigned to the user. */
    @Getter(AccessLevel.NONE)
    @ToString.Exclude
    private List<Project> projects;
    /** Issues reported by the user. */
    @Getter(AccessLevel.NONE)
    @ToString.Exclude
    private List<Issue> reportedIssues;
    /** Issues assigned to the user. */
    @Getter(AccessLevel.NONE)
    @ToString.Exclude
    private List<Issue> assignedIssues;
    /** Comments authored by the user. */
    @Getter(AccessLevel.NONE)
    @ToString.Exclude
    private List<Comment> comments;

    /**
     * Creates and validates a user from builder values.
     *
     * @param id user identifier
     * @param username unique username
     * @param fullName user's full name
     * @param email optional email address
     * @param projects initial assigned projects
     * @param reportedIssues initial reported issues
     * @param assignedIssues initial assigned issues
     * @param comments initial authored comments
     * @throws InvalidModelException if {@code username} or {@code fullName} is missing
     */
    @Builder
    private User(long id, String username, String fullName, String email,
                 @Singular("addProject") List<Project> projects,
                 @Singular("addReportedIssue") List<Issue> reportedIssues,
                 @Singular("addAssignedIssue") List<Issue> assignedIssues,
                 @Singular("addComment") List<Comment> comments) {
        if (username == null || username.isBlank()) {
            throw new InvalidModelException("Username cannot be empty.");
        }
        if (fullName == null || fullName.isBlank()) {
            throw new InvalidModelException("Full name cannot be empty.");
        }
        this.id = id;
        this.username = username.trim();
        this.fullName = fullName.trim();
        this.email = email;
        this.projects = new ArrayList<>();
        if (projects != null) {
            for (Project project : projects) {
                if (project != null) {
                    assignToProject(project);
                }
            }
        }
        this.reportedIssues = new ArrayList<>();
        if (reportedIssues != null) {
            for (Issue issue : reportedIssues) {
                if (issue != null && !this.reportedIssues.contains(issue)) {
                    this.reportedIssues.add(issue);
                }
            }
        }
        this.assignedIssues = new ArrayList<>();
        if (assignedIssues != null) {
            for (Issue issue : assignedIssues) {
                if (issue != null) {
                    assignIssue(issue);
                }
            }
        }
        this.comments = new ArrayList<>();
        if (comments != null) {
            for (Comment comment : comments) {
                if (comment != null) {
                    this.comments.add(comment);
                }
            }
        }
    }

    /**
     * Associates the user with a project if not already present.
     *
     * @param project project to assign to the user
     * @throws InvalidModelException if {@code project} is {@code null}
     */
    public void assignToProject(Project project) {
        if (project == null) {
            throw new InvalidModelException("Project cannot be null.");
        }
        if (!projects.contains(project)) {
            projects.add(project);
        }
    }

    /**
     * Records an issue assigned to this user if not already present.
     *
     * @param issue issue assigned to the user
     * @throws InvalidModelException if {@code issue} is {@code null}
     */
    public void assignIssue(Issue issue) {
        if (issue == null) {
            throw new InvalidModelException("Issue cannot be null.");
        }
        if (!assignedIssues.contains(issue)) {
            assignedIssues.add(issue);
        }
    }

    /**
     * Removes an issue from this user's assigned issues list.
     *
     * @param issue issue to unassign
     * @throws InvalidModelException if {@code issue} is {@code null}
     */
    public void unassignIssue(Issue issue) {
        if (issue == null) {
            throw new InvalidModelException("Issue cannot be null.");
        }
        assignedIssues.remove(issue);
    }

    /**
     * Records an issue reported by this user if not already present.
     *
     * @param issue issue reported by the user
     * @throws InvalidModelException if {@code issue} is {@code null}
     */
    public void reportIssue(Issue issue) {
        if (issue == null) {
            throw new InvalidModelException("Issue cannot be null.");
        }
        if (!reportedIssues.contains(issue)) {
            reportedIssues.add(issue);
            issue.setReporter(this);
        }
    }

    /**
     * Updates the username.
     *
     * @param username new username
     * @throws InvalidModelException if {@code username} is {@code null} or blank
     */
    public void setUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new InvalidModelException("Username cannot be empty.");
        }
        this.username = username.trim();
    }

    /**
     * Updates the user's full name.
     *
     * @param fullName new full name
     * @throws InvalidModelException if {@code fullName} is {@code null} or blank
     */
    public void setFullName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            throw new InvalidModelException("Full name cannot be empty.");
        }
        this.fullName = fullName.trim();
    }

    /**
     * Returns an unmodifiable view of the user's projects.
     *
     * @return user projects
     */
    public List<Project> getProjects() {
        return Collections.unmodifiableList(projects);
    }

    /**
     * Replaces the user's projects with a defensive copy.
     *
     * @param projects replacement projects, or {@code null} for an empty list
     */
    public void setProjects(List<Project> projects) {
        this.projects = projects == null ? new ArrayList<>() : new ArrayList<>(projects);
    }

    /**
     * Returns an unmodifiable view of the user's reported issues.
     *
     * @return reported issues
     */
    public List<Issue> getReportedIssues() {
        return Collections.unmodifiableList(reportedIssues);
    }

    /**
     * Replaces reported issues with a defensive copy.
     *
     * @param reportedIssues replacement issues, or {@code null} for an empty list
     */
    public void setReportedIssues(List<Issue> reportedIssues) {
        this.reportedIssues = reportedIssues == null
                ? new ArrayList<>() : new ArrayList<>(reportedIssues);
    }

    /**
     * Returns an unmodifiable view of the user's assigned issues.
     *
     * @return assigned issues
     */
    public List<Issue> getAssignedIssues() {
        return Collections.unmodifiableList(assignedIssues);
    }

    /**
     * Replaces assigned issues with a defensive copy.
     *
     * @param assignedIssues replacement issues, or {@code null} for an empty list
     */
    public void setAssignedIssues(List<Issue> assignedIssues) {
        this.assignedIssues = assignedIssues == null
                ? new ArrayList<>() : new ArrayList<>(assignedIssues);
    }

    /**
     * Returns an unmodifiable view of the user's comments.
     *
     * @return user comments
     */
    public List<Comment> getComments() {
        return Collections.unmodifiableList(comments);
    }

    /**
     * Replaces comments with a defensive copy.
     *
     * @param comments replacement comments, or {@code null} for an empty list
     */
    public void setComments(List<Comment> comments) {
        this.comments = comments == null ? new ArrayList<>() : new ArrayList<>(comments);
    }
}
