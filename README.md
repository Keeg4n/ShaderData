# Shader Data

A small client-side mod for Minecraft 1.7.10 that gives shader packs what they cannot see on their own: the dimension, the biome, achievements, the state of the player.

The pack itself lists the values it needs in `shaders/data.txt`. A new effect is a change in the pack, the mod stays the same.

[Описание на русском](docs/README.ru.md)

## Features

- **Client only.** The server does not need it.
- **Read only.** It changes nothing in the game and sends nothing to the server.
- **Idle by default.** Without `data.txt` in the pack, or without ShadersModCore, it does nothing.
- **Not a radar.** Mobs and blocks around the player are not available, only bosses within 64 blocks and the block the player stands on or in.

## Requirements

- Minecraft 1.7.10, Forge 10.13.4.1614, Java 8
- ShadersModCore 2.3.31
- Thaumcraft 4.2.3.5 is optional, it adds the `warp` and `research` sources
- Baubles 1.0.1.10 is optional, it adds the `bauble` source

Put the jar into the `mods` folder.

## Using it in a pack

One line of `shaders/data.txt` is one value: `name = source arguments | modifier`. Text after `#` is a comment.

```
rsSnow      = biome Snowy Forest, Twilight Glacier | smooth 3
rsLichDone  = achievement TwilightForest18 | smooth 5
rsNagaFlash = achievement TwilightForest17 | since
```

In the shader every value is a float:

```glsl
uniform float rsSnow;
```

Without the mod the value is 0, so a pack can work both ways.

| Modifier | Meaning |
|---|---|
| `smooth N` | moves to the new value in about N seconds |
| `since` | seconds since the last change, 9999 before the first one |

A complete small pack is in [examples/debug-strip](examples/debug-strip): it draws 16 values as a grey strip.

## Sources

| Source | Value |
|---|---|
| `present` | 1 when the mod is installed |
| `mod Botania` | 1 when a mod with this id is installed |
| `dimension 7, 132` | 1 in these dimensions; the dimension id without arguments |
| `biome Name, Name` | share of these biomes within 16 blocks, 0..1 |
| `biomeType SNOWY` | the same by Forge biome type |
| `temperature`, `rainfall` | of the biome |
| `time` | time of day, 0..1 |
| `sun.x`, `sun.y` | direction to the sun in world space, z is always 0 |
| `moonPhase` | 0..7 |
| `rain`, `thunder` | strength, 0..1 |
| `light.sky`, `light.block` | light at the player, 0..1 |
| `health`, `food`, `air`, `armor` | share of the full bar |
| `level`, `height` | experience level, Y coordinate |
| `hurt` | 1 right after a hit, then down to 0 |
| `absorption` | extra hearts, 1 is ten hearts |
| `riding`, `burning`, `underwater`, `sneaking`, `sprinting`, `flying` | 0 or 1 |
| `effect potion.poison, 20` | level of the effect, 0 without it |
| `effect.time potion.poison, 20` | seconds of the effect left |
| `held minecraft:diamond` | 1 when the item is in the hand |
| `wearing mod:item, ...` | number of listed items in the armor slots |
| `bauble mod:item, ...` | number of listed items in the bauble slots |
| `standing mod:block, ...` | 1 when the player stands on the block |
| `inside mod:block, ...` | 1 when the feet are in the block |
| `achievement id, id` | share of the listed achievements that are unlocked |
| `stat id` | value of a statistic |
| `boss.near`, `boss.health` | closeness and health of the nearest boss, optionally by entity id: `boss.near TwilightForest.Naga` |
| `boss.data N id, ...` | synchronized number N of the boss: phases and timers |
| `warp`, `warp.temporary` | Thaumcraft warp |
| `research KEY, ...` | share of completed Thaumcraft research |
| `field package.Class:field.field` | a number or a flag any mod keeps in a static field |
| `player.data id:field.field` | the same from the data a mod attached to the player |

`field` and `player.data` read values that have no source of their own, so a new idea does not need a new version of the mod.

Many mods do not mark their bosses as bosses. Such a boss is found only by its id and only if it has at least 100 health (Knight Phantoms are the exception) and is not behind a wall, so ordinary mobs stay invisible.

## Recipes

```
# Botania: the Gaia Guardian
rsGaia       = boss.near Botania.botania:doppleganger | smooth 2
rsGaiaHealth = boss.health Botania.botania:doppleganger
rsGaiaShield = boss.data 20 Botania.botania:doppleganger   # ticks of invulnerability left
rsGaiaHard   = boss.data 27 Botania.botania:doppleganger   # 1 in the hard mode
rsTiara      = bauble Botania:flightTiara

# Thaumcraft
rsFluxTaint  = effect potion.fluxtaint
rsDeathGaze  = effect potion.deathgaze
rsSunScorned = effect potion.sunscorned
rsWarpFog    = field thaumcraft.client.lib.RenderEventHandler:fogDuration
rsWarpPulse  = field thaumcraft.client.lib.ClientTickEventsFML:warpVignette

# Golden apple: fades out in the last 5 seconds with clamp(rsFireTime / 5.0, 0.0, 1.0)
rsFireTime   = effect.time potion.fireResistance
rsRegen      = effect potion.regeneration
rsAbsorption = absorption

# DivineRPG
rsArcana     = field net.divinerpg.client.ArcanaRenderer:value   # 0..200
rsKarot      = boss.near divinerpg.Karot
```

## Fair play

- A pack gets numbers and can only draw with them. It cannot press keys, send packets, change the game or write files.
- The mod adds no packets and changes no game data.
- Only data the client already has is used.
- `field` and `player.data` read fields of mods and never call their methods. Classes of Minecraft, Forge and Java, worlds, entities and tiles are closed, so a pack cannot reach players, mobs, ores or chests through them.

## Commands

- `/shaderdata` - dimension, biome, held item, the nearest marked boss and all values the pack gets now
- `/shaderdata achievements` - ids of all achievements

A wrong line in `data.txt` is skipped, the reason is in the log.

## Building

Put `Thaumcraft-1.7.10-4.2.3.5.jar` and `Baubles-1.7.10-1.0.1.10.jar` into `libs` (they are needed only to compile and are not included), then:

```
./gradlew build
```

The jar appears in `build/libs`.
