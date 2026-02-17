package com.sm.rpg.components;

import com.sime.components.Component;

public record HomePosition(int x, int y, int roamRadius) implements Component {

    public HomePosition {
        if (roamRadius < 0) {
            throw new IllegalArgumentException("Roam radius must be non-negative");
        }
    }
}

