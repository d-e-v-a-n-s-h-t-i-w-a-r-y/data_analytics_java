package com.apexmotors.erp.models;

import java.time.LocalDate;

public record CustomerRecord(
    String customerId,
    String name,
    String email,
    String segment,
    LocalDate interactionDate,
    String interactionType,
    double valueScore,
    SubSystem source
) implements InternalRecord {}
