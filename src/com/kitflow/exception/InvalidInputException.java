package com.kitflow.exception;

/**
 * CUSTOM EXCEPTION (CO3): Thrown when input validation or encapsulation constraints fail.
 */
public class InvalidInputException extends KitFlowException {
    public InvalidInputException(String message) {
        super(message);
    }
}
