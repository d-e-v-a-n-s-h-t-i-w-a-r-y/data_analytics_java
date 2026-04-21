package com.apexmotors.erp.exceptions;

public class DataIntegrationError extends ERPBaseException {
    public DataIntegrationError(String source, int skipped, String reason) {
        super(String.format("Integration error from '%s': skipped %d record(s) — %s.", source, skipped, reason), "MAJOR");
        System.out.printf("\n[INTEGRATION ERROR] %d record(s) from '%s' were skipped due to: %s. Administrator has been notified.\n", skipped, source, reason);
    }
}
