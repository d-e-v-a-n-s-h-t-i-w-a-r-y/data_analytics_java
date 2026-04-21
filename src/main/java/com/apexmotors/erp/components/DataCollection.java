package com.apexmotors.erp.components;

import com.apexmotors.erp.adapters.*;
import com.apexmotors.erp.models.InternalRecord;
import org.yaml.snakeyaml.Yaml;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public class DataCollection {
    private static final Logger logger = Logger.getLogger("erp_analytics.collection");

    public static List<InternalRecord> collectAll(String configPath, String baseDir) {
        Yaml yaml = new Yaml();
        List<InternalRecord> allRecords = new ArrayList<>();
        
        try (InputStream inputStream = new FileInputStream(baseDir + "/" + configPath)) {
            Map<String, Object> config = yaml.load(inputStream);
            Map<String, Map<String, Object>> subsystems = (Map<String, Map<String, Object>>) config.get("subsystems");
            
            for (Map.Entry<String, Map<String, Object>> entry : subsystems.entrySet()) {
                String name = entry.getKey();
                Map<String, Object> cfg = entry.getValue();
                
                boolean isActive = cfg.containsKey("active") && (Boolean) cfg.get("active");
                if (!isActive) {
                    logger.info(String.format("Sub-system '%s' is inactive — skipping.", name));
                    continue;
                }
                
                // config data_source is already relative to the base directory of the python project
                String dataSource = baseDir + "/" + cfg.get("data_source");
                BaseAdapter adapter = getAdapter(name, dataSource);
                
                if (adapter == null) {
                    logger.warning(String.format("No adapter registered for sub-system '%s' — skipping.", name));
                    continue;
                }
                
                try {
                    List<InternalRecord> records = adapter.fetch();
                    logger.info(String.format("Collected %d records from '%s'.", records.size(), name));
                    allRecords.addAll(records);
                } catch (Exception exc) {
                    logger.severe(String.format("Failed to collect from '%s': %s", name, exc.getMessage()));
                }
            }
        } catch (Exception e) {
            logger.severe("Failed to load configuration: " + e.getMessage());
        }
        
        return allRecords;
    }
    
    private static BaseAdapter getAdapter(String name, String dataSource) {
        return switch (name.toLowerCase()) {
            case "finance" -> new FinanceAdapter(dataSource);
            case "hr" -> new HRAdapter(dataSource);
            case "inventory" -> new InventoryAdapter(dataSource);
            case "crm" -> new CRMAdapter(dataSource);
            case "sales" -> new SalesAdapter(dataSource);
            default -> null;
        };
    }
}
