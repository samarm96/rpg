package com.sm.rpg.worldgen;

import java.util.Random;

import com.sime.world.World;
import com.sm.rpg.loop.GameLog;
import com.sm.rpg.model.RpgModel;

public interface WorldGenerator {

    String id();

    WorldSpawnPlan generate(World world, RpgModel model, Random rng, GameLog log);
}
