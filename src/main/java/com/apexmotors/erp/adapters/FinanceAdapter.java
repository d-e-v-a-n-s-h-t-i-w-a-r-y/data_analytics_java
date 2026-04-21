package com.apexmotors.erp.adapters;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.apexmotors.erp.models.FinancialRecord;
import com.apexmotors.erp.models.InternalRecord;
import com.apexmotors.erp.models.SubSystem;
import com.apexmotors.erp.exceptions.DataSourceUnavailableError;
import com.apexmotors.erp.exceptions.DataIntegrationError;

import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class FinanceAdapter extends BaseAdapter {
    public FinanceAdapter(String dataSource) { super(dataSource); }

    @Override
    public List<InternalRecord> fetch() {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = DataSourceUnavailableError.retryWithBackoff(() -> mapper.readTree(new File(dataSource)), dataSource);

        List<InternalRecord> records = new ArrayList<>();
        int skipped = 0;
        
        JsonNode transactions = root.path("transactions");
        for (JsonNode txn : transactions) {
            try {
                records.add(new FinancialRecord(
                    txn.get("txn_id").asText(),
                    LocalDate.parse(txn.get("txn_date").asText(), DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                    txn.get("amt").asDouble(),
                    txn.get("curr").asText(),
                    txn.get("type").asText(),
                    txn.get("dept").asText(),
                    txn.get("note").asText(),
                    SubSystem.FINANCE
                ));
            } catch (Exception e) {
                skipped++;
            }
        }

        if (skipped > 0) {
            throw new DataIntegrationError("finance", skipped, "missing or malformed fields");
        }
        return records;
    }
}
