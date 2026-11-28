package com.kitflow.service;

import com.kitflow.exception.InsufficientStockException;
import com.kitflow.exception.InvalidInputException;
import com.kitflow.exception.KitFlowException;
import com.kitflow.model.AllocationRecord;
import com.kitflow.model.DisasterZone;
import com.kitflow.model.ReliefKit;
import com.kitflow.model.ReliefRequest;
import com.kitflow.model.RequestStatus;
import com.kitflow.util.AppLogger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

/**
 * PRIORITY QUEUE, OVERLOADING, EXCEPTION HANDLING & THREAD POOL (CO2-CO5):
 * Processes pending relief requests in strict priority order, handles partial
 * and rejected allocations, and dispatches deliveries via a fixed thread pool.
 */
public class AllocationEngine {
    private static final Logger LOG = AppLogger.get(AllocationEngine.class);

    private final InventoryService inventory;
    private final PriorityQueue<ReliefRequest> queue = new PriorityQueue<>();
    private final List<AllocationRecord> history = Collections.synchronizedList(new ArrayList<>());

    public AllocationEngine(InventoryService inventory) {
        this.inventory = inventory;
    }

    /** Overload 1: submit with domain objects. */
    public synchronized ReliefRequest submit(DisasterZone zone, ReliefKit kit, int qty)
            throws InvalidInputException {
        if (qty <= 0) {
            throw new InvalidInputException("Requested quantity must be positive");
        }
        ReliefRequest r = new ReliefRequest(zone, kit, qty);
        queue.add(r);
        LOG.info("Request queued: " + r);
        return r;
    }

    /** Overload 2 (compile-time polymorphism): submit with zone and kit IDs. */
    public synchronized ReliefRequest submit(ZoneRegistry zones, String zoneId, String kitId, int qty)
            throws KitFlowException {
        return submit(zones.findZone(zoneId), inventory.findKit(kitId), qty);
    }

    public synchronized ReliefRequest next() {
        return queue.poll();
    }

    /** Returns pending requests sorted in exact priority order without removing them. */
    public synchronized List<ReliefRequest> pendingSnapshot() {
        List<ReliefRequest> copy = new ArrayList<>(queue);
        Collections.sort(copy);
        return copy;
    }

    public List<AllocationRecord> getHistory() {
        synchronized (history) {
            return new ArrayList<>(history);
        }
    }

    public synchronized void clearAll() {
        queue.clear();
        history.clear();
    }

    public List<AllocationRecord> processAll(int workers, long dispatchDelayMs) {
        List<AllocationRecord> results = new ArrayList<>();
        ExecutorService pool = Executors.newFixedThreadPool(Math.max(1, workers));
        ReliefRequest r;
        while ((r = next()) != null) {
            AllocationRecord rec = allocate(r);
            results.add(rec);
            history.add(rec);
            if (rec.getAllocated() > 0) {
                pool.execute(new DispatchWorker(rec, dispatchDelayMs));
            }
        }
        pool.shutdown();
        try {
            if (!pool.awaitTermination(30, TimeUnit.SECONDS)) {
                pool.shutdownNow();
            }
        } catch (InterruptedException e) {
            pool.shutdownNow();
            Thread.currentThread().interrupt();
        }
        return results;
    }

    private AllocationRecord allocate(ReliefRequest r) {
        ReliefKit kit = r.getKit();
        int given = 0;
        try {
            kit.removeStock(r.getQuantity());
            given = r.getQuantity();
            r.setStatus(RequestStatus.FULFILLED);
        } catch (InsufficientStockException e) {
            LOG.warning(e.getMessage());
            int avail = e.getAvailable();
            if (avail > 0) {
                try {
                    kit.removeStock(avail);
                    given = avail;
                    r.setStatus(RequestStatus.PARTIAL);
                } catch (KitFlowException inner) {
                    r.setStatus(RequestStatus.REJECTED);
                }
            } else {
                r.setStatus(RequestStatus.REJECTED);
            }
        } catch (InvalidInputException e) {
            r.setStatus(RequestStatus.REJECTED);
        } finally {
            LOG.info("Decision for #" + r.getRequestId() + ": " + r.getStatus()
                    + " (" + given + "/" + r.getQuantity() + ")");
        }

        if (given > 0) {
            try {
                r.getZone().setDaysSinceAid(0); // zone received aid, waiting time resets
            } catch (InvalidInputException ignored) {
                // 0 is always valid
            }
        }
        return new AllocationRecord(r, given, r.getStatus());
    }
}
