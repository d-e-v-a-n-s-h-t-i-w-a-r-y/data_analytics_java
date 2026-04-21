package com.apexmotors.erp.models;

public enum SubSystem {
    FINANCE, HR, INVENTORY, CRM, SALES;
    
    public static SubSystem fromString(String str) {
        if(str == null) return null;
        for(SubSystem s : values()) {
            if(s.name().equalsIgnoreCase(str)) return s;
        }
        return null;
    }
}
