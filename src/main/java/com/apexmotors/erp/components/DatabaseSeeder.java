package com.apexmotors.erp.components;

import com.apexmotors.erp.models.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class DatabaseSeeder {
    private static final String[] CATEGORIES = {"revenue", "expense", "tax", "manufacturing", "parts_procurement", "warranty", "payroll"};
    private static final String[] DEPARTMENTS = {"HR", "Engineering", "Sales", "Marketing", "Finance"};
    private static final String[] REGIONS = {"North America", "Europe", "Asia", "South America", "Africa"};
    private static final String[] SEGMENTS = {"Enterprise", "Small Business", "Consumer", "Government"};
    private static final String[] PRODUCTS = {
        "High-Performance Brake Pads", "Synthetic V8 Engine Oil", "All-Season Tires",
        "Spark Plug Set", "12V Car Battery", "LED Headlight Bulbs", "Air Filter",
        "Wiper Blades", "Radiator Coolant", "Transmission Fluid", "Timing Belt",
        "Suspension Struts", "Fuel Injector Kit", "Alternator", "Starter Motor"
    };

    public static void seedLotsOfData(DataStorage storage) {
        System.out.println("Wiping old data...");
        // Clear all tables to wipe out the huge deficit from previous random seed
        storage.executeUpdate("DELETE FROM financial_records");
        storage.executeUpdate("DELETE FROM employee_records");
        storage.executeUpdate("DELETE FROM inventory_records");
        storage.executeUpdate("DELETE FROM customer_records");
        storage.executeUpdate("DELETE FROM sales_records");

        Random rand = new Random();
        List<InternalRecord> batch = new ArrayList<>();
        int batchSize = 1000;
        
        System.out.println("Seeding Realistic Database...");
        
        // 1. Generate 50 Employee Records (Total Payroll ~2M)
        for (int i = 0; i < 50; i++) {
            double salary = 30000 + rand.nextDouble() * 20000;
            EmployeeRecord er = new EmployeeRecord(
                "EMP-" + i,
                "user" + i,
                DEPARTMENTS[rand.nextInt(DEPARTMENTS.length)],
                "Staff",
                salary,
                LocalDate.now().minusDays(rand.nextInt(1000)),
                "active",
                true,
                SubSystem.HR
            );
            batch.add(er);
        }
        
        // 2. Generate 200 Inventory Records
        for (int i = 0; i < 200; i++) {
            InventoryRecord ir = new InventoryRecord(
                "INV-" + i,
                PRODUCTS[rand.nextInt(PRODUCTS.length)] + " Variant " + i,
                "Parts",
                rand.nextInt(500),
                500 + rand.nextDouble() * 2000,
                50,
                LocalDate.now().minusDays(rand.nextInt(30)),
                SubSystem.INVENTORY
            );
            batch.add(ir);
        }
        
        // 3. Generate 500 Customer Records
        for (int i = 0; i < 500; i++) {
            CustomerRecord cr = new CustomerRecord(
                "CUST-" + i,
                "Customer " + i,
                "cust" + i + "@example.com",
                SEGMENTS[rand.nextInt(SEGMENTS.length)],
                LocalDate.now().minusDays(rand.nextInt(365)),
                "Email",
                rand.nextDouble() * 100,
                SubSystem.CRM
            );
            batch.add(cr);
        }
        
        // 4. Generate 500 Sales Records (~1 Crore Total Sales)
        double totalSalesAmount = 0;
        for (int i = 0; i < 500; i++) {
            int qty = 1 + rand.nextInt(20);
            double price = 500 + rand.nextDouble() * 1500;
            double amount = qty * price;
            totalSalesAmount += amount;
            
            SalesRecord sr = new SalesRecord(
                "SALE-" + i,
                LocalDate.now().minusDays(rand.nextInt(365)),
                "PROD-" + rand.nextInt(200),
                PRODUCTS[rand.nextInt(PRODUCTS.length)],
                qty,
                price,
                amount,
                "CUST-" + rand.nextInt(500),
                "EMP-" + rand.nextInt(50),
                REGIONS[rand.nextInt(REGIONS.length)],
                SubSystem.SALES
            );
            batch.add(sr);
            if (batch.size() >= batchSize) { storage.save(batch); batch.clear(); }
        }

        // 5. Generate Financial Records (Matching ~1 Crore Revenue, lower expenses)
        // 500 Revenue entries
        for (int i = 0; i < 500; i++) {
            FinancialRecord fr = new FinancialRecord(
                "TXN-REV-" + i,
                LocalDate.now().minusDays(rand.nextInt(365)),
                (totalSalesAmount / 500) * (0.5 + rand.nextDouble()), // distribute total sales
                "INR",
                "revenue",
                "Sales",
                "Product Sale",
                SubSystem.FINANCE
            );
            batch.add(fr);
        }
        
        // 100 Expense entries (Total ~2.5M)
        for (int i = 0; i < 100; i++) {
            FinancialRecord fr = new FinancialRecord(
                "TXN-EXP-" + i,
                LocalDate.now().minusDays(rand.nextInt(365)),
                5000 + rand.nextDouble() * 20000,
                "INR",
                "expense", // Will be mapped as expense
                DEPARTMENTS[rand.nextInt(DEPARTMENTS.length)],
                "General Expense",
                SubSystem.FINANCE
            );
            batch.add(fr);
        }

        // 50 Payroll entries (Total ~2M)
        for (int i = 0; i < 50; i++) {
            FinancialRecord fr = new FinancialRecord(
                "TXN-PAY-" + i,
                LocalDate.now().minusDays(rand.nextInt(30)),
                40000,
                "INR",
                "payroll",
                "HR",
                "Monthly Salary",
                SubSystem.FINANCE
            );
            batch.add(fr);
        }

        if (!batch.isEmpty()) {
            storage.save(batch);
            batch.clear();
        }
        
        System.out.println("Realistic Seeding completed.");
    }
}
