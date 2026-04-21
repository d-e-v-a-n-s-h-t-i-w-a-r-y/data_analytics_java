package com.apexmotors.erp.models;

import java.time.LocalDate;

public record InventoryRecord(
    String itemId,
    String name,
    String category,
    int quantity,
    double unitCost,
    int reorderLevel,
    LocalDate lastUpdated,
    SubSystem source
) implements InternalRecord {}
