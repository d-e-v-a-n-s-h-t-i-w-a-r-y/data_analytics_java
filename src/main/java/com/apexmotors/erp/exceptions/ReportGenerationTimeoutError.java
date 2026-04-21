package com.apexmotors.erp.exceptions;

public class ReportGenerationTimeoutError extends ERPBaseException {
    public ReportGenerationTimeoutError(String reportName, int timeoutSeconds) {
        super(String.format("Report '%s' exceeded %ds timeout. Continuing in background.", reportName, timeoutSeconds), "WARNING");
        System.out.printf("\n[REPORT TIMEOUT] '%s' is taking longer than expected. It will continue in the background — you will be notified when complete.\n", reportName);
    }
}
