package com.kitflow.model;

import com.kitflow.api.Persistable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * IMMUTABLE AUDIT RECORD (CO2, CO5): Captures the final allocation decision
 * for a processed ReliefRequest and serializes it to CSV.
 */
public class AllocationRecord implements Persistable {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final int requestId;
    private final String zoneName;
    private final String kitName;
    private final int requested;
    private final int allocated;
    private final RequestStatus status;
    private final double priorityScore;
    private final String timestamp;

    public AllocationRecord(ReliefRequest request, int allocated, RequestStatus status) {
        this.requestId = request.getRequestId();
        this.zoneName = request.getZone().getName();
        this.kitName = request.getKit().getName();
        this.requested = request.getQuantity();
        this.allocated = allocated;
        this.status = status;
        this.priorityScore = request.computePriorityScore();
        this.timestamp = LocalDateTime.now().format(FMT);
    }

    public int getRequestId() { return requestId; }
    public String getZoneName() { return zoneName; }
    public String getKitName() { return kitName; }
    public int getRequested() { return requested; }
    public int getAllocated() { return allocated; }
    public RequestStatus getStatus() { return status; }
    public double getPriorityScore() { return priorityScore; }
    public String getTimestamp() { return timestamp; }

    @Override
    public String toCsv() {
        return String.format(Locale.US, "%d,%s,%s,%d,%d,%s,%.2f,%s",
                requestId, zoneName, kitName, requested, allocated,
                status.name(), priorityScore, timestamp);
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "#%-4d | %-22s | %-24s | req=%-3d | given=%-3d | %-9s | score=%.2f",
                requestId, zoneName, kitName, requested, allocated, status.name(), priorityScore);
    }
}
