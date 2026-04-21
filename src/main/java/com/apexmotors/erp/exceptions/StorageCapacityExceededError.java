package com.apexmotors.erp.exceptions;

public class StorageCapacityExceededError extends ERPBaseException {
    public StorageCapacityExceededError(double currentMb, double limitMb) {
        super(String.format("Storage capacity exceeded: %.1f MB used of %.1f MB limit. Writes paused. Admin alerted.", currentMb, limitMb), "WARNING");
        System.out.printf("\n[STORAGE FULL] Database is at %.1f/%.1f MB. Writes have been paused. Please free up space before continuing.\n", currentMb, limitMb);
    }
}
