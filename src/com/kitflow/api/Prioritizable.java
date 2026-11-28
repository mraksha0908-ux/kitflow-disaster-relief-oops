package com.kitflow.api;

/**
 * INTERFACE (CO3): Defines priority scoring and band classification
 * implemented by DisasterZone and ReliefRequest.
 */
public interface Prioritizable {
    double computePriorityScore();

    default String priorityBand() {
        double s = computePriorityScore();
        if (s >= 80.0) return "CRITICAL";
        if (s >= 55.0) return "HIGH";
        if (s >= 30.0) return "MEDIUM";
        return "LOW";
    }
}
