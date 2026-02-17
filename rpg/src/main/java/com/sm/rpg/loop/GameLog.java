package com.sm.rpg.loop;

import java.util.ArrayDeque;
import java.util.List;

public final class GameLog {

    private final int capacity;
    private final ArrayDeque<String> entries;

    public GameLog(int capacity) {
        this.capacity = Math.max(1, capacity);
        this.entries = new ArrayDeque<>();
    }

    public void add(String message) {
        if (message == null || message.isBlank()) {
            return;
        }

        entries.addLast(message);
        while (entries.size() > capacity) {
            entries.removeFirst();
        }
    }

    public List<String> recent() {
        return List.copyOf(entries);
    }
}
