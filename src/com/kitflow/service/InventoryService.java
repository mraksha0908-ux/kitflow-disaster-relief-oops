package com.kitflow.service;

import com.kitflow.exception.EntityNotFoundException;
import com.kitflow.exception.InvalidInputException;
import com.kitflow.exception.KitFlowException;
import com.kitflow.model.ReliefKit;
import com.kitflow.util.AppLogger;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/**
 * COLLECTIONS & OVERLOADING (CO2, CO5): Manages relief kit inventory in a
 * LinkedHashMap preserving insertion order with overloaded findKit methods.
 */
public class InventoryService {
    private static final Logger LOG = AppLogger.get(InventoryService.class);
    private final Map<String, ReliefKit> kits = new LinkedHashMap<>();

    public synchronized void addKit(ReliefKit kit) throws InvalidInputException {
        if (kit == null) {
            throw new InvalidInputException("Kit cannot be null");
        }
        if (kits.containsKey(kit.getKitId())) {
            throw new InvalidInputException("Duplicate kit id: " + kit.getKitId());
        }
        kits.put(kit.getKitId(), kit);
        LOG.info("Kit added: " + kit.describe());
    }

    /** Overload 1: Find a single kit by its unique kit ID. */
    public synchronized ReliefKit findKit(String kitId) throws EntityNotFoundException {
        String key = (kitId == null) ? "" : kitId.trim().toUpperCase();
        ReliefKit kit = kits.get(key);
        if (kit == null) {
            throw new EntityNotFoundException("Kit", kitId);
        }
        return kit;
    }

    /** Overload 2 (compile-time polymorphism): Search kits by category name. */
    public synchronized List<ReliefKit> findKit(String category, boolean byCategory) {
        List<ReliefKit> result = new ArrayList<>();
        if (!byCategory || category == null) {
            return all();
        }
        String cat = category.trim().toUpperCase();
        for (ReliefKit k : kits.values()) {
            if (k.getCategory().equalsIgnoreCase(cat)) {
                result.add(k);
            }
        }
        return result;
    }

    public synchronized void restock(String kitId, int qty) throws KitFlowException {
        ReliefKit kit = findKit(kitId);
        kit.addStock(qty, "Manual restock");
        LOG.info("Restocked " + kit.getKitId() + " by " + qty + " (new stock=" + kit.getStock() + ")");
    }

    public synchronized List<ReliefKit> all() {
        return new ArrayList<>(kits.values());
    }

    public synchronized int totalUnits() {
        int sum = 0;
        for (ReliefKit k : kits.values()) {
            sum += k.getStock();
        }
        return sum;
    }

    public synchronized boolean isEmpty() {
        return kits.isEmpty();
    }

    public synchronized void clear() {
        kits.clear();
    }
}
