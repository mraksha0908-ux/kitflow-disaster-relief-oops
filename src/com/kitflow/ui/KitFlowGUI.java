package com.kitflow.ui;

import com.kitflow.service.AllocationEngine;
import com.kitflow.service.InventoryService;
import com.kitflow.service.ReportService;
import com.kitflow.service.ZoneRegistry;
import com.kitflow.util.FileStore;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;

/**
 * SWING WINDOW HOST (CO6): Hosts KitFlowPanel and registers WindowAdapter
 * to persist all CSV data and reports safely on window close.
 */
public class KitFlowGUI extends JFrame {
    private final KitFlowPanel panel;

    public KitFlowGUI(ZoneRegistry zones, InventoryService inventory,
                      AllocationEngine engine, FileStore store, ReportService reports) {
        super("KitFlow - Priority-Based Disaster Relief Supply Allocation System");
        this.panel = new KitFlowPanel(zones, inventory, engine, store, reports);

        setContentPane(panel);
        setSize(960, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        // WindowListener: save data when window closes
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                panel.saveData();
                dispose();
                System.exit(0);
            }
        });
    }
}
