# Architecture

All code is in `src/main/java/com/nexus/server` (package `com.nexus.server`).

## Entrypoints

- `NexusServer` (main entrypoint): registers blocks first, then lifecycle events, player join and disconnect handlers, commands, event listeners and the per-tick work; autosaves every 6000 ticks (5 minutes).
- `NexusServerEntrypoint`: dedicated-server entrypoint with placeholder events.
- `NexusRegistry`: placeholder registry helpers.

## Packages

| Package | Purpose |
| --- | --- |
| `blocks` | `NexusBlocks`: the `nexus:track` block, item, creative-tab entry |
| `tracks` | Track ends, curves, network (saved), stamping blocks, linking tool, smooth path, test train |
| `phone` | Phone data, calls, service logic, Java and Bedrock screens, the phone item |
| `economy` | Balances and storage, earning, plus older unused job and business classes |
| `commands` | Brigadier command registration (`NexusCommands`, `PhoneCommands`, `TrackNetworkCommands`, `EarningCommands`) and handlers (`EconomyCommands`, `TrainCommands`) |
| `infrastructure` | `EmergencyServices` (open 911 calls, used by the phone); signs and lighting classes are unused |
| `trains` | Older in-memory train simulation (not connected to tracks) |
| `features`, `progression` | Placeholders: community goals, events, playstyles, progression |
| `geyser` | Optional Geyser detection and messages |
| `config`, `util` | Constants and message helpers |

## Resources (`src/main/resources`)

- `fabric.mod.json`: id `nexus`, depends on Fabric Loader, Minecraft ~26.3, Java 25, Fabric API; suggests Geyser and Floodgate.
- `assets/nexus/`: block states, models, item definition and language file for the track block.
- `data/nexus/loot_table/blocks/track.json`: the track block drops itself.
- Old files: `genesis.mixins.json` (not referenced) and `geyser-config.yml` (an old template).

## Data flow

- **Saving:** each store (`EconomyStorage`, `EarningService`, `PhoneData`, `TrackNetwork`) serialises with Gson to `config/nexus/*.json`, writing a temporary file and moving it into place so a crash cannot leave a half-written file. If a file cannot be read, the error is logged and the file is left untouched.
- **Ticking:** `END_SERVER_TICK` drives the older train simulation, `CallManager` (ringing and timeouts), the `/track show` sparkles, the test train and the autosave counter.
- **Threading:** Minecraft state is only touched on the server thread. Bedrock form results arrive on a network thread and are moved back with `server.execute(...)`.
- **Geyser:** only referenced from `BedrockPhoneUI`, which is loaded only after `PhoneUI` has confirmed `org.geysermc.geyser.api.GeyserApi` exists. Geyser's API is a `compileOnly` dependency.

## Permissions

Admin checks use `source.permissions().hasPermission(Permissions.COMMANDS_ADMIN)` (operator level). Admin commands also use `.requires(...)` so they are hidden from non-operators.

## Adding things

- **A command:** add it to one of the `*Commands` classes inside the `CommandRegistrationCallback`, and document it in `docs/COMMANDS.md`.
- **Saved data:** follow the `EconomyStorage` pattern (Gson, temp file, atomic move) and load in `SERVER_STARTING`, save on stop and in the autosave.
- **A block:** register it in `NexusBlocks.register()` and add `blockstates`, `models/block`, `items` and `lang` entries under `assets/nexus`. Prefer vanilla textures, because the repository tooling cannot add binary files.
