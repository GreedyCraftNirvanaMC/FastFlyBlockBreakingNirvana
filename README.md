# FastFlyBlockBreakingNirvana

A NeoForge port of [FastFlyBlockBreaking](https://github.com/Niko-sk2x/FastFlyBlockBreaking) for Minecraft 1.21.1. Players who can fly or are currently flying mine at their normal grounded speed while airborne. This mod grants no flight abilities.

## Installation

Use Java 21 and NeoForge 21.1.268 or a compatible later 21.1 build. Place the release JAR in the `mods` directory. In multiplayer, use the same mod and setting on the client and server so that both sides calculate the same mining progress.

The mod ID is `fastflyblockbreakingnirvana`. It adds no saved world data, blocks or items. Existing worlds need no conversion.

## Configuration

The port reads the original `config/fastflyblockbreaking.properties` on startup. A new installation creates the file with the following default.

```properties
alwaysFastBreaking=false
```

* `false` keeps the usual airborne penalty for players without flight. Vanilla flight permission, active flight and a positive `neoforge:creative_flight` attribute each bypass the penalty.
* `true` bypasses the airborne penalty for everyone, including players jumping or falling without flight.

Restart after editing. Both settings preserve tool speed, underwater mining, Haste, Mining Fatigue and changes made by NeoForge break speed listeners. The port leaves existing files intact, including comments and unrelated properties.

## Development

Use the included Gradle wrapper and JDK 21.

```powershell
.\gradlew.bat build
.\gradlew.bat runGameTestServer
.\gradlew.bat runClient
```

The release JAR appears in `build/libs/`. The GameTests run with the default configuration in `build/gametest/`, separate from the development client in `run/`. Test classes and the empty test structure are excluded from the JAR.

On NeoForge 21.1.268, `Player.getDestroySpeed` delegates to `Player.getDigSpeed`. The mixin modifies only the result of the ground check inside the latter method. This keeps the player’s actual ground state intact and lets `PlayerEvent.BreakSpeed` receive the corrected speed before other listeners run. MixinExtras is included with NeoForge.

## Credits and license

Based on [Niko Skrzypczak’s Minecraft 1.21.1 source](https://github.com/Niko-sk2x/FastFlyBlockBreaking/tree/46d7d09808ce1691b8eb0ae3ff6b789367cf5397/versions/fabric/1.20.x-1.21.x). Port by GreedyCraftNirvanaMC.

The mod uses the [MIT license](LICENSE). The [NeoForged MDK license](TEMPLATE_LICENSE.txt) covers the template files. Both notices are included in the release JAR.
