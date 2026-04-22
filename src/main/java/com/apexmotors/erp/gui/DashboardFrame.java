package com.apexmotors.erp.gui;

import com.apexmotors.erp.components.AnalyticsEngine;
import com.apexmotors.erp.components.Dashboard;
import com.apexmotors.erp.components.DataProcessing;
import com.apexmotors.erp.components.DataStorage;
import com.apexmotors.erp.models.InternalRecord;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Map;

public class DashboardFrame extends JFrame {
    private KpiCardPanel salesCard;
    private KpiCardPanel revenueCard;
    private KpiCardPanel profitCard;
    private KpiCardPanel inventoryCard;
    
    private JPanel chartsPanel;
    private JTable resultsTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> moduleBox;
    private Map<String, Object> currentKpis;

    public DashboardFrame() {
        setTitle("ERP Data Analytics Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 800);
        setLocationRelativeTo(null);

        // Main Container
        JPanel mainContainer = new JPanel();
        mainContainer.setLayout(new BoxLayout(mainContainer, BoxLayout.Y_AXIS));
        mainContainer.setBorder(new EmptyBorder(10, 10, 10, 10));

        // 1. Filter Panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Filters"));
        
        JComboBox<String> dateRangeBox = new JComboBox<>(new String[]{"All Time", "Last 30 Days", "Year to Date"});
        moduleBox = new JComboBox<>(new String[]{"All Modules", "Sales", "Inventory", "HR"});
        JButton runQueryBtn = new JButton("Run Query");
        styleButtonAsPrimary(runQueryBtn);
        
        runQueryBtn.addActionListener(e -> runQueryPipeline());

        filterPanel.add(new JLabel("Date Range:"));
        filterPanel.add(dateRangeBox);
        filterPanel.add(new JLabel("Module Filter:"));
        filterPanel.add(moduleBox);
        filterPanel.add(runQueryBtn);
        
        filterPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        // 2. KPI Cards Panel
        JPanel kpiPanel = new JPanel(new GridLayout(1, 4, 10, 10));
        kpiPanel.setBorder(new EmptyBorder(10, 0, 10, 0));
        
        salesCard = new KpiCardPanel("Sales Amount", "₹0.00", new Color(46, 204, 113)); // Green
        revenueCard = new KpiCardPanel("Net Revenue", "₹0.00", new Color(241, 196, 15)); // Yellow
        profitCard = new KpiCardPanel("Net Profit", "₹0.00", new Color(231, 76, 60)); // Red
        inventoryCard = new KpiCardPanel("Avg Order Value", "₹0.00", new Color(52, 152, 219)); // Blue
        
        kpiPanel.add(salesCard);
        kpiPanel.add(revenueCard);
        kpiPanel.add(profitCard);
        kpiPanel.add(inventoryCard);
        kpiPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        // 3. Charts Panel
        chartsPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        chartsPanel.setBorder(BorderFactory.createTitledBorder("Charts"));
        chartsPanel.setPreferredSize(new Dimension(getWidth(), 300));
        
        // Add placeholders initially
        chartsPanel.add(new JLabel("Run Query to see Monthly Sales", SwingConstants.CENTER));
        chartsPanel.add(new JLabel("Run Query to see Revenue Trend", SwingConstants.CENTER));

        // 4. Action Buttons
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        JButton generateReportBtn = new JButton("Generate Report");
        styleButtonAsSecondary(generateReportBtn);
        
        JButton downloadPdfBtn = new JButton("Download PDF");
        styleButtonAsPrimary(downloadPdfBtn);

        JButton seedDataBtn = new JButton("Seed Dummy Data");
        styleButtonAsSecondary(seedDataBtn);
        
        generateReportBtn.addActionListener(e -> JOptionPane.showMessageDialog(this, "Report Generation Preview is currently shown in the table below."));
        downloadPdfBtn.addActionListener(e -> {
            if (currentKpis == null) {
                JOptionPane.showMessageDialog(this, "Please Run Query first before downloading a report.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
                String outDir = System.getProperty("user.home") + "/Downloads";
                com.apexmotors.erp.components.ReportGenerator.generate(currentKpis, outDir, 30);
                JOptionPane.showMessageDialog(this, "PDF Report successfully saved to: " + outDir);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Failed to generate report: " + ex.getMessage());
            } finally {
                setCursor(Cursor.getDefaultCursor());
            }
        });
        seedDataBtn.addActionListener(e -> runSeeder());

        actionPanel.add(seedDataBtn);
        actionPanel.add(generateReportBtn);
        actionPanel.add(downloadPdfBtn);
        actionPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        // 5. Query Results Table
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Query Results Table"));
        
        String[] columns = {"Metric", "Value"};
        tableModel = new DefaultTableModel(columns, 0);
        resultsTable = new JTable(tableModel);
        resultsTable.setFillsViewportHeight(true);
        
        JScrollPane scrollPane = new JScrollPane(resultsTable);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        // Add everything to main container
        mainContainer.add(filterPanel);
        mainContainer.add(kpiPanel);
        mainContainer.add(chartsPanel);
        mainContainer.add(actionPanel);
        mainContainer.add(tablePanel);

        add(mainContainer);
    }

    private void runQueryPipeline() {
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        
        SwingWorker<Map<String, Object>, Void> worker = new SwingWorker<>() {
            @Override
            protected Map<String, Object> doInBackground() throws Exception {
                String configPath = "config/settings.yaml";
                String baseDir = java.nio.file.Paths.get("").toAbsolutePath().toString();
                java.io.File configFile = new java.io.File(baseDir, configPath);
                if (!configFile.exists()) {
                    // Try to locate it based on user's likely path
                    baseDir = "c:/Users/devom/Downloads/erp_analytics_java";
                }
                DataStorage storage = DataStorage.getStorage(configPath, baseDir);
                Map<String, Object> summaries = DataProcessing.aggregate(storage);
                storage.close();
                return AnalyticsEngine.computeKpis(summaries);
            }

            @Override
            protected void done() {
                try {
                    Map<String, Object> kpis = get();
                    updateDashboard(kpis);
                } catch (Exception ex) {
                    Throwable root = ex;
                    while (root.getCause() != null) root = root.getCause();
                    JOptionPane.showMessageDialog(DashboardFrame.this, 
                        "Error running query: " + root.getMessage(), 
                        "Error", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                } finally {
                    setCursor(Cursor.getDefaultCursor());
                }
            }
        };
        worker.execute();
    }

    private void runSeeder() {
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                String configPath = "config/settings.yaml";
                String baseDir = java.nio.file.Paths.get("").toAbsolutePath().toString();
                java.io.File configFile = new java.io.File(baseDir, configPath);
                if (!configFile.exists()) {
                    baseDir = "c:/Users/devom/Downloads/erp_analytics_java";
                }
                DataStorage storage = DataStorage.getStorage(configPath, baseDir);
                com.apexmotors.erp.components.DatabaseSeeder.seedLotsOfData(storage);
                storage.close();
                return null;
            }

            @Override
            protected void done() {
                setCursor(Cursor.getDefaultCursor());
                try {
                    get();
                    JOptionPane.showMessageDialog(DashboardFrame.this, "Database seeded successfully!");
                    runQueryPipeline();
                } catch (Exception ex) {
                    Throwable root = ex;
                    while (root.getCause() != null) root = root.getCause();
                    JOptionPane.showMessageDialog(DashboardFrame.this, 
                        "Error seeding data: " + root.getMessage(), 
                        "Error", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void updateDashboard(Map<String, Object> kpis) {
        this.currentKpis = kpis;
        String selectedModule = (String) moduleBox.getSelectedItem();

        if ("HR".equals(selectedModule)) {
            salesCard.setTitle("ACTIVE EMPLOYEES");
            salesCard.setValue(String.format("%d", (Long) kpis.getOrDefault("active_employee_count", 0L)));
            revenueCard.setTitle("AVG MONTHLY SALARY");
            revenueCard.setValue(String.format("₹%.2f", (Double) kpis.getOrDefault("avg_monthly_salary", 0.0)));
            profitCard.setTitle("TOTAL MONTHLY PAYROLL");
            profitCard.setValue(String.format("₹%.2f", (Double) kpis.getOrDefault("total_monthly_salary_bill", 0.0)));
            inventoryCard.setTitle("-");
            inventoryCard.setValue("");
        } else if ("Inventory".equals(selectedModule)) {
            salesCard.setTitle("TOTAL INVENTORY VALUE");
            salesCard.setValue(String.format("₹%.2f", (Double) kpis.getOrDefault("inventory_total_value", 0.0)));
            revenueCard.setTitle("TOTAL ITEMS");
            revenueCard.setValue(String.format("%d", (Long) kpis.getOrDefault("inventory_item_count", 0L)));
            profitCard.setTitle("LOW STOCK ITEMS");
            Object lowStockObj = kpis.get("low_stock_items");
            int lowStockCount = (lowStockObj instanceof java.util.List) ? ((java.util.List<?>) lowStockObj).size() : 0;
            profitCard.setValue(String.format("%d", lowStockCount));
            inventoryCard.setTitle("-");
            inventoryCard.setValue("");
        } else {
            // Default (Sales / All Modules)
            salesCard.setTitle("SALES AMOUNT");
            salesCard.setValue(String.format("₹%.2f", (Double) kpis.getOrDefault("total_sales_amount", 0.0)));
            revenueCard.setTitle("NET REVENUE");
            revenueCard.setValue(String.format("₹%.2f", (Double) kpis.getOrDefault("net_profit", 0.0))); 
            profitCard.setTitle("NET PROFIT");
            profitCard.setValue(String.format("%.1f%%", (Double) kpis.getOrDefault("profit_margin_pct", 0.0)));
            inventoryCard.setTitle("AVG ORDER VALUE");
            inventoryCard.setValue(String.format("₹%.2f", (Double) kpis.getOrDefault("avg_order_value", 0.0)));
        }

        // Update Charts
        chartsPanel.removeAll();
        
        JFreeChart barChart = Dashboard.createSalesByRegionChart((Map<String, Number>) kpis.get("sales_by_region"));
        JFreeChart lineChart = Dashboard.createRevenueTrendChart();
        
        if (barChart != null) chartsPanel.add(new ChartPanel(barChart));
        if (lineChart != null) chartsPanel.add(new ChartPanel(lineChart));
        
        chartsPanel.revalidate();
        chartsPanel.repaint();

        // Update Table
        tableModel.setRowCount(0);
        for (Map.Entry<String, Object> entry : kpis.entrySet()) {
            if (!(entry.getValue() instanceof Map) && !(entry.getValue() instanceof java.util.List)) {
                tableModel.addRow(new Object[]{entry.getKey().replace("_", " ").toUpperCase(), entry.getValue().toString()});
            }
        }
    }

    private void styleButtonAsPrimary(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(new Color(24, 119, 242)); // Facebook Blue
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void styleButtonAsSecondary(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(new Color(228, 230, 235)); // Facebook secondary button grey
        btn.setForeground(Color.BLACK);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
}
