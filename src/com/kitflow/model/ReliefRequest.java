package com.kitflow.model;

import com.kitflow.api.Prioritizable;
import com.kitflow.exception.InvalidInputException;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * INTERFACES & COLLECTIONS ORDERING (CO3, CO5):
 * Implements Prioritizable and Comparable so PriorityQueue serves highest urgency first.
 */
public class ReliefRequest implements Prioritizable, Comparable<ReliefRequest> {
    private static final AtomicInteger SEQ = new AtomicInteger(1000);

    private final int requestId;
    private final DisasterZone zone;
    private final ReliefKit kit;
    private final int quantity;
    private final double priorityScore;
    private RequestStatus status;

    public ReliefRequest(DisasterZone zone, ReliefKit kit, int quantity) throws InvalidInputException {
        if (zone == null) throw new InvalidInputException("Zone cannot be null");
        if (kit == null) throw new InvalidInputException("Kit cannot be null");
        if (quantity <= 0) throw new InvalidInputException("Requested quantity must be positive");
        this.requestId = SEQ.incrementAndGet();
        this.zone = zone;
        this.kit = kit;
        this.quantity = quantity;
        // Fixed at submission time: zone score * kit urgency weight
        this.priorityScore = zone.computePriorityScore() * kit.getUrgencyWeight();
        this.status = RequestStatus.PENDING;
    }

    public static void resetSequence() {
        SEQ.set(1000);
    }

    public int getRequestId() { return requestId; }
    public DisasterZone getZone() { return zone; }
    public ReliefKit getKit() { return kit; }
    public int getQuantity() { return quantity; }
    public RequestStatus getStatus() { return status; }
    public void setStatus(RequestStatus status) { this.status = status; }

    @Override
    public double computePriorityScore() {
        return priorityScore;
    }

    @Override
    public int compareTo(ReliefRequest other) {
        int c = Double.compare(other.priorityScore, this.priorityScore); // higher score first
        return c != 0 ? c : Integer.compare(this.requestId, other.requestId); // tie: FIFO
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "#%-4d %-22s %-24s qty=%-4d score=%6.2f [%s]",
                requestId, zone.getName(), kit.getName(), quantity, priorityScore, priorityBand());
    }
}
