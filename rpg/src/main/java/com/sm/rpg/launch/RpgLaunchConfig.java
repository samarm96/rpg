package com.sm.rpg.launch;

import com.sm.rpg.model.RpgModel;
import com.sm.rpg.worldgen.WorldGenerator;

public record RpgLaunchConfig(
    RpgModel model,
    WorldGenerator generator,
    String summary,
    boolean helpRequested
) {
}
