package com.sm.rpg.loop;

import java.util.ArrayDeque;

public final class TurnInputBuffer {

    private final ArrayDeque<TurnCommand> pending = new ArrayDeque<>();

    public synchronized void submit(TurnCommand command) {
        if (command == null) {
            return;
        }
        pending.addLast(command);
    }

    public synchronized TurnCommand consume() {
        var current = pending.pollFirst();
        if (current == null) {
            return TurnCommand.WAIT;
        }
        return current;
    }

    public synchronized int pendingCount() {
        return pending.size();
    }

    public synchronized void clear() {
        pending.clear();
    }
}
