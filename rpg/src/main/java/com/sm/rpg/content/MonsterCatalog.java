package com.sm.rpg.content;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

public final class MonsterCatalog {

    private static final MonsterArchetype[] VALUES = MonsterArchetype.values();
    private static final Map<String, MonsterArchetype> BY_ID = buildById();
    private static final Map<Character, MonsterArchetype> BY_SYMBOL = buildBySymbol();

    private MonsterCatalog() {
    }

    public static MonsterArchetype byId(String id) {
        if (id == null || id.isBlank()) {
            return MonsterArchetype.GOBLIN;
        }

        return BY_ID.getOrDefault(id.toLowerCase(Locale.ROOT), MonsterArchetype.GOBLIN);
    }

    public static MonsterArchetype random(Random rng) {
        return VALUES[rng.nextInt(VALUES.length)];
    }

    public static MonsterArchetype fromMapSymbol(char c) {
        return BY_SYMBOL.get(c);
    }

    private static Map<String, MonsterArchetype> buildById() {
        var values = new HashMap<String, MonsterArchetype>();
        for (var type : VALUES) {
            values.put(type.id(), type);
        }
        return Map.copyOf(values);
    }

    private static Map<Character, MonsterArchetype> buildBySymbol() {
        var values = new HashMap<Character, MonsterArchetype>();
        values.put('E', MonsterArchetype.GOBLIN);
        values.put('g', MonsterArchetype.GOBLIN);
        values.put('G', MonsterArchetype.GOBLIN);
        values.put('W', MonsterArchetype.WOLF);
        values.put('S', MonsterArchetype.SKELETON);
        values.put('O', MonsterArchetype.OGRE);

        for (var t : Arrays.asList(MonsterArchetype.values())) {
            values.put(Character.toLowerCase(t.glyph()), t);
        }
        return Map.copyOf(values);
    }
}

