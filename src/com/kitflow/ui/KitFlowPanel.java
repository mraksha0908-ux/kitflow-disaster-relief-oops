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
import com.kitflow.util.FileStore;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Locale;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * EVENT HANDLING & SWING UI (CO6): Four-tab dashboard implementing ActionListener,
 * ItemListener, KeyListener, FocusListener, MouseListener, and background Threading
 * with SwingUtilities.invokeLater().
 */
public class KitFlowPanel extends JPanel {
    private final ZoneRegistry zones;
    private final InventoryService inventory;
    private final AllocationEngine engine;
    private final FileStore store;
    private final ReportService reports;

    private final DefaultTableModel zonesModel = new DefaultTableModel(
            new String[]{"ID", "Zone", "Severity", "Population", "Days w/o aid", "Vulnerable %", "Score", "Band"}, 0);
    private final DefaultTableModel invModel = new DefaultTableModel(
            new String[]{"ID", "Category", "Kit", "Stock", "Urgency weight"}, 0);
    private final DefaultTableModel queueModel = new DefaultTableModel(
            new String[]{"Request", "Zone", "Kit", "Qty", "Priority score", "Band"}, 0);
    private final DefaultTableModel histModel = new DefaultTableModel(
            new String[]{"Request", "Zone", "Kit", "Requested", "Allocated", "Status", "Score"}, 0);

    private final JComboBox<DisasterZone> zoneCombo = new JComboBox<>();
    private final JComboBox<ReliefKit> kitCombo = new JComboBox<>();
    private final JTextField qtyField = new JTextField(6);
    private final JButton allocateBtn = new JButton("Allocate in Priority Order");
    private final JTextArea reportArea = new JTextArea(10, 60);
    private final JLabel status = new JLabel("Ready.");

    public KitFlowPanel(ZoneRegistry zones, InventoryService inventory,
                        AllocationEngine engine, FileStore store, ReportService reports) {
        this.zones = zones;
        this.inventory = inventory;
        this.engine = engine;
        this.store = store;
        this.reports = reports;

        setLayout(new BorderLayout(6, 6));
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Zones", buildZonesTab());
        tabs.addTab("Inventory", buildInventoryTab());
        tabs.addTab("Requests & Allocation", buildRequestsTab());
        tabs.addTab("Results & Report", buildResultsTab());

        add(tabs, BorderLayout.CENTER);
        status.setFont(new Font("SansSerif", Font.BOLD, 12));
        add(status, BorderLayout.SOUTH);

        refreshAll();
    }

    private void addFocusHighlight(JTextField field) {
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBackground(new Color(232, 244, 255));
            }
            @Override
            public void focusLost(FocusEvent e) {
                field.setBackground(Color.WHITE);
            }
        });
    }

    private void addHoverStatus(JButton btn, String hint) {
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                status.setText(hint);
            }
        });
    }

    private JPanel buildZonesTab() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.add(new JScrollPane(new JTable(zonesModel)), BorderLayout.CENTER);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        JTextField id = new JTextField(4);
        JTextField name = new JTextField(12);
        JTextField sev = new JTextField(3);
        JTextField pop = new JTextField(6);
        JTextField days = new JTextField(3);
        JTextField vul = new JTextField(3);
        for (JTextField tf : new JTextField[]{id, name, sev, pop, days, vul}) {
            addFocusHighlight(tf);
        }

        JButton add = new JButton("Add Zone");
        addHoverStatus(add, "Register a new disaster-affected zone with validated parameters.");
        add.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    zones.addZone(new DisasterZone(
                            id.getText(), name.getText(),
                            Integer.parseInt(sev.getText().trim()),
                            Integer.parseInt(pop.getText().trim()),
                            Integer.parseInt(days.getText().trim()),
                            Integer.parseInt(vul.getText().trim())
                    ));
                    id.setText(""); name.setText(""); sev.setText("");
                    pop.setText(""); days.setText(""); vul.setText("");
                    refreshAll();
                    status.setText("Zone added.");
                } catch (NumberFormatException ex) {
                    error("Please enter numbers in numeric fields.");
                } catch (KitFlowException ex) {
                    error(ex.getMessage());
                }
            }
        });

        form.add(new JLabel("ID")); form.add(id);
        form.add(new JLabel("Name")); form.add(name);
        form.add(new JLabel("Severity 1-10")); form.add(sev);
        form.add(new JLabel("Population")); form.add(pop);
        form.add(new JLabel("Days w/o aid")); form.add(days);
        form.add(new JLabel("Vulnerable %")); form.add(vul);
        form.add(add);
        panel.add(form, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildInventoryTab() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.add(new JScrollPane(new JTable(invModel)), BorderLayout.CENTER);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        JTextField kid = new JTextField(6);
        JTextField qty = new JTextField(6);
        addFocusHighlight(kid);
        addFocusHighlight(qty);

        JButton restockBtn = new JButton("Restock");
        addHoverStatus(restockBtn, "Add incoming relief kit stock safely to inventory.");
        restockBtn.addActionListener(e -> {
            try {
                inventory.restock(kid.getText().trim(), Integer.parseInt(qty.getText().trim()));
                kid.setText(""); qty.setText("");
                refreshAll();
                status.setText("Inventory restocked.");
            } catch (NumberFormatException ex) {
                error("Enter a valid numeric restock quantity.");
            } catch (KitFlowException ex) {
                error(ex.getMessage());
            }
        });

        form.add(new JLabel("Kit ID")); form.add(kid);
        form.add(new JLabel("Add quantity")); form.add(qty);
        form.add(restockBtn);
        panel.add(form, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildRequestsTab() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));

        addFocusHighlight(qtyField);

        // ItemListener: show live stock when a kit is selected
        kitCombo.addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                if (e.getStateChange() == ItemEvent.SELECTED && e.getItem() instanceof ReliefKit) {
                    ReliefKit k = (ReliefKit) e.getItem();
                    status.setText(k.describe());
                }
            }
        });

        // KeyListener: pressing ENTER in the quantity box submits the request
        qtyField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    submitRequest();
                }
            }
        });

        JButton submitBtn = new JButton("Submit Request");
        addHoverStatus(submitBtn, "Insert request into PriorityQueue ranked by urgency score.");
        submitBtn.addActionListener(e -> submitRequest());

        addHoverStatus(allocateBtn, "Process queue in priority order using 3 concurrent dispatch threads.");
        allocateBtn.addActionListener(e -> allocate());

        top.add(new JLabel("Zone")); top.add(zoneCombo);
        top.add(new JLabel("Kit")); top.add(kitCombo);
        top.add(new JLabel("Quantity")); top.add(qtyField);
        top.add(submitBtn);
        top.add(allocateBtn);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTable(queueModel)), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildResultsTab() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(new JTable(histModel)),
                new JScrollPane(reportArea));
        split.setDividerLocation(240);
        panel.add(split, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        JButton saveBtn = new JButton("Save All Data & Report");
        addHoverStatus(saveBtn, "Export zones, inventory, allocations CSV and text report to data/.");
        saveBtn.addActionListener(e -> {
            saveData();
            status.setText("All CSV files and report saved to data/ folder.");
        });
        bottom.add(saveBtn);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private void submitRequest() {
        DisasterZone z = (DisasterZone) zoneCombo.getSelectedItem();
        ReliefKit k = (ReliefKit) kitCombo.getSelectedItem();
        if (z == null || k == null) {
            error("Select both a zone and a relief kit.");
            return;
        }
        try {
            int qty = Integer.parseInt(qtyField.getText().trim());
            ReliefRequest req = engine.submit(z, k, qty);
            qtyField.setText("");
            refreshAll();
            status.setText("Queued: " + req);
        } catch (NumberFormatException ex) {
            error("Please enter a valid number for quantity.");
        } catch (KitFlowException ex) {
            error(ex.getMessage());
        }
    }

    private void allocate() {
        allocateBtn.setEnabled(false);
        status.setText("Allocating and dispatching...");
        new Thread(() -> {
            engine.processAll(3, 400);
            SwingUtilities.invokeLater(() -> {
                refreshAll();
                allocateBtn.setEnabled(true);
                status.setText("Allocation complete.");
            });
        }, "allocator").start();
    }

    public void saveData() {
        try {
            store.save("zones.csv", "id,name,severity,population,daysSinceAid,vulnerablePct", zones.all());
            store.save("inventory.csv", "type,id,name,stock,extra", inventory.all());
            store.save("allocations.csv", "requestId,zone,kit,requested,allocated,status,score,time", engine.getHistory());
            store.saveText("report.txt", reports.buildReport(engine.getHistory()));
        } catch (KitFlowException ex) {
            error("Save failed: " + ex.getMessage());
        }
    }

    public void refreshAll() {
        zonesModel.setRowCount(0);
        Object prevZone = zoneCombo.getSelectedItem();
        zoneCombo.removeAllItems();
        for (DisasterZone z : zones.rankedZones()) {
            zonesModel.addRow(new Object[]{
                    z.getZoneId(), z.getName(), z.getSeverity(), z.getPopulation(),
                    z.getDaysSinceAid(), z.getVulnerablePct(),
                    String.format(Locale.US, "%.2f", z.computePriorityScore()), z.priorityBand()
            });
            zoneCombo.addItem(z);
        }
        if (prevZone != null) zoneCombo.setSelectedItem(prevZone);

        invModel.setRowCount(0);
        Object prevKit = kitCombo.getSelectedItem();
        kitCombo.removeAllItems();
        for (ReliefKit k : inventory.all()) {
            invModel.addRow(new Object[]{
                    k.getKitId(), k.getCategory(), k.getName(), k.getStock(), k.getUrgencyWeight()
            });
            kitCombo.addItem(k);
        }
        if (prevKit != null) kitCombo.setSelectedItem(prevKit);

        queueModel.setRowCount(0);
        for (ReliefRequest r : engine.pendingSnapshot()) {
            queueModel.addRow(new Object[]{
                    "#" + r.getRequestId(), r.getZone().getName(), r.getKit().getName(),
                    r.getQuantity(), String.format(Locale.US, "%.2f", r.computePriorityScore()),
                    r.priorityBand()
            });
        }

        histModel.setRowCount(0);
        for (AllocationRecord rec : engine.getHistory()) {
            histModel.addRow(new Object[]{
                    "#" + rec.getRequestId(), rec.getZoneName(), rec.getKitName(),
                    rec.getRequested(), rec.getAllocated(), rec.getStatus().name(),
                    String.format(Locale.US, "%.2f", rec.getPriorityScore())
            });
        }

        reportArea.setText(reports.buildReport(engine.getHistory()));
        if (kitCombo.getSelectedItem() instanceof ReliefKit) {
            status.setText(((ReliefKit) kitCombo.getSelectedItem()).describe());
        }
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "KitFlow Validation Error", JOptionPane.ERROR_MESSAGE);
    }
}
