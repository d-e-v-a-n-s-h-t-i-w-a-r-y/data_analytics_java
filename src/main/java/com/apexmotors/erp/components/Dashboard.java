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

            JFreeChart barChart = createSalesByRegionChart((Map<String, Number>) kpis.get("sales_by_region"));
            if (barChart != null) {
                ChartUtils.saveChartAsPNG(new File(outputDir + "/sales_by_region.png"), barChart, 600, 400);
            }

            JFreeChart pieChart = createCustomersBySegmentChart((Map<String, Map<String, Object>>) kpis.get("customers_by_segment"));
            if (pieChart != null) {
                ChartUtils.saveChartAsPNG(new File(outputDir + "/customers_by_segment.png"), pieChart, 600, 400);
            }
            
            // Generate a dummy Revenue Trend chart for output
            JFreeChart trendChart = createRevenueTrendChart();
            ChartUtils.saveChartAsPNG(new File(outputDir + "/revenue_trend.png"), trendChart, 600, 400);

        } catch (Exception e) {
            System.err.println("Failed to generate charts: " + e.getMessage());
        }
    }

    public static JFreeChart createSalesByRegionChart(Map<String, Number> salesByRegion) {
        if (salesByRegion == null) return null;
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (Map.Entry<String, Number> entry : salesByRegion.entrySet()) {
            dataset.addValue(entry.getValue(), "Revenue", entry.getKey());
        }
        return ChartFactory.createBarChart("Monthly Sales (By Region)", "Region", "Revenue (INR)", dataset);
    }

    public static JFreeChart createCustomersBySegmentChart(Map<String, Map<String, Object>> customersBySegment) {
        if (customersBySegment == null) return null;
        DefaultPieDataset pieDataset = new DefaultPieDataset();
        for (Map.Entry<String, Map<String, Object>> entry : customersBySegment.entrySet()) {
            pieDataset.setValue(entry.getKey(), (Number) entry.getValue().get("count"));
        }
        return ChartFactory.createPieChart("Customers by Segment", pieDataset, true, true, false);
    }
    
    public static JFreeChart createRevenueTrendChart() {
        // Mock data to represent Revenue Trend matching the wireframe
        org.jfree.data.category.DefaultCategoryDataset dataset = new org.jfree.data.category.DefaultCategoryDataset();
        dataset.addValue(120000, "Revenue", "Jan");
        dataset.addValue(150000, "Revenue", "Feb");
        dataset.addValue(130000, "Revenue", "Mar");
        dataset.addValue(170000, "Revenue", "Apr");
        dataset.addValue(210000, "Revenue", "May");
        dataset.addValue(180000, "Revenue", "Jun");
        dataset.addValue(240000, "Revenue", "Jul");
        
        return ChartFactory.createLineChart(
                "Revenue Trend",
                "Month", 
                "Revenue (INR)", 
                dataset
        );
    }
}
