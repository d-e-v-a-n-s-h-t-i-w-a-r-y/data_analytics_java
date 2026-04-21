package com.apexmotors.erp.adapters;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.apexmotors.erp.models.CustomerRecord;
import com.apexmotors.erp.models.InternalRecord;
import com.apexmotors.erp.models.SubSystem;
import com.apexmotors.erp.exceptions.DataSourceUnavailableError;
import com.apexmotors.erp.exceptions.DataIntegrationError;

import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class CRMAdapter extends BaseAdapter {
    public CRMAdapter(String dataSource) { super(dataSource); }

    @Override
    public List<InternalRecord> fetch() {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = DataSourceUnavailableError.retryWithBackoff(() -> mapper.readTree(new File(dataSource)), dataSource);

        List<InternalRecord> records = new ArrayList<>();
        int skipped = 0;
        
        JsonNode interactions = root.path("interactions");
        for (JsonNode inter : interactions) {
            try {
                records.add(new CustomerRecord(
                    inter.get("cust_id").asText(),
                    inter.get("cust_name").asText(),
                    inter.has("cust_email") ? inter.get("cust_email").asText() : null,
                    inter.has("cust_segment") ? inter.get("cust_segment").asText() : null,
                    LocalDate.parse(inter.get("contact_date").asText(), DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                    inter.has("contact_type") ? inter.get("contact_type").asText() : null,
                    inter.has("score") ? inter.get("score").asDouble() : 0.0,
                    SubSystem.CRM
                ));
            } catch (Exception e) {
                skipped++;
            }
        }

        if (skipped > 0) {
            throw new DataIntegrationError("crm", skipped, "missing or malformed fields");
        }
        return records;
    }
}
