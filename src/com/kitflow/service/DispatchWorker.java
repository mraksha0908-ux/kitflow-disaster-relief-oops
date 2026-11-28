package com.kitflow.service;

import com.kitflow.model.AllocationRecord;
import com.kitflow.util.AppLogger;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;

/**
 * MULTITHREADING (CO4): Runnable task executed by an ExecutorService thread pool
 * to simulate concurrent truck loading and delivery to affected disaster zones.
 */
public class DispatchWorker implements Runnable {
    private static final Logger LOG = AppLogger.get(DispatchWorker.class);
    public static final AtomicInteger DISPATCHED = new AtomicInteger();

    private final AllocationRecord record;
    private final long delayMs;

    public DispatchWorker(AllocationRecord record, long delayMs) {
        this.record = record;
        this.delayMs = delayMs;
    }

    @Override
    public void run() {
        String t = Thread.currentThread().getName();
        LOG.info("[" + t + "] Loading truck for request #" + record.getRequestId()
                + " -> " + record.getZoneName());
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOG.warning("Dispatch interrupted for request #" + record.getRequestId());
            return;
        }
        int n = DISPATCHED.incrementAndGet();
        LOG.info("[" + t + "] Delivered " + record.getAllocated() + " x " + record.getKitName()
                + " to " + record.getZoneName() + " (total dispatches: " + n + ")");
    }
}
