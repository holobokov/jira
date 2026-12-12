package pl.polsl.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.Singular;
import lombok.SuperBuilder;
import lombok.ToString;
import pl.polsl.enums.IssueStatus;
import pl.polsl.enums.Priority;
import pl.polsl.exceptions.InvalidModelException;

/**
 * Represents an issue tracked in a project.
 *
 * @author Oleksandr Holobokov
 * @version 1.2
 */
@Getter
@ToString
@SuperBuilder
public class Issue {

    /** The numeric issue identifier. */
    private final long id;
    /** The human-readable issue key. */
    private final String issueKey;
    /** The issue title. */
    private String title;
    /** The optional issue description. */
    @Setter
    private String description;
    /** The current issue status. */
    private IssueStatus status;
    /** The issue priority. */
    private Priority priority;
    /** The project containing this issue. */
    @ToString.Exclude
    private Project project;
    /** The user who reported this issue. */
    @ToString.Exclude
    private User reporter;
    /** The user assigned to this issue. */
    @Setter
    @ToString.Exclude
    private User assignee;
    /** The comments associated with this issue. */
    @Getter(AccessLevel.NONE)
    @Singular("addComment")
    @ToString.Exclude
    private List<Comment> comments;

    /**
     * Creates and validates an issue from Lombok super-builder values,
     * applying default {@link IssueStatus#TO_DO} and {@link Priority#LOW} values when omitted.
     *
     * @param builder source of the issue values
     * @throws InvalidModelException if {@code issueKey} or {@code title} is missing
     */
    protected Issue(IssueBuilder<?, ?> builder) {
        if (builder.issueKey == null || builder.issueKey.isBlank()) {
            throw new InvalidModelException("Issue key cannot be empty.");
        }
        if (builder.title == null || builder.title.isBlank()) {
            throw new InvalidModelException("Issue title cannot be empty.");
        }
        this.id = builder.id;
        this.issueKey = builder.issueKey.trim();
        this.title = builder.title.trim();
        this.description = builder.description;
        this.status = builder.status != null ? builder.status : IssueStatus.TO_DO;
        this.priority = builder.priority != null ? builder.priority : Priority.LOW;
        this.project = builder.project;
        this.reporter = builder.reporter;
        this.assignee = builder.assignee;
        this.comments = new ArrayList<>();
        if (builder.comments != null) {
            for (Comment comment : builder.comments) {
                if (comment != null) {
                    this.comments.add(comment);
                }
            }
        }
    }

    /**
     * Associates the issue with a project when a non-null project is supplied.
     *
     * @param project project to associate with the issue
     */
    void setProject(Project project) {
        if (project != null) {
            this.project = project;
        }
    }

    /**
     * Sets the user who reported the issue when a non-null user is supplied.
     *
     * @param user reporting user
     */
    void setReporter(User user) {
        if (user != null) {
            this.reporter = user;
        }
    }

    /**
     * Updates the issue title.
     *
     * @param title new issue title
     * @throws InvalidModelException if {@code title} is {@code null} or blank
     */
    public void setTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new InvalidModelException("Issue title cannot be empty.");
        }
        this.title = title.trim();
    }

    /**
     * Updates the issue status.
     *
     * @param status new issue status
     * @throws InvalidModelException if {@code status} is {@code null}
     */
    public void setStatus(IssueStatus status) {
        if (status == null) {
            throw new InvalidModelException("Issue status cannot be null.");
        }
        this.status = status;
    }

    /**
     * Updates the issue priority.
     *
     * @param priority new issue priority
     * @throws InvalidModelException if {@code priority} is {@code null}
     */
    public void setPriority(Priority priority) {
        if (priority == null) {
            throw new InvalidModelException("Issue priority cannot be null.");
        }
        this.priority = priority;
    }

    /**
     * Returns an unmodifiable view of the issue comments.
     *
     * @return unmodifiable issue comments
     */
    public List<Comment> getComments() {
        return Collections.unmodifiableList(comments);
    }

    /**
     * Replaces the issue comments with a defensive copy.
     *
     * @param comments replacement comments, or {@code null} for an empty list
     */
    public void setComments(List<Comment> comments) {
        this.comments = comments == null ? new ArrayList<>() : new ArrayList<>(comments);
    }

    /**
     * Base fluent super-builder populated by Lombok for {@link Issue} and its subclasses.
     *
     * @param <C> concrete {@link Issue} subtype being built
     * @param <B> concrete builder subtype
     */
    public static abstract class IssueBuilder<C extends Issue, B extends IssueBuilder<C, B>> {

        /**
         * Creates an empty issue builder.
         */
        protected IssueBuilder() {
        }
    }
}
