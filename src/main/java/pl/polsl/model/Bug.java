package pl.polsl.model;

import pl.polsl.enums.IssueStatus;
import pl.polsl.enums.Priority;
import pl.polsl.exceptions.InvalidModelException;

/**
 * Represents a software defect tracked in a project.
 *
 * @author Oleksandr Holobokov
 * @version 1.1
 */
public class Bug extends Issue {

    /** Steps required to reproduce the bug. */
    private final String reproductionSteps;
    /** Expected behavior before the bug occurs. */
    private final String expectedBehavior;
    /** Actual behavior observed when the bug occurs. */
    private final String actualBehavior;

    /**
     * Creates a bug from builder values.
     *
     * @param builder source of the bug values
     */
    private Bug(Builder builder) {
        super(builder);
        this.reproductionSteps = builder.reproductionSteps;
        this.expectedBehavior = builder.expectedBehavior;
        this.actualBehavior = builder.actualBehavior;
    }

    /**
     * Returns the reproduction steps.
     *
     * @return reproduction steps
     */
    public String getReproductionSteps() {
        return reproductionSteps;
    }

    /**
     * Returns the expected behavior.
     *
     * @return expected behavior
     */
    public String getExpectedBehavior() {
        return expectedBehavior;
    }

    /**
     * Returns the actual behavior.
     *
     * @return actual behavior
     */
    public String getActualBehavior() {
        return actualBehavior;
    }

    /**
     * Creates an empty bug builder.
     *
     * @return new bug builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builds validated bug instances using a fluent API.
     *
     * @author Oleksandr Holobokov
     * @version 1.1
     */
    public static class Builder extends Issue.Builder {

        /** Reproduction steps being built. */
        private String reproductionSteps;
        /** Expected behavior being built. */
        private String expectedBehavior;
        /** Actual behavior being built. */
        private String actualBehavior;

        /**
         * Creates an empty bug builder.
         */
        public Builder() {
        }

        /**
         * Sets the bug identifier.
         *
         * @param id bug identifier
         * @return this builder
         */
        @Override
        public Builder id(long id) {
            super.id(id);
            return this;
        }

        /**
         * Sets the bug issue key.
         *
         * @param issueKey bug issue key
         * @return this builder
         */
        @Override
        public Builder issueKey(String issueKey) {
            super.issueKey(issueKey);
            return this;
        }

        /**
         * Sets the bug title.
         *
         * @param title bug title
         * @return this builder
         */
        @Override
        public Builder title(String title) {
            super.title(title);
            return this;
        }

        /**
         * Sets the bug description.
         *
         * @param description bug description
         * @return this builder
         */
        @Override
        public Builder description(String description) {
            super.description(description);
            return this;
        }

        /**
         * Sets the bug status.
         *
         * @param status bug status
         * @return this builder
         */
        @Override
        public Builder status(IssueStatus status) {
            super.status(status);
            return this;
        }

        /**
         * Sets the bug priority.
         *
         * @param priority bug priority
         * @return this builder
         */
        @Override
        public Builder priority(Priority priority) {
            super.priority(priority);
            return this;
        }

        /**
         * Sets the project containing the bug.
         *
         * @param project bug project
         * @return this builder
         */
        @Override
        public Builder project(Project project) {
            super.project(project);
            return this;
        }

        /**
         * Sets the user who reported the bug.
         *
         * @param reporter bug reporter
         * @return this builder
         */
        @Override
        public Builder reporter(User reporter) {
            super.reporter(reporter);
            return this;
        }

        /**
         * Sets the user assigned to the bug.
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
         * Sets the bug reproduction steps.
         *
         * @param reproductionSteps steps required to reproduce the defect
         * @return this builder
         */
        public Builder reproductionSteps(String reproductionSteps) {
            this.reproductionSteps = reproductionSteps;
            return this;
        }

        /**
         * Sets the expected behavior.
         *
         * @param expectedBehavior expected behavior description
         * @return this builder
         */
        public Builder expectedBehavior(String expectedBehavior) {
            this.expectedBehavior = expectedBehavior;
            return this;
        }

        /**
         * Sets the actual observed behavior.
         *
         * @param actualBehavior actual behavior description
         * @return this builder
         */
        public Builder actualBehavior(String actualBehavior) {
            this.actualBehavior = actualBehavior;
            return this;
        }

        /**
         * Validates base issue and bug fields and creates a bug.
         *
         * @return validated bug
         * @throws InvalidModelException if any required base or bug field is missing
         */
        @Override
        public Bug build() {
            validateAndApplyDefaults();
            if (reproductionSteps == null || reproductionSteps.isBlank()) {
                throw new InvalidModelException("Reproduction steps cannot be empty.");
            }
            if (expectedBehavior == null || expectedBehavior.isBlank()) {
                throw new InvalidModelException("Expected behavior cannot be empty.");
            }
            if (actualBehavior == null || actualBehavior.isBlank()) {
                throw new InvalidModelException("Actual behavior cannot be empty.");
            }
            reproductionSteps = reproductionSteps.trim();
            expectedBehavior = expectedBehavior.trim();
            actualBehavior = actualBehavior.trim();
            return new Bug(this);
        }
    }

    /**
     * Returns a textual representation of the bug.
     *
     * @return bug description
     */
    @Override
    public String toString() {
        return "Bug{"
                + "id=" + getId()
                + ", issueKey='" + getIssueKey() + '\''
                + ", title='" + getTitle() + '\''
                + ", status=" + getStatus()
                + ", priority=" + getPriority()
                + ", reproductionSteps='" + reproductionSteps + '\''
                + ", expectedBehavior='" + expectedBehavior + '\''
                + ", actualBehavior='" + actualBehavior + '\''
                + '}';
    }
}
