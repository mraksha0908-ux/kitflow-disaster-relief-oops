package com.kitflow.exception;

/**
 * CUSTOM EXCEPTION (CO3): Thrown when requested kit quantity exceeds available stock.
 * Carries requested and available amounts so AllocationEngine can issue partial aid.
 */
public class InsufficientStockException extends KitFlowException {
    private final int requested;
    private final int available;

    public InsufficientStockException(String kitName, int requested, int available) {
        super("Insufficient stock for " + kitName + ": requested=" + requested + ", available=" + available);
        this.requested = requested;
        this.available = available;
    }

    public int getRequested() {
        return requested;
    }

    public int getAvailable() {
        return available;
    }
}
