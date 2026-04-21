package com.apexmotors.erp.exceptions;

public class InsufficientPermissionsError extends ERPBaseException {
    public InsufficientPermissionsError(String resource, String user) {
        super(String.format("Access denied to '%s' for user '%s'. Redirecting to admin.", resource, user), "MAJOR");
        System.out.printf("\n[ACCESS DENIED] You do not have permission to access '%s'. Please contact your administrator.\n", resource);
    }
}
