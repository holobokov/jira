package pl.polsl.model;

import java.time.LocalDate;
import lombok.Getter;
import lombok.SuperBuilder;
import lombok.ToString;
import pl.polsl.exceptions.InvalidModelException;

/**
 * Represents a regular task tracked in a project.
 *
 * @author Oleksandr Holobokov
 * @version 1.2
 */
@Getter
@ToString(callSuper = true)
@SuperBuilder
public class Task extends Issue {

    /** Estimated number of hours needed to complete the task. */
    private final int estimatedHours;
    /** Optional task due date. */
    private final LocalDate dueDate;

    /**
     * Creates and validates a task from Lombok super-builder values.
     *
     * @param builder source of the task values
     * @throws InvalidModelException if base issue fields are invalid or {@code estimatedHours} is negative
     */
    protected Task(TaskBuilder<?, ?> builder) {
        super(builder);
        if (builder.estimatedHours < 0) {
            throw new InvalidModelException("Estimated hours cannot be negative.");
        }
        this.estimatedHours = builder.estimatedHours;
        this.dueDate = builder.dueDate;
    }

    /**
     * Fluent super-builder populated by Lombok for {@link Task} instances.
     *
     * @param <C> concrete {@link Task} subtype being built
     * @param <B> concrete builder subtype
     */
    public static abstract class TaskBuilder<C extends Task, B extends TaskBuilder<C, B>>
            extends IssueBuilder<C, B> {

        /**
         * Creates an empty task builder.
         */
        protected TaskBuilder() {
        }
    }
}
