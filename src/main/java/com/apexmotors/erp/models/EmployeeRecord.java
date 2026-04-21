package com.apexmotors.erp.models;

import java.time.LocalDate;

public record EmployeeRecord(
    String employeeId,
    String username,
    String department,
    String role,
    double salary,
    LocalDate joinDate,
    String status,
    boolean isActive,
    SubSystem source
) implements InternalRecord {}
