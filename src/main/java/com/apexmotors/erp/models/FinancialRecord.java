package com.apexmotors.erp.models;

import java.time.LocalDate;

public record FinancialRecord(
    String transactionId,
    LocalDate date,
    double amount,
    String currency,
    String category,
    String department,
    String description,
    SubSystem source
) implements InternalRecord {}
