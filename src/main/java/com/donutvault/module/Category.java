package com.donutvault.module;

/**
 * Nhóm chức năng của module (dùng sắp xếp trong menu config / GUI).
 */
public enum Category {
    VISUALS("Visuals"),
    BASE("Base"),
    MINING("Mining");

    private final String label;

    Category(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
