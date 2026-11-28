package com.kitflow.api;

/**
 * INTERFACE (CO3): Defines CSV serialization contract implemented by
 * ReliefKit, DisasterZone, and AllocationRecord for FileStore persistence.
 */
public interface Persistable {
    String toCsv();
}
