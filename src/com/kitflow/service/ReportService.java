package com.kitflow.service;

import com.kitflow.model.AllocationRecord;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * COLLECTIONS & STRING PROCESSING (CO5): Builds an alphabetically ordered
 * allocation summary report using TreeMap and StringBuilder.
 */
public class ReportService {
    public String buildReport(List<AllocationRecord> records) {
        int requested = 0;
        int given = 0;
        Map<String, Integer> perZone = new TreeMap<>();

        for (AllocationRecord r : records) {
            requested += r.getRequested();
            given += r.getAllocated();
            perZone.merge(r.getZoneName(), r.getAllocated(), Integer::sum);
        }

        StringBuilder sb = new StringBuilder();
        sb.append("===== KITFLOW ALLOCATION REPORT =====\n");
        sb.append("Requests processed : ").append(records.size()).append('\n');
        sb.append("Kits requested     : ").append(requested).append('\n');
        sb.append("Kits allocated     : ").append(given).append('\n');
        sb.append(String.format(Locale.US, "Fulfilment rate    : %.1f%%%n",
                requested == 0 ? 0.0 : (given * 100.0 / requested)));
        sb.append("--- Kits delivered per zone ---\n");
        for (Map.Entry<String, Integer> e : perZone.entrySet()) {
            sb.append(String.format(Locale.US, "%-24s %5d%n", e.getKey(), e.getValue()));
        }
        return sb.toString();
    }
}
