package com.apexmotors.erp.adapters;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.apexmotors.erp.models.EmployeeRecord;
import com.apexmotors.erp.models.InternalRecord;
import com.apexmotors.erp.models.SubSystem;
import com.apexmotors.erp.exceptions.DataSourceUnavailableError;
import com.apexmotors.erp.exceptions.DataIntegrationError;

import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class HRAdapter extends BaseAdapter {
    public HRAdapter(String dataSource) { super(dataSource); }

    @Override
    public List<InternalRecord> fetch() {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = DataSourceUnavailableError.retryWithBackoff(() -> mapper.readTree(new File(dataSource)), dataSource);

        List<InternalRecord> records = new ArrayList<>();
        int skipped = 0;
        
        JsonNode employees = root.path("employees");
        for (JsonNode emp : employees) {
            try {
                String status = emp.get("emp_status").asText();
                records.add(new EmployeeRecord(
                    emp.get("emp_id").asText(),
                    emp.get("full_name").asText(),       
                    emp.get("dept").asText(),
                    emp.get("designation").asText(),
                    emp.get("monthly_ctc").asDouble(),
                    LocalDate.parse(emp.get("doj").asText(), DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                    status,
                    "active".equals(status),
                    SubSystem.HR
                ));
            } catch (Exception e) {
                skipped++;
            }
        }

        if (skipped > 0) {
            throw new DataIntegrationError("hr", skipped, "missing or malformed fields");
        }
        return records;
    }
}
