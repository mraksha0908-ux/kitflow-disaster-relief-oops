package com.kitflow.util;

import com.kitflow.api.Persistable;
import com.kitflow.exception.InvalidInputException;
import com.kitflow.exception.KitFlowException;
import com.kitflow.model.DisasterZone;
import com.kitflow.model.KitFactory;
import com.kitflow.model.ReliefKit;
import com.kitflow.service.InventoryService;
import com.kitflow.service.ZoneRegistry;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.logging.Logger;

/**
 * FILE HANDLING WITH STRING (CO5): Reads and writes CSV / text files in the
 * data/ directory using BufferedReader/Writer inside try-with-resources.
 */
public class FileStore {
    private static final Logger LOG = AppLogger.get(FileStore.class);
    private final String dir;

    public FileStore(String dir) {
        this.dir = dir;
        new File(dir).mkdirs();
    }

    public FileStore() {
        this("data");
    }

    private File file(String fileName) {
        new File(dir).mkdirs();
        return new File(dir, fileName);
    }

    public void save(String fileName, String header, Collection<? extends Persistable> items)
            throws KitFlowException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file(fileName)))) {
            if (header != null && !header.isBlank()) {
                bw.write("# " + header);
                bw.newLine();
            }
            for (Persistable p : items) {
                bw.write(p.toCsv());
                bw.newLine();
            }
            LOG.info("Saved " + items.size() + " rows to " + fileName);
        } catch (IOException e) {
            LOG.severe("Cannot write " + fileName + ": " + e.getMessage());
            throw new KitFlowException("Cannot write " + fileName, e);
        }
    }

    public void saveText(String fileName, String content) throws KitFlowException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file(fileName)))) {
            bw.write(content);
            LOG.info("Saved text report to " + fileName);
        } catch (IOException e) {
            LOG.severe("Could not save report: " + e.getMessage());
            throw new KitFlowException("Cannot write " + fileName, e);
        }
    }

    public List<String> readLines(String fileName) throws KitFlowException {
        List<String> lines = new ArrayList<>();
        File f = file(fileName);
        if (!f.exists()) return lines;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty() && !line.startsWith("#")) {
                    lines.add(line);
                }
            }
        } catch (IOException e) {
            throw new KitFlowException("Cannot read " + fileName, e);
        }
        return lines;
    }

    public int loadZones(ZoneRegistry registry) throws KitFlowException {
        int count = 0;
        for (String line : readLines("zones.csv")) {
            try {
                registry.addZone(DisasterZone.fromCsv(line));
                count++;
            } catch (InvalidInputException e) {
                LOG.warning("Skipping bad zone row: " + e.getMessage());
            }
        }
        return count;
    }

    public int loadKits(InventoryService inventory) throws KitFlowException {
        int count = 0;
        for (String line : readLines("inventory.csv")) {
            try {
                ReliefKit kit = KitFactory.fromCsv(line);
                inventory.addKit(kit);
                count++;
            } catch (InvalidInputException e) {
                LOG.warning("Skipping bad kit row: " + e.getMessage());
            }
        }
        return count;
    }
}
