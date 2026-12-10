package pl.polsl.model;

/**
 *
 * @author holobokov
 */
public record BugDetails(String reproductionSteps, String expectedBehavior, String actualBehavior) {}
