package com.sm.rpg.components;

import com.sime.components.Component;

public final class Intent implements Component {

    private int dx;
    private int dy;
    private boolean attack;
    private boolean usePotion;

    public void move(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
        this.attack = false;
        this.usePotion = false;
    }

    public void attack() {
        this.dx = 0;
        this.dy = 0;
        this.attack = true;
        this.usePotion = false;
    }

    public void usePotion() {
        this.dx = 0;
        this.dy = 0;
        this.attack = false;
        this.usePotion = true;
    }

    public void waitTurn() {
        this.dx = 0;
        this.dy = 0;
        this.attack = false;
        this.usePotion = false;
    }

    public int dx() {
        return dx;
    }

    public int dy() {
        return dy;
    }

    public boolean attackFlag() {
        return attack;
    }

    public boolean usePotionFlag() {
        return usePotion;
    }
}
