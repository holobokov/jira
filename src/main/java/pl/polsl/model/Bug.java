package pl.polsl.model;

import lombok.SuperBuilder;
import lombok.ToString;
import pl.polsl.exceptions.InvalidModelException;

/**
 * Represents a software defect tracked in a project.
 *
 * @author Oleksandr Holobokov
 * @version 1.2
 */
@ToString(callSuper = true)
@SuperBuilder
public class Bug extends Issue {

    /** Immutable details describing reproduction steps and observed defect behavior. */
    private final BugDetails details;

    /**
     * Creates and validates a bug from Lombok super-builder values.
     *
     * @param builder source of the bug values
     * @throws InvalidModelException if any required base or bug field is missing
     */
    protected Bug(BugBuilder<?, ?> builder) {
        super(builder);
        String steps = builder.details != null ? builder.details.reproductionSteps() : builder.reproductionSteps;
        String expected = builder.details != null ? builder.details.expectedBehavior() : builder.expectedBehavior;
        String actual = builder.details != null ? builder.details.actualBehavior() : builder.actualBehavior;

        if (steps == null || steps.isBlank()) {
            throw new InvalidModelException("Reproduction steps cannot be empty.");
        }
        if (expected == null || expected.isBlank()) {
            throw new InvalidModelException("Expected behavior cannot be empty.");
        }
        if (actual == null || actual.isBlank()) {
            throw new InvalidModelException("Actual behavior cannot be empty.");
        }
        this.details = new BugDetails(steps.trim(), expected.trim(), actual.trim());
    }

    /**
     * Returns the reproduction steps.
     *
     * @return reproduction steps
     */
    public String getReproductionSteps() {
        return details.reproductionSteps();
    }

    /**
     * Returns the expected behavior.
     *
     * @return expected behavior
     */
    public String getExpectedBehavior() {
        return details.expectedBehavior();
    }

    /**
     * Returns the actual behavior.
     *
     * @return actual behavior
     */
    public String getActualBehavior() {
        return details.actualBehavior();
    }

    /**
     * Extends Lombok's generated super-builder with fluent methods for {@link BugDetails} components.
     *
     * @param <C> concrete {@link Bug} subtype being built
     * @param <B> concrete builder subtype
     * @author Oleksandr Holobokov
     * @version 1.2
     */
    public static abstract class BugBuilder<C extends Bug, B extends BugBuilder<C, B>>
            extends IssueBuilder<C, B> {

        /** Reproduction steps being built. */
        private String reproductionSteps;
        /** Expected behavior being built. */
        private String expectedBehavior;
        /** Actual behavior being built. */
        private String actualBehavior;

        /**
         * Creates an empty bug builder.
         */
        protected BugBuilder() {
        }

        /**
         * Sets the bug reproduction steps.
         *
         * @param reproductionSteps steps required to reproduce the defect
         * @return this builder
         */
        public B reproductionSteps(String reproductionSteps) {
            this.reproductionSteps = reproductionSteps;
            return self();
        }

        /**
         * Sets the expected behavior.
         *
         * @param expectedBehavior expected behavior description
         * @return this builder
         */
        public B expectedBehavior(String expectedBehavior) {
            this.expectedBehavior = expectedBehavior;
            return self();
        }

        /**
         * Sets the actual observed behavior.
         *
         * @param actualBehavior actual behavior description
         * @return this builder
         */
        public B actualBehavior(String actualBehavior) {
            this.actualBehavior = actualBehavior;
            return self();
        }
    }
}
