package com.apexmotors.erp.adapters;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.apexmotors.erp.models.InventoryRecord;
import com.apexmotors.erp.models.InternalRecord;
import com.apexmotors.erp.models.SubSystem;
import com.apexmotors.erp.exceptions.DataSourceUnavailableError;
import com.apexmotors.erp.exceptions.DataIntegrationError;

import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class InventoryAdapter extends BaseAdapter {
    public InventoryAdapter(String dataSource) { super(dataSource); }

    @Override
    public List<InternalRecord> fetch() {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = DataSourceUnavailableError.retryWithBackoff(() -> mapper.readTree(new File(dataSource)), dataSource);

        List<InternalRecord> records = new ArrayList<>();
        int skipped = 0;
        
        JsonNode items = root.path("items");
        for (JsonNode item : items) {
            try {
                records.add(new InventoryRecord(
                    item.get("sku").asText(),
                    item.get("item_name").asText(),
                    item.get("item_category").asText(),
                    item.get("qty_on_hand").asInt(),
                    item.get("cost_per_unit").asDouble(),
                    item.get("reorder_at").asInt(),
                    LocalDate.parse(item.get("updated_on").asText(), DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                    SubSystem.INVENTORY
                ));
            } catch (Exception e) {
                skipped++;
            }
        }

        if (skipped > 0) {
            throw new DataIntegrationError("inventory", skipped, "missing or malformed fields");
        }
        return records;
    }
}
