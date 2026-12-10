package pl.polsl.model;

import java.time.LocalDate;
import pl.polsl.enums.IssueStatus;
import pl.polsl.enums.Priority;
import pl.polsl.exceptions.InvalidModelException;

/**
 * Represents a regular task tracked in a project.
 *
 * @author Oleksandr Holobokov
 * @version 1.1
 */
public class Task extends Issue {

    /** Estimated number of hours needed to complete the task. */
    private final int estimatedHours;
    /** Optional task due date. */
    private final LocalDate dueDate;

    /**
     * Creates a task from builder values.
     *
     * @param builder source of the task values
     */
    private Task(Builder builder) {
        super(builder);
        this.estimatedHours = builder.estimatedHours;
        this.dueDate = builder.dueDate;
    }

    /**
     * Returns the estimated number of work hours.
     *
     * @return estimated hours
     */
    public int getEstimatedHours() {
        return estimatedHours;
    }

    /**
     * Returns the task due date.
     *
     * @return due date, or {@code null} if it was not specified
     */
    public LocalDate getDueDate() {
        return dueDate;
    }

    /**
     * Creates an empty task builder.
     *
     * @return new task builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builds validated task instances using a fluent API.
     *
     * @author Oleksandr Holobokov
     * @version 1.1
     */
    public static class Builder extends Issue.Builder {

        /** Estimated hours being built. */
        private int estimatedHours;
        /** Optional due date being built. */
        private LocalDate dueDate;

        /**
         * Creates an empty task builder.
         */
        public Builder() {
        }

        /**
         * Sets the task identifier.
         *
         * @param id task identifier
         * @return this builder
         */
        @Override
        public Builder id(long id) {
            super.id(id);
            return this;
        }

        /**
         * Sets the task issue key.
         *
         * @param issueKey task issue key
         * @return this builder
         */
        @Override
        public Builder issueKey(String issueKey) {
            super.issueKey(issueKey);
            return this;
        }

        /**
         * Sets the task title.
         *
         * @param title task title
         * @return this builder
         */
        @Override
        public Builder title(String title) {
            super.title(title);
            return this;
        }

        /**
         * Sets the task description.
         *
         * @param description task description
         * @return this builder
         */
        @Override
        public Builder description(String description) {
            super.description(description);
            return this;
        }

        /**
         * Sets the task status.
         *
         * @param status task status
         * @return this builder
         */
        @Override
        public Builder status(IssueStatus status) {
            super.status(status);
            return this;
        }

        /**
         * Sets the task priority.
         *
         * @param priority task priority
         * @return this builder
         */
        @Override
        public Builder priority(Priority priority) {
            super.priority(priority);
            return this;
        }

        /**
         * Sets the project containing the task.
         *
         * @param project task project
         * @return this builder
         */
        @Override
        public Builder project(Project project) {
            super.project(project);
            return this;
        }

        /**
         * Sets the user who reported the task.
         *
         * @param reporter task reporter
         * @return this builder
         */
        @Override
        public Builder reporter(User reporter) {
            super.reporter(reporter);
            return this;
        }

        /**
         * Sets the user assigned to the task.
         *
         * @param assignee assigned user
         * @return this builder
         */
        @Override
        public Builder assignee(User assignee) {
            super.assignee(assignee);
            return this;
        }

        /**
         * Sets the estimated work hours.
         *
         * @param estimatedHours non-negative number of hours
         * @return this builder
         */
        public Builder estimatedHours(int estimatedHours) {
            this.estimatedHours = estimatedHours;
            return this;
        }

        /**
         * Sets the task due date.
         *
         * @param dueDate optional due date
         * @return this builder
         */
        public Builder dueDate(LocalDate dueDate) {
            this.dueDate = dueDate;
            return this;
        }

        /**
         * Validates base issue and task fields and creates a task.
         *
         * @return validated task
         * @throws InvalidModelException if base issue fields are invalid or {@code estimatedHours} is negative
         */
        @Override
        public Task build() {
            validateAndApplyDefaults();
            if (estimatedHours < 0) {
                throw new InvalidModelException("Estimated hours cannot be negative.");
            }
            return new Task(this);
        }
    }

    /**
     * Returns a textual representation of the task.
     *
     * @return task description
     */
    @Override
    public String toString() {
        return "Task{"
                + "id=" + getId()
                + ", issueKey='" + getIssueKey() + '\''
                + ", title='" + getTitle() + '\''
                + ", status=" + getStatus()
                + ", priority=" + getPriority()
                + ", estimatedHours=" + estimatedHours
                + ", dueDate=" + dueDate
                + '}';
    }
}
