# RPG Module

An ECS RPG built on `sim-core` with:
- turn-based gameplay loop
- persistent world state in `sim-core` spatial fields
- text mode and OpenGL mode
- ASCII-style OpenGL rendering (new renderer), while keeping earlier GUI renderer classes

## Persistent Spatial Fields
- `terrain`: walls/open cells
- `loot`: loot piles on map cells
- `danger`: enemy pressure map that changes over turns
- `landmarks`: towns and dungeons (`T` and `D`)

## Run Text Mode
From the repo root:

```bash
mvn -pl rpg exec:java
```

From `rpg/`:

```bash
mvn exec:java
```

## Run OpenGL Mode
From the repo root:

```bash
mvn -pl rpg exec:exec@gui
```

From `rpg/`:

```bash
mvn exec:exec@gui
```

Pass world options to GUI mode with `rpg.gui.args`:

```bash
mvn -pl rpg exec:exec@gui -Drpg.gui.args="--world procedural --preset huge --seed 42"
mvn -pl rpg exec:exec@gui -Drpg.gui.args="--world handmade --map worlds/handmade-town-dungeon.txt"
```

OpenGL controls:
- `w/a/s/d` or arrows: queue movement turns
- `space`: queue attack
- `p`: drink one potion
- `.`: queue wait
- drag left mouse: pan camera
- scroll: zoom
- `f`: toggle follow camera
- `-` / `=` / `0`: turn processing speed

The default GUI renderer is `RpgAsciiWorldRenderer`, which uses ASCII glyphs and includes:
- a protected event-log panel (world tiles/entities are not rendered under it)
- mouse-hover tile inspection in the HUD (terrain, landmark, loot, danger, and entity details)

## Gameplay Systems
- Level-up progression:
  - player gains XP from monster kills
  - level-ups increase max HP and periodically improve damage/cooldown
- Inventory:
  - gold + stackable items (`Potion`, `Herb`, `Fang`, `Bone`)
  - loot pickups and monster drops feed inventory
  - potion use in text mode (`p`) and OpenGL mode (`P` key)
- Monster archetypes:
  - data-driven archetypes (`goblin`, `wolf`, `skeleton`, `ogre`)
  - easy extension by adding a new archetype in `MonsterArchetype`
- Friendly NPCs:
  - procedural town NPC spawns
  - hand-authored NPC symbols for custom worlds
  - roaming + adjacency greetings

Reusable abstraction points:
- archetype catalogs: `MonsterCatalog`, `NpcCatalog`
- combat relation rules: `CombatRelations`
- progression rules: `LevelingRules`
- entity spawning: `RpgEntityFactory`
- typed spawn plans: `WorldSpawnPlan` + `SpawnEntry` + `SpawnKind`

## Launch Options (Text + OpenGL)
Both entrypoints support the same options:
- `--world procedural|handmade`
- `--map <classpath-resource>` (for handmade worlds)
- `--size <width>x<height>`
- `--width <n> --height <n>`
- `--enemies <n>`
- `--obstacles <n>`
- `--loot <n>`
- `--towns <n> --dungeons <n>` (procedural worlds)
- `--seed <n>`
- `--preset large|huge`
- `--help`

Examples:

```bash
# Huge procedural world
mvn -pl rpg exec:java -Dexec.args="--world procedural --preset huge --seed 42"

# Hand-made world from resources
mvn -pl rpg exec:java -Dexec.args="--world handmade --map worlds/handmade-town-dungeon.txt"
```

## Handmade World File Format
Maps are loaded from classpath resources (for example `src/main/resources/worlds/*.txt`).

Characters:
- `#` wall
- `P` or `@` player spawn
- monster spawns:
  - `E`/`g`/`G` goblin
  - `W` wolf
  - `S` skeleton
  - `O` ogre
- friendly NPC spawns:
  - `N` villager
  - `M` merchant
  - `H` guard
- `$` loot pile
- `1..9` loot amount
- `T` town landmark
- `D` dungeon landmark
- space or other chars are treated as open cells
