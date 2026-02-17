package com.sm.rpg.viewer;

import com.sime.viewer.BodyView;

public record RpgBodyView(
    int id,
    float x,
    float y,
    boolean player,
    float healthRatio
) implements BodyView {
}
