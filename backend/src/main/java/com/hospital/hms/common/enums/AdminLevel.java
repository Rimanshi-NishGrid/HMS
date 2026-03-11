package com.hospital.hms.common.enums;

public enum AdminLevel {
    SUPER_ADMIN("Full system control and deletion rights"),
    SUB_ADMIN("Department-scoped control, no deletion rights"),
    STAFF("Limited operational access");

    private final String description;

    AdminLevel(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
