package com.apexmotors.erp.exceptions;

public class QueryValidationError extends ERPBaseException {
    public QueryValidationError(String field, String reason) {
        super(String.format("Invalid field '%s': %s. Please correct and resubmit.", field, reason), "MINOR");
        System.out.printf("\n[QUERY ERROR] Field '%s' is invalid — %s. Please correct it and try again.\n", field, reason);
    }
}
