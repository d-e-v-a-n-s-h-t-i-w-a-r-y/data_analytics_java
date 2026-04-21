package com.apexmotors.erp.adapters;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.apexmotors.erp.models.SalesRecord;
import com.apexmotors.erp.models.InternalRecord;
import com.apexmotors.erp.models.SubSystem;
import com.apexmotors.erp.exceptions.DataSourceUnavailableError;
import com.apexmotors.erp.exceptions.DataIntegrationError;

import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class SalesAdapter extends BaseAdapter {
    public SalesAdapter(String dataSource) { super(dataSource); }

    @Override
    public List<InternalRecord> fetch() {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = DataSourceUnavailableError.retryWithBackoff(() -> mapper.readTree(new File(dataSource)), dataSource);

        List<InternalRecord> records = new ArrayList<>();
        int skipped = 0;
        
        JsonNode orders = root.path("orders");
        for (JsonNode order : orders) {
            try {
                int qty = order.get("units").asInt();
                double price = order.get("price_per_unit").asDouble();
                records.add(new SalesRecord(
                    order.get("order_id").asText(),
                    LocalDate.parse(order.get("sale_date").asText(), DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                    order.get("prod_id").asText(),
                    order.get("prod_name").asText(),
                    qty,
                    price,
                    qty * price,
                    order.has("customer_ref") ? order.get("customer_ref").asText() : null,
                    order.has("rep_id") ? order.get("rep_id").asText() : null,
                    order.has("sale_region") ? order.get("sale_region").asText() : null,
                    SubSystem.SALES
                ));
            } catch (Exception e) {
                skipped++;
            }
        }

        if (skipped > 0) {
            throw new DataIntegrationError("sales", skipped, "missing or malformed fields");
        }
        return records;
    }
}
