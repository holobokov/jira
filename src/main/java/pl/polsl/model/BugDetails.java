package pl.polsl.model;

/**
 * Immutable details describing how to reproduce a bug and its observed behavior.
 *
 * @param reproductionSteps steps required to reproduce the bug
 * @param expectedBehavior expected behavior before the bug occurs
 * @param actualBehavior actual behavior observed when the bug occurs
 * @author Oleksandr Holobokov
 * @version 1.1
 */
public record BugDetails(String reproductionSteps, String expectedBehavior, String actualBehavior) {}
