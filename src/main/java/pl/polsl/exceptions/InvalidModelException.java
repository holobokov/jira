package pl.polsl.exceptions;

import lombok.experimental.StandardException;

/**
 * Indicates invalid data supplied to a domain model builder or mutator.
 *
 * @author Oleksandr Holobokov
 * @version 1.2
 */
@StandardException
public class InvalidModelException extends RuntimeException {
}
