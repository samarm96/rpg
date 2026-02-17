package com.sm.rpg.content;

public enum NpcArchetype {
    VILLAGER("villager", "Villager", 'n', "The roads are safer with you nearby."),
    MERCHANT("merchant", "Merchant", 'm', "I trade by rumor and by road."),
    GUARD("guard", "Town Guard", 'h', "Stay alert near the dungeons.");

    private final String id;
    private final String displayName;
    private final char glyph;
    private final String greeting;

    NpcArchetype(String id, String displayName, char glyph, String greeting) {
        this.id = id;
        this.displayName = displayName;
        this.glyph = glyph;
        this.greeting = greeting;
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public char glyph() {
        return glyph;
    }

    public String greeting() {
        return greeting;
    }
}

