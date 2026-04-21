package com.apexmotors.erp.components;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import java.io.File;
import java.util.Map;

public class Dashboard {
    public static void render(Map<String, Object> kpis, String outputDir) {
        System.out.println("\n==================================================");
        System.out.println("       ERP ANALYTICS DASHBOARD");
        System.out.println("==================================================");
        
        for (Map.Entry<String, Object> entry : kpis.entrySet()) {
            if (!(entry.getValue() instanceof Map) && !(entry.getValue() instanceof java.util.List)) {
                System.out.printf("  %-35s %s\n", entry.getKey().replace("_", " ").toUpperCase(), entry.getValue());
            }
        }
        
        System.out.println("==================================================");

        try {
            new File(outputDir).mkdirs();

            // Sales by region chart
            Map<String, Number> salesByRegion = (Map<String, Number>) kpis.get("sales_by_region");
            if (salesByRegion != null) {
                DefaultCategoryDataset dataset = new DefaultCategoryDataset();
                for (Map.Entry<String, Number> entry : salesByRegion.entrySet()) {
                    dataset.addValue(entry.getValue(), "Revenue", entry.getKey());
                }
                JFreeChart barChart = ChartFactory.createBarChart("Sales by Region", "Region", "Revenue (INR)", dataset);
                ChartUtils.saveChartAsPNG(new File(outputDir + "/sales_by_region.png"), barChart, 600, 400);
            }

            // Customers by segment pie chart
            Map<String, Map<String, Object>> customersBySegment = (Map<String, Map<String, Object>>) kpis.get("customers_by_segment");
            if (customersBySegment != null) {
                DefaultPieDataset pieDataset = new DefaultPieDataset();
                for (Map.Entry<String, Map<String, Object>> entry : customersBySegment.entrySet()) {
                    pieDataset.setValue(entry.getKey(), (Number) entry.getValue().get("count"));
                }
                JFreeChart pieChart = ChartFactory.createPieChart("Customers by Segment", pieDataset, true, true, false);
                ChartUtils.saveChartAsPNG(new File(outputDir + "/customers_by_segment.png"), pieChart, 600, 400);
            }
        } catch (Exception e) {
            System.err.println("Failed to generate charts: " + e.getMessage());
        }
    }
}
