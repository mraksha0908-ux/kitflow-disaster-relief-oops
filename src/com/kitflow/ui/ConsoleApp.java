package com.kitflow.ui;

import com.kitflow.exception.KitFlowException;
import com.kitflow.model.AllocationRecord;
import com.kitflow.model.DisasterZone;
import com.kitflow.model.ReliefKit;
import com.kitflow.model.ReliefRequest;
import com.kitflow.service.AllocationEngine;
import com.kitflow.service.InventoryService;
import com.kitflow.service.ReportService;
import com.kitflow.service.ZoneRegistry;
import com.kitflow.util.AppLogger;
import com.kitflow.util.DataSeeder;
import com.kitflow.util.FileStore;
import java.util.List;
import java.util.Scanner;
import java.util.logging.Logger;

/**
 * COMMAND-LINE INTERFACE (CO1-CO5): Menu-driven console application and
 * automated demo runner matching the KitFlow acceptance test.
 */
public class ConsoleApp {
    private static final Logger LOG = AppLogger.get(ConsoleApp.class);

    private final ZoneRegistry zones;
    private final InventoryService inventory;
    private final AllocationEngine engine;
    private final FileStore store;
    private final ReportService reports;
    private final Scanner sc = new Scanner(System.in);

    public ConsoleApp(ZoneRegistry zones, InventoryService inventory,
                      AllocationEngine engine, FileStore store, ReportService reports) {
        this.zones = zones;
        this.inventory = inventory;
        this.engine = engine;
        this.store = store;
        this.reports = reports;
    }

    public void showZones() {
        System.out.println("\n--- Zones ranked by priority ---");
        for (DisasterZone z : zones.rankedZones()) {
            System.out.println(z.formatRow());
        }
    }

    public void showInventory() {
        System.out.println("\n--- Inventory (runtime polymorphism: each kit prints its own describe()) ---");
        for (ReliefKit k : inventory.all()) {
            System.out.println(k.describe());
        }
        System.out.println("Total units in stock: " + inventory.totalUnits());
    }

    public void showQueue() {
        System.out.println("\n--- Pending requests (highest priority first) ---");
        List<ReliefRequest> pending = engine.pendingSnapshot();
        if (pending.isEmpty()) {
            System.out.println("(queue is empty)");
            return;
        }
        for (ReliefRequest r : pending) {
            System.out.println(r);
        }
    }

    public void allocateNow() {
        System.out.println("\n--- Allocating in priority order (3 dispatch threads) ---");
        List<AllocationRecord> batch = engine.processAll(3, 150);
        if (batch.isEmpty()) {
            System.out.println("No pending requests to allocate.");
            return;
        }
        for (AllocationRecord rec : batch) {
            System.out.println(rec);
        }
        String reportText = reports.buildReport(engine.getHistory());
        System.out.println("\n" + reportText);
        saveAll();
    }

    public void saveAll() {
        try {
            store.save("zones.csv", "id,name,severity,population,daysSinceAid,vulnerablePct", zones.all());
            store.save("inventory.csv", "type,id,name,stock,extra", inventory.all());
            store.save("allocations.csv", "requestId,zone,kit,requested,allocated,status,score,time", engine.getHistory());
            store.saveText("report.txt", reports.buildReport(engine.getHistory()));
            System.out.println("Data saved to data/ folder.");
        } catch (KitFlowException e) {
            System.out.println("Save error: " + e.getMessage());
        }
    }

    public void runDemo() {
        try {
            zones.clear();
            inventory.clear();
            engine.clearAll();
            DataSeeder.seedSampleData(zones, inventory);
            DataSeeder.seedDemoRequests(zones, engine);

            showZones();
            showInventory();
            showQueue();
            allocateNow();
            showInventory();
        } catch (KitFlowException e) {
            System.out.println("Demo error: " + e.getMessage());
            LOG.severe("Demo failed: " + e.getMessage());
        }
    }

    public void run() {
        while (true) {
            System.out.println("\n===== KitFlow: Priority-Based Disaster Relief Allocation =====");
            System.out.println("1 View zones   2 View inventory   3 Add zone       4 Restock kit");
            System.out.println("5 Submit req   6 View queue       7 Allocate       8 History");
            System.out.println("9 Save         0 Exit");
            System.out.print("Choice: ");
            String choice = sc.nextLine().trim();

            try {
                switch (choice) {
                    case "1":
                        showZones();
                        break;
                    case "2":
                        showInventory();
                        break;
                    case "3":
                        System.out.print("id,name,severity(1-10),population,daysSinceAid,vulnerable%: ");
                        zones.addZone(DisasterZone.fromCsv(sc.nextLine()));
                        System.out.println("Zone added.");
                        break;
                    case "4":
                        System.out.print("Kit id: ");
                        String kid = sc.nextLine().trim();
                        System.out.print("Quantity: ");
                        int rqty = Integer.parseInt(sc.nextLine().trim());
                        inventory.restock(kid, rqty);
                        System.out.println("Restock successful.");
                        break;
                    case "5":
                        System.out.print("Zone id: ");
                        String zid = sc.nextLine().trim();
                        System.out.print("Kit id: ");
                        String rkid = sc.nextLine().trim();
                        System.out.print("Quantity: ");
                        int qty = Integer.parseInt(sc.nextLine().trim());
                        ReliefRequest req = engine.submit(zones, zid, rkid, qty);
                        System.out.println("Queued: " + req);
                        break;
                    case "6":
                        showQueue();
                        break;
                    case "7":
                        allocateNow();
                        break;
                    case "8":
                        List<AllocationRecord> hist = engine.getHistory();
                        if (hist.isEmpty()) {
                            System.out.println("No allocations processed yet.");
                        } else {
                            for (AllocationRecord rec : hist) {
                                System.out.println(rec);
                            }
                            System.out.println("\n" + reports.buildReport(hist));
                        }
                        break;
                    case "9":
                        saveAll();
                        break;
                    case "0":
                        saveAll();
                        System.out.println("Goodbye.");
                        return;
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            } catch (KitFlowException e) {
                System.out.println("Error: " + e.getMessage());
                LOG.warning(e.getMessage());
            }
        }
    }
}
