# Development

## Building

Requirements: Java 25 or newer and Gradle 9.6.0. The Gradle wrapper files are not committed, so use an installed Gradle or open the folder as a Gradle project in IntelliJ IDEA.

```bash
gradle build --no-daemon
```

The jar is written to `build/libs/nexus-server-<version>.jar`. Versions come from `gradle.properties`:

| Property | Meaning |
| --- | --- |
| `minecraft_version` | Minecraft version (26.3) |
| `loader_version` | Fabric Loader |
| `fabric_api_version` | Fabric API |
| `geyser_api_version` | Geyser API (compile-only) |
| `mod_version` | Nexus version |

The build uses Loom (`net.fabricmc.fabric-loom`, 1.17-SNAPSHOT). Minecraft 26.x is unobfuscated, so there are no mappings and dependencies use `implementation`.

## Continuous integration

`.github/workflows/build.yml` runs on changes to `src/**`, `build.gradle`, `gradle.properties`, `settings.gradle` and `gradle/**`, and manually from the Actions tab. It installs Java 25 and Gradle 9.6.0, runs the build, uploads the jar as the `nexus-server-jar` artifact and commits `BUILD_LOG.txt` (the exit code and last 200 lines of output) back to `main`.

To check a change: push it, wait about two minutes, and read `BUILD_LOG.txt`. A successful build proves compilation only.

## Minecraft 26.3 notes

Things that differ from older versions and tripped up this project:

- Mojang names; `Identifier.fromNamespaceAndPath`; `EntityTypes` and `EntityTypes.X.create(level, EntitySpawnReason.X)`; `entity.snapTo(x, y, z, yaw, pitch)`.
- Commands use Brigadier's `StringArgumentType` and `DoubleArgumentType` on 26.3 (`net.minecraft.commands.arguments.StringArgument` is a 26.4 change). `EntityArgument.player()` gives auto-complete and `@s`.
- Blocks and items need `ResourceKey` ids set with `.setId(key)` on their properties, and items need an item definition in `assets/<ns>/items/`.
- `ClickEvent.RunCommand` and `SuggestCommand` take the command without a leading slash.
- `ServerPlayer.drop(...)` takes extra arguments; use `new ItemEntity(...)` with `level.addFreshEntity(...)`.
- `Entity` has no `getTags()` or `setInvulnerable()` in this version; the test train tracks its armor stands by UUID. Not every `Items` constant exists (`WHITE_CONCRETE` did not).
- Model element rotation allows only 22.5-degree steps up to 45 degrees.

## Repository conventions

- Prefer small focused changes; keep this documentation and the README in step with behaviour.
- Never commit secrets or private configuration.
- Do not describe a feature as working unless it has been seen working; use the wording in [Testing](TESTING.md): "compiles" versus "seen working".
- The repository tooling used so far can send text only, so no PNG or jar files; the track models reference vanilla textures.

## Reporting bugs

Include Minecraft, Java, Fabric Loader, Fabric API and Nexus versions, the relevant server log, reproduction steps, and whether Geyser, Floodgate and Hydraulic are installed.
