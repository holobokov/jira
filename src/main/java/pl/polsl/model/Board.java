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
 * Represents a board containing issues for a project.
 *
 * @author Oleksandr Holobokov
 * @version 1.3
 */
@Getter
@ToString
public class Board {

    /** Board identifier. */
    private final long id;
    /** Board name. */
    private String name;
    /** Project associated with this board. */
    @Setter
    @ToString.Exclude
    private Project project;
    /** Issues displayed on this board. */
    @Getter(AccessLevel.NONE)
    @ToString.Exclude
    private List<Issue> issues;

    /**
     * Creates and validates a board from builder values.
     *
     * @param id board identifier
     * @param name board name
     * @param project project associated with this board
     * @param issues initial issues displayed on this board
     * @throws InvalidModelException if {@code name} is missing
     */
    @Builder
    private Board(long id, String name, Project project,
                  @Singular("addIssue") List<Issue> issues) {
        if (name == null || name.isBlank()) {
            throw new InvalidModelException("Board name cannot be empty.");
        }
        this.id = id;
        this.name = name.trim();
        this.project = project;
        this.issues = new ArrayList<>();
        if (issues != null) {
            for (Issue issue : issues) {
                if (issue != null && !this.issues.contains(issue)) {
                    this.issues.add(issue);
                }
            }
        }
    }

    /**
     * Adds an issue to the board if it is not already present.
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
            if (project != null && !project.getIssues().contains(issue)) {
                project.addIssue(issue);
            }
        }
    }

    /**
     * Removes an issue from the board.
     *
     * @param issue issue to remove
     * @return {@code true} if the issue was removed
     * @throws InvalidModelException if {@code issue} is {@code null}
     */
    public boolean removeIssue(Issue issue) {
        if (issue == null) {
            throw new InvalidModelException("Issue cannot be null.");
        }
        return issues.remove(issue);
    }

    /**
     * Finds an issue by its key.
     *
     * @param issueKey key to search for
     * @return matching issue or {@code null} if it does not exist
     * @throws InvalidModelException if {@code issueKey} is {@code null} or blank
     */
    public Issue findIssueByKey(String issueKey) {
        if (issueKey == null || issueKey.isBlank()) {
            throw new InvalidModelException("Issue key cannot be empty.");
        }
        String normalizedKey = issueKey.trim();
        return issues.stream()
                .filter(issue -> issue != null && normalizedKey.equals(issue.getIssueKey()))
                .findFirst()
                .orElse(null);
    }

    /**
     * Updates the board name.
     *
     * @param name new board name
     * @throws InvalidModelException if {@code name} is {@code null} or blank
     */
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new InvalidModelException("Board name cannot be empty.");
        }
        this.name = name.trim();
    }

    /**
     * Returns an unmodifiable view of the board issues.
     *
     * @return board issues
     */
    public List<Issue> getIssues() {
        return Collections.unmodifiableList(issues);
    }

    /**
     * Replaces board issues with a defensive copy.
     *
     * @param issues replacement issues, or {@code null} for an empty list
     */
    public void setIssues(List<Issue> issues) {
        this.issues = issues == null ? new ArrayList<>() : new ArrayList<>(issues);
    }

    /**
     * Groups the issues on this board into workflow status columns.
     *
     * @return immutable snapshot of issues grouped by status
     * @throws InvalidModelException if the board contains a {@code null} issue or an issue with a {@code null} status
     */
    public BoardColumns getColumns() {
        List<Issue> toDo = new ArrayList<>();
        List<Issue> inProgress = new ArrayList<>();
        List<Issue> inReview = new ArrayList<>();
        List<Issue> done = new ArrayList<>();

        for (Issue issue : issues) {
            if (issue == null || issue.getStatus() == null) {
                throw new InvalidModelException("Board contains an invalid issue or missing status.");
            }
            switch (issue.getStatus()) {
                case TO_DO -> toDo.add(issue);
                case IN_PROGRESS -> inProgress.add(issue);
                case IN_REVIEW -> inReview.add(issue);
                case DONE -> done.add(issue);
            }
        }

        return new BoardColumns(toDo, inProgress, inReview, done);
    }
}
