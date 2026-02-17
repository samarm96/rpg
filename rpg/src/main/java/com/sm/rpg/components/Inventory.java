package com.sm.rpg.components;

import java.util.EnumMap;
import java.util.Map;

import com.sime.components.Component;
import com.sm.rpg.content.ItemType;

public final class Inventory implements Component {

    private int gold;
    private final EnumMap<ItemType, Integer> items = new EnumMap<>(ItemType.class);

    public Inventory(int gold) {
        this.gold = Math.max(0, gold);
    }

    public int gold() {
        return gold;
    }

    public void addGold(int amount) {
        gold = Math.max(0, gold + Math.max(0, amount));
    }

    public void addItem(ItemType type, int amount) {
        if (type == null || amount <= 0) {
            return;
        }

        items.merge(type, amount, Integer::sum);
    }

    public boolean removeItem(ItemType type, int amount) {
        if (type == null || amount <= 0) {
            return false;
        }

        int current = items.getOrDefault(type, 0);
        if (current < amount) {
            return false;
        }

        int next = current - amount;
        if (next == 0) {
            items.remove(type);
        } else {
            items.put(type, next);
        }
        return true;
    }

    public int itemCount(ItemType type) {
        return items.getOrDefault(type, 0);
    }

    public Map<ItemType, Integer> items() {
        return Map.copyOf(items);
    }
}
