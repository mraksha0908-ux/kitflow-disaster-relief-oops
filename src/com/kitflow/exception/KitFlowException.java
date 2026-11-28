package com.kitflow.exception;

/**
 * BASE CHECKED EXCEPTION (CO3): Root exception for all domain and I/O errors in KitFlow.
 */
public class KitFlowException extends Exception {
    public KitFlowException(String message) {
        super(message);
    }

    public KitFlowException(String message, Throwable cause) {
        super(message, cause);
    }
}
