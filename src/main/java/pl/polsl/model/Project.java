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
 * Represents a project containing users and issues.
 *
 * @author Oleksandr Holobokov
 * @version 1.3
 */
@Getter
@ToString
public class Project {

    /** Project identifier. */
    private final long id;
    /** Unique project key. */
    private final String key;
    /** Project name. */
    private String name;
    /** Optional project description. */
    @Setter
    private String description;
    /** Project owner. */
    @Setter
    @ToString.Exclude
    private User owner;
    /** Users participating in the project. */
    @Getter(AccessLevel.NONE)
    @ToString.Exclude
    private List<User> members;
    /** Issues belonging to the project. */
    @Getter(AccessLevel.NONE)
    @ToString.Exclude
    private List<Issue> issues;
    /** Board associated with the project. */
    @ToString.Exclude
    private final Board board;

    /**
     * Creates and validates a project from builder values.
     *
     * @param id project identifier
     * @param key unique project key
     * @param name project name
     * @param description optional project description
     * @param owner optional project owner
     * @param members initial project members
     * @param issues initial project issues
     * @throws InvalidModelException if {@code key} or {@code name} is missing
     */
    @Builder
    private Project(long id, String key, String name, String description, User owner,
                    @Singular("addMember") List<User> members,
                    @Singular("addIssue") List<Issue> issues) {
        if (key == null || key.isBlank()) {
            throw new InvalidModelException("Project key cannot be empty.");
        }
        if (name == null || name.isBlank()) {
            throw new InvalidModelException("Project name cannot be empty.");
        }
        this.id = id;
        this.key = key.trim().toUpperCase();
        this.name = name.trim();
        this.description = description;
        this.owner = owner;
        this.members = new ArrayList<>();
        if (members != null) {
            for (User member : members) {
                if (member != null) {
                    addMember(member);
                }
            }
        }
        this.issues = new ArrayList<>();
        this.board = Board.builder()
                .id(this.id)
                .name(this.name + " Board")
                .project(this)
                .build();
        if (issues != null) {
            for (Issue issue : issues) {
                if (issue != null) {
                    addIssue(issue);
                }
            }
        }
    }

    /**
     * Adds a user to the project if not already present and synchronizes the user relationship.
     *
     * @param user member to add
     * @throws InvalidModelException if {@code user} is {@code null}
     */
    public void addMember(User user) {
        if (user == null) {
            throw new InvalidModelException("User cannot be null.");
        }
        if (!members.contains(user)) {
            members.add(user);
            user.assignToProject(this);
        }
    }

    /**
     * Adds an issue to the project and associates the issue with this project.
     *
     * @param issue issue to add
     * @throws InvalidModelException if {@code issue} is {@code null}
     */
    public void addIssue(Issue issue) {
        if (issue == null) {
            throw new InvalidModelException("Issue cannot be null.");
        }
        if (!issues.contains(issue)) {
            issues.add(issue);
            issue.setProject(this);
            if (!board.getIssues().contains(issue)) {
                board.addIssue(issue);
            }
        }
    }

    /**
     * Updates the project name.
     *
     * @param name new project name
     * @throws InvalidModelException if {@code name} is {@code null} or blank
     */
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new InvalidModelException("Project name cannot be empty.");
        }
        this.name = name.trim();
    }

    /**
     * Returns an unmodifiable view of the project members.
     *
     * @return project members
     */
    public List<User> getMembers() {
        return Collections.unmodifiableList(members);
    }

    /**
     * Replaces project members with a defensive copy.
     *
     * @param members replacement members, or {@code null} for an empty list
     */
    public void setMembers(List<User> members) {
        this.members = members == null ? new ArrayList<>() : new ArrayList<>(members);
    }

    /**
     * Returns an unmodifiable view of the project issues.
     *
     * @return project issues
     */
    public List<Issue> getIssues() {
        return Collections.unmodifiableList(issues);
    }

    /**
     * Replaces project issues with a defensive copy.
     *
     * @param issues replacement issues, or {@code null} for an empty list
     */
    public void setIssues(List<Issue> issues) {
        this.issues = issues == null ? new ArrayList<>() : new ArrayList<>(issues);
    }
}
