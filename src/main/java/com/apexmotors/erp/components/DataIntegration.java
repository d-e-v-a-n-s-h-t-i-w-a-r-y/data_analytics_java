package com.apexmotors.erp.components;

import com.apexmotors.erp.exceptions.DataIntegrationError;
import com.apexmotors.erp.models.*;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Logger;

public class DataIntegration {
    private static final Logger logger = Logger.getLogger("erp_analytics.integration");

    private static String getRecordKey(InternalRecord record) {
        if (record instanceof FinancialRecord r) return "FinancialRecord:" + r.transactionId() + ":" + r.date();
        if (record instanceof EmployeeRecord r) return "EmployeeRecord:" + r.employeeId() + ":" + r.username();
        if (record instanceof InventoryRecord r) return "InventoryRecord:" + r.itemId() + ":" + r.name();
        if (record instanceof CustomerRecord r) return "CustomerRecord:" + r.customerId() + ":" + r.interactionDate();
        if (record instanceof SalesRecord r) return "SalesRecord:" + r.saleId() + ":" + r.date();
        return record.toString();
    }

    private static boolean isInvalid(InternalRecord record) {
        // Validate: all fields must be non-null and non-empty string. By reflection to match python's dynamic approach
        for (Field f : record.getClass().getDeclaredFields()) {
            f.setAccessible(true);
            try {
                Object val = f.get(record);
                if (val == null) return true;
                if (val instanceof String && ((String) val).trim().isEmpty()) return true;
            } catch (Exception e) {
                return true;
            }
        }
        return false;
    }

    public static List<InternalRecord> integrate(List<InternalRecord> rawRecords) {
        List<InternalRecord> clean = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        int skippedInvalid = 0;
        int skippedDupe = 0;

        for (InternalRecord record : rawRecords) {
            if (isInvalid(record)) {
                skippedInvalid++;
                continue;
            }

            String key = getRecordKey(record);
            if (seen.contains(key)) {
                skippedDupe++;
                continue;
            }

            seen.add(key);
            clean.add(record);
        }

        if (skippedInvalid > 0) {
            try {
                throw new DataIntegrationError("integration", skippedInvalid, "null or empty required fields");
            } catch (DataIntegrationError ignored) {}
        }

        logger.info(String.format("Integration complete: %d valid, %d invalid skipped, %d duplicates removed.",
                clean.size(), skippedInvalid, skippedDupe));
        
        return clean;
    }
}
