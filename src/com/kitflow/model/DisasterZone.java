package com.kitflow.model;

import com.kitflow.api.Persistable;
import com.kitflow.api.Prioritizable;
import com.kitflow.exception.InvalidInputException;
import java.util.Locale;

/**
 * ENCAPSULATION & INTERFACES (CO2, CO3): Represents a disaster-affected zone
 * with validated setters and weighted priority score calculation.
 */
public class DisasterZone implements Prioritizable, Persistable {
    private final String zoneId;
    private String name;
    private int severity;      // 1..10
    private int population;    // > 0
    private int daysSinceAid;  // >= 0
    private int vulnerablePct; // 0..100

    public DisasterZone(String zoneId, String name, int severity, int population,
                        int daysSinceAid, int vulnerablePct) throws InvalidInputException {
        if (zoneId == null || zoneId.isBlank()) {
            throw new InvalidInputException("Zone id cannot be empty");
        }
        this.zoneId = zoneId.trim().toUpperCase();
        setName(name);
        setSeverity(severity);
        setPopulation(population);
        setDaysSinceAid(daysSinceAid);
        setVulnerablePct(vulnerablePct);
    }

    public String getZoneId() { return zoneId; }
    public String getName() { return name; }
    public int getSeverity() { return severity; }
    public int getPopulation() { return population; }
    public int getDaysSinceAid() { return daysSinceAid; }
    public int getVulnerablePct() { return vulnerablePct; }

    public void setName(String name) throws InvalidInputException {
        if (name == null || name.isBlank()) {
            throw new InvalidInputException("Zone name cannot be empty");
        }
        this.name = name.trim();
    }

    public void setSeverity(int s) throws InvalidInputException {
        if (s < 1 || s > 10) {
            throw new InvalidInputException("Severity must be 1-10");
        }
        this.severity = s;
    }

    public void setPopulation(int p) throws InvalidInputException {
        if (p <= 0) {
            throw new InvalidInputException("Population must be positive");
        }
        this.population = p;
    }

    public void setDaysSinceAid(int d) throws InvalidInputException {
        if (d < 0) {
            throw new InvalidInputException("Days since aid cannot be negative");
        }
        this.daysSinceAid = d;
    }

    public void setVulnerablePct(int v) throws InvalidInputException {
        if (v < 0 || v > 100) {
            throw new InvalidInputException("Vulnerable % must be 0-100");
        }
        this.vulnerablePct = v;
    }

    @Override
    public double computePriorityScore() {
        double sevPart = 0.40 * (severity * 10.0);
        double popPart = 0.30 * Math.min(population / 500.0, 100.0);
        double waitPart = 0.20 * Math.min(daysSinceAid * 5.0, 100.0);
        double vulPart = 0.10 * vulnerablePct;
        return sevPart + popPart + waitPart + vulPart;
    }

    @Override
    public String toCsv() {
        return zoneId + "," + name + "," + severity + "," + population + "," + daysSinceAid + "," + vulnerablePct;
    }

    public static DisasterZone fromCsv(String line) throws InvalidInputException {
        String[] p = line.split(",");
        if (p.length < 6) {
            throw new InvalidInputException("Bad zone line: " + line);
        }
        try {
            return new DisasterZone(
                    p[0], p[1],
                    Integer.parseInt(p[2].trim()),
                    Integer.parseInt(p[3].trim()),
                    Integer.parseInt(p[4].trim()),
                    Integer.parseInt(p[5].trim())
            );
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Number expected in line: " + line);
        }
    }

    public String formatRow() {
        return String.format(Locale.US, "%-4s %-22s sev=%-2d pop=%-6d wait=%-2d d vuln=%2d%% score=%6.2f [%s]",
                zoneId, name, severity, population, daysSinceAid, vulnerablePct,
                computePriorityScore(), priorityBand());
    }

    @Override
    public String toString() {
        return zoneId + " - " + name;
    }
}
