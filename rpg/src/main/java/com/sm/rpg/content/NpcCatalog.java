package com.sm.rpg.content;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

public final class NpcCatalog {

    private static final NpcArchetype[] VALUES = NpcArchetype.values();
    private static final Map<String, NpcArchetype> BY_ID = buildById();
    private static final Map<Character, NpcArchetype> BY_SYMBOL = buildBySymbol();

    private NpcCatalog() {
    }

    public static NpcArchetype byId(String id) {
        if (id == null || id.isBlank()) {
            return NpcArchetype.VILLAGER;
        }

        return BY_ID.getOrDefault(id.toLowerCase(Locale.ROOT), NpcArchetype.VILLAGER);
    }

    public static NpcArchetype random(Random rng) {
        return VALUES[rng.nextInt(VALUES.length)];
    }

    public static NpcArchetype fromMapSymbol(char c) {
        return BY_SYMBOL.get(c);
    }

    private static Map<String, NpcArchetype> buildById() {
        var values = new HashMap<String, NpcArchetype>();
        for (var type : VALUES) {
            values.put(type.id(), type);
        }
        return Map.copyOf(values);
    }

    private static Map<Character, NpcArchetype> buildBySymbol() {
        var values = new HashMap<Character, NpcArchetype>();
        values.put('N', NpcArchetype.VILLAGER);
        values.put('M', NpcArchetype.MERCHANT);
        values.put('H', NpcArchetype.GUARD);
        return Map.copyOf(values);
    }
}

