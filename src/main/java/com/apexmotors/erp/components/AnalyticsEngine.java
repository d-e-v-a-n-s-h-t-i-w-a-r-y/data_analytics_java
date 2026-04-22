package com.apexmotors.erp.components;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public class AnalyticsEngine {
    private static final Logger logger = Logger.getLogger("erp_analytics.analytics");

    public static Map<String, Object> computeKpis(Map<String, Object> summaries) {
        Map<String, Object> kpis = new HashMap<>(summaries);

        double revenue = (double) summaries.getOrDefault("total_revenue", 0.0);
        double expenses = (double) summaries.getOrDefault("total_expenses", 0.0);
        double payroll = (double) summaries.getOrDefault("total_payroll", 0.0);
        long employees = (long) summaries.getOrDefault("active_employee_count", 1L);

        double netProfit = revenue - expenses - payroll;
        kpis.put("net_profit", netProfit);
        kpis.put("profit_margin_pct", revenue > 0 ? (netProfit / revenue * 100) : 0.0);
        kpis.put("revenue_per_employee", employees > 0 ? (revenue / employees) : 0.0);
        kpis.put("payroll_to_revenue_pct", revenue > 0 ? (payroll / revenue * 100) : 0.0);
        
        kpis.put("avg_monthly_salary", summaries.getOrDefault("avg_monthly_salary", 0.0));
        kpis.put("inventory_total_value", summaries.getOrDefault("inventory_total_value", 0.0));
        
        List<?> lowStock = (List<?>) summaries.get("low_stock_items");
        kpis.put("low_stock_item_count", lowStock != null ? lowStock.size() : 0);
        
        kpis.put("total_sales_amount", summaries.getOrDefault("total_sales_amount", 0.0));
        kpis.put("avg_order_value", summaries.getOrDefault("avg_order_value", 0.0));

        List<Map<String, Object>> topProducts = (List<Map<String, Object>>) summaries.get("top_products");
        if (topProducts != null && !topProducts.isEmpty()) {
            kpis.put("top_selling_product", topProducts.get(0).get("product_name"));
            kpis.put("top_selling_product_revenue", topProducts.get(0).get("total"));
        } else {
            kpis.put("top_selling_product", "N/A");
            kpis.put("top_selling_product_revenue", 0.0);
        }

        kpis.put("sales_by_region", summaries.get("sales_by_region"));
        kpis.put("headcount_by_department", summaries.get("headcount_by_department"));
        kpis.put("customers_by_segment", summaries.get("customers_by_segment"));
        kpis.put("top_products", topProducts);
        kpis.put("low_stock_items", lowStock);

        int count = 0;
        for (Object val : kpis.values()) {
            if (!(val instanceof Map) && !(val instanceof List)) count++;
        }
        logger.info(String.format("Analytics engine computed %d KPIs.", count));
        
        return kpis;
    }
}
