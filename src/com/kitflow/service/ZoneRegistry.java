package com.kitflow.service;

import com.kitflow.exception.EntityNotFoundException;
import com.kitflow.exception.InvalidInputException;
import com.kitflow.model.DisasterZone;
import com.kitflow.util.AppLogger;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/**
 * COLLECTIONS (CO5): Stores DisasterZone objects in a HashMap for O(1) ID lookup
 * and ranks zones in descending priority order using Comparator.
 */
public class ZoneRegistry {
    private static final Logger LOG = AppLogger.get(ZoneRegistry.class);
    private final Map<String, DisasterZone> zones = new HashMap<>();

    public synchronized void addZone(DisasterZone zone) throws InvalidInputException {
        if (zone == null) {
            throw new InvalidInputException("Zone cannot be null");
        }
        if (zones.containsKey(zone.getZoneId())) {
            throw new InvalidInputException("Duplicate zone id: " + zone.getZoneId());
        }
        zones.put(zone.getZoneId(), zone);
        LOG.info("Zone registered: " + zone.getZoneId() + " (" + zone.getName() + ")");
    }

    public synchronized DisasterZone findZone(String zoneId) throws EntityNotFoundException {
        String key = (zoneId == null) ? "" : zoneId.trim().toUpperCase();
        DisasterZone z = zones.get(key);
        if (z == null) {
            throw new EntityNotFoundException("Zone", zoneId);
        }
        return z;
    }

    public synchronized List<DisasterZone> rankedZones() {
        List<DisasterZone> list = new ArrayList<>(zones.values());
        list.sort(Comparator.comparingDouble(DisasterZone::computePriorityScore).reversed()
                .thenComparing(DisasterZone::getZoneId));
        return list;
    }

    public synchronized Collection<DisasterZone> all() {
        return new ArrayList<>(zones.values());
    }

    public synchronized boolean isEmpty() {
        return zones.isEmpty();
    }

    public synchronized void clear() {
        zones.clear();
    }
}
