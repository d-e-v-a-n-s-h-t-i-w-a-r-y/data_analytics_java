package com.apexmotors.erp.components;

import java.util.*;
import java.util.logging.Logger;

public class DataProcessing {
    private static final Logger logger = Logger.getLogger("erp_analytics.processing");

    private static double getDouble(Object obj) {
        if (obj == null) return 0.0;
        if (obj instanceof Number n) return n.doubleValue();
        return 0.0;
    }

    private static long getLong(Object obj) {
        if (obj == null) return 0L;
        if (obj instanceof Number n) return n.longValue();
        return 0L;
    }

    public static Map<String, Object> aggregate(DataStorage storage) {
        Map<String, Object> summaries = new HashMap<>();

        // Finance
        List<Map<String, Object>> finRows = storage.query("SELECT category, SUM(amount) as total FROM financial_records GROUP BY category");
        Map<String, Double> byCategory = new HashMap<>();
        for (Map<String, Object> row : finRows) {
            byCategory.put((String) row.get("category"), getDouble(row.get("total")));
        }
        summaries.put("finance_by_category", byCategory);
        summaries.put("total_revenue", byCategory.getOrDefault("revenue", 0.0) + byCategory.getOrDefault("vehicle_sales", 0.0));
        summaries.put("total_expenses", byCategory.getOrDefault("expense", 0.0) + byCategory.getOrDefault("tax", 0.0) + byCategory.getOrDefault("manufacturing", 0.0) + byCategory.getOrDefault("parts_procurement", 0.0) + byCategory.getOrDefault("warranty", 0.0));
        summaries.put("total_payroll", byCategory.getOrDefault("payroll", 0.0));

        List<Map<String, Object>> deptRows = storage.query("SELECT department, SUM(amount) as total FROM financial_records GROUP BY department");
        Map<String, Double> byDept = new HashMap<>();
        for (Map<String, Object> row : deptRows) {
            byDept.put((String) row.get("department"), getDouble(row.get("total")));
        }
        summaries.put("finance_by_department", byDept);

        // HR
        List<Map<String, Object>> empRows = storage.query("SELECT COUNT(*) as cnt, AVG(salary) as avg_sal, SUM(salary) as total_sal FROM employee_records WHERE status='active'");
        if (!empRows.isEmpty()) {
            summaries.put("active_employee_count", getLong(empRows.get(0).get("cnt")));
            summaries.put("avg_monthly_salary", getDouble(empRows.get(0).get("avg_sal")));
            summaries.put("total_monthly_salary_bill", getDouble(empRows.get(0).get("total_sal")));
        }

        List<Map<String, Object>> hrDeptRows = storage.query("SELECT department, COUNT(*) as cnt FROM employee_records WHERE status='active' GROUP BY department");
        Map<String, Long> headcountDept = new HashMap<>();
        for (Map<String, Object> row : hrDeptRows) {
            headcountDept.put((String) row.get("department"), getLong(row.get("cnt")));
        }
        summaries.put("headcount_by_department", headcountDept);

        // Inventory
        List<Map<String, Object>> invRows = storage.query("SELECT SUM(quantity * unit_cost) as total_value, COUNT(*) as item_count FROM inventory_records");
        if (!invRows.isEmpty()) {
            summaries.put("inventory_total_value", getDouble(invRows.get(0).get("total_value")));
            summaries.put("inventory_item_count", getLong(invRows.get(0).get("item_count")));
        }

        List<Map<String, Object>> lowStock = storage.query("SELECT name, quantity, reorder_level FROM inventory_records WHERE quantity <= reorder_level");
        summaries.put("low_stock_items", lowStock);

        // CRM
        List<Map<String, Object>> crmRows = storage.query("SELECT segment, COUNT(*) as cnt, AVG(value_score) as avg_score FROM customer_records GROUP BY segment");
        Map<String, Map<String, Object>> bySegment = new HashMap<>();
        for (Map<String, Object> row : crmRows) {
            Map<String, Object> segStats = new HashMap<>();
            segStats.put("count", getLong(row.get("cnt")));
            segStats.put("avg_score", getDouble(row.get("avg_score")));
            bySegment.put((String) row.get("segment"), segStats);
        }
        summaries.put("customers_by_segment", bySegment);

        List<Map<String, Object>> totalCrm = storage.query("SELECT COUNT(DISTINCT customer_id) as cnt FROM customer_records");
        summaries.put("total_unique_customers", !totalCrm.isEmpty() ? getLong(totalCrm.get(0).get("cnt")) : 0L);

        // Sales
        List<Map<String, Object>> salesRows = storage.query("SELECT SUM(total_amount) as total_sales, COUNT(*) as order_count, AVG(total_amount) as avg_order_value FROM sales_records");
        if (!salesRows.isEmpty()) {
            summaries.put("total_sales_amount", getDouble(salesRows.get(0).get("total_sales")));
            summaries.put("total_orders", getLong(salesRows.get(0).get("order_count")));
            summaries.put("avg_order_value", getDouble(salesRows.get(0).get("avg_order_value")));
        }

        List<Map<String, Object>> regionSales = storage.query("SELECT region, SUM(total_amount) as total FROM sales_records GROUP BY region");
        Map<String, Double> byRegion = new HashMap<>();
        for (Map<String, Object> row : regionSales) {
            byRegion.put((String) row.get("region"), getDouble(row.get("total")));
        }
        summaries.put("sales_by_region", byRegion);

        List<Map<String, Object>> topProducts = storage.query("SELECT product_name, SUM(total_amount) as total, SUM(quantity) as units FROM sales_records GROUP BY product_name ORDER BY total DESC");
        summaries.put("top_products", topProducts);

        logger.info(String.format("Data processing complete. %d summary metrics computed.", summaries.size()));
        return summaries;
    }
}
