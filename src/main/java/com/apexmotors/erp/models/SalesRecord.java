package com.apexmotors.erp.models;

import java.time.LocalDate;

public record SalesRecord(
    String saleId,
    LocalDate date,
    String productId,
    String productName,
    int quantity,
    double unitPrice,
    double totalAmount,
    String customerId,
    String salespersonId,
    String region,
    SubSystem source
) implements InternalRecord {}
