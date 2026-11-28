package com.kitflow;

import com.kitflow.exception.KitFlowException;
import com.kitflow.service.AllocationEngine;
import com.kitflow.service.InventoryService;
import com.kitflow.service.ReportService;
import com.kitflow.service.ZoneRegistry;
import com.kitflow.ui.ConsoleApp;
import com.kitflow.ui.KitFlowGUI;
import com.kitflow.util.DataSeeder;
import com.kitflow.util.FileStore;
import javax.swing.SwingUtilities;

/**
 * ENTRY POINT (CO1-CO6): Launches KitFlow in demo, console, or gui mode.
 *
 * Compile (Windows PowerShell / CMD):
 *   Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName } | Set-Content sources.txt
 *   javac -d out @sources.txt
 *
 * Run:
 *   java -cp out com.kitflow.Main demo
 *   java -cp out com.kitflow.Main console
 *   java -cp out com.kitflow.Main gui
 */
public class Main {
    public static void main(String[] args) {
        String mode = (args.length > 0) ? args[0].trim().toLowerCase() : "gui";

        ZoneRegistry zones = new ZoneRegistry();
        InventoryService inventory = new InventoryService();
        AllocationEngine engine = new AllocationEngine(inventory);
        FileStore store = new FileStore("data");
        ReportService reports = new ReportService();

        ConsoleApp console = new ConsoleApp(zones, inventory, engine, store, reports);

        if ("demo".equals(mode)) {
            console.runDemo();
            return;
        }

        // Load saved CSV data if available; otherwise seed sample data
        try {
            store.loadZones(zones);
            store.loadKits(inventory);
            if (zones.isEmpty() || inventory.isEmpty()) {
                zones.clear();
                inventory.clear();
                DataSeeder.seedSampleData(zones, inventory);
            }
        } catch (KitFlowException e) {
            System.err.println("Startup load warning: " + e.getMessage());
        }

        if ("console".equals(mode)) {
            console.run();
        } else {
            // In GUI mode, also preload demo requests if queue is empty for immediate demonstration
            try {
                if (engine.pendingSnapshot().isEmpty() && engine.getHistory().isEmpty()) {
                    DataSeeder.seedDemoRequests(zones, engine);
                }
            } catch (KitFlowException ignored) {}
            SwingUtilities.invokeLater(() -> {
                KitFlowGUI gui = new KitFlowGUI(zones, inventory, engine, store, reports);
                gui.setVisible(true);
            });
        }
    }
}
