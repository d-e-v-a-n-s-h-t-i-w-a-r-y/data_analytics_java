package com.apexmotors.erp;

import com.apexmotors.erp.components.*;
import com.apexmotors.erp.models.InternalRecord;

import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        String baseDir = "../erp_analytics";
        String configPath = "config/settings.yaml";
        
        System.out.println("\n============================================================");
        System.out.println("   ERP DATA ANALYTICS SUB-SYSTEM — Full Pipeline Run (JAVA) ");
        System.out.println("============================================================");

        try {
            System.out.println("\n[1/5] Collecting data from sub-systems…");
            List<InternalRecord> rawRecords = DataCollection.collectAll(configPath, baseDir);

            System.out.println("\n[2/5] Integrating and validating records…");
            List<InternalRecord> cleanRecords = DataIntegration.integrate(rawRecords);

            System.out.println("\n[3/5] Storing records to database (MySQL)…");
            DataStorage storage = DataStorage.getStorage(configPath, baseDir);
            storage.save(cleanRecords);
            System.out.println("      → Saved to database '" + storage.getDbName() + "'");

            System.out.println("\n[4/5] Processing aggregations and computing KPIs…");
            Map<String, Object> summaries = DataProcessing.aggregate(storage);
            Map<String, Object> kpis = AnalyticsEngine.computeKpis(summaries);

            System.out.println("\n[5/5] Rendering dashboard and generating reports…");
            String outputDir = "outputs";
            Dashboard.render(kpis, outputDir);
            ReportGenerator.generate(kpis, outputDir, 30);

            storage.close();
            System.out.println("\nReports and charts saved to: " + outputDir);
            System.out.println("Done.\n");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
