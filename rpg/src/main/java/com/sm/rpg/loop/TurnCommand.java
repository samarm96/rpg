package com.sm.rpg.loop;

import java.util.Optional;

public enum TurnCommand {
    NORTH,
    SOUTH,
    WEST,
    EAST,
    ATTACK,
    USE_POTION,
    WAIT;

    public static Optional<TurnCommand> parse(String raw) {
        return switch (raw) {
            case "w", "north", "up" -> Optional.of(NORTH);
            case "s", "south", "down" -> Optional.of(SOUTH);
            case "a", "west", "left" -> Optional.of(WEST);
            case "d", "east", "right" -> Optional.of(EAST);
            case "f", "attack" -> Optional.of(ATTACK);
            case "p", "potion", "use" -> Optional.of(USE_POTION);
            case ".", "wait", "pass" -> Optional.of(WAIT);
            default -> Optional.empty();
        };
    }
}
