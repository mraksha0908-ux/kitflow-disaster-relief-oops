package com.kitflow.exception;

/**
 * CUSTOM EXCEPTION (CO3): Thrown when a requested zone ID or kit ID does not exist.
 */
public class EntityNotFoundException extends KitFlowException {
    public EntityNotFoundException(String entityType, String id) {
        super(entityType + " not found for id: " + id);
    }

    public EntityNotFoundException(String message) {
        super(message);
    }
}
