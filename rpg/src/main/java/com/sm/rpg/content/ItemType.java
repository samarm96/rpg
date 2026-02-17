package com.sm.rpg.content;

public enum ItemType {
    POTION("potion", "Potion"),
    HERB("herb", "Herb"),
    FANG("fang", "Fang"),
    BONE("bone", "Bone");

    private final String id;
    private final String label;

    ItemType(String id, String label) {
        this.id = id;
        this.label = label;
    }

    public String id() {
        return id;
    }

    public String label() {
        return label;
    }
}

