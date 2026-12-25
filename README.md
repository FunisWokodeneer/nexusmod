# Nexus Server

Nexus Server is an actively developed, server-focused Fabric mod for Minecraft. It adds social, roleplay, economy, phone, emergency-service and public-transport systems intended to make a shared multiplayer world feel more like a connected community.

It is designed for **Java Edition servers** and includes integration with **Geyser** so Bedrock players can join, use the same menus as Java players, and see the custom track block through **Hydraulic**.

> **Status: in development.** The project compiles on every change (see GitHub Actions), but most features have **not yet been tested on a live server**. See [Verification status](#verification-status) for exactly what has and has not been checked.

## Documentation

Full guides are in [`docs/`](docs/README.md):

| Guide | For |
| --- | --- |
| [Player guide](docs/PLAYER_GUIDE.md) | Using the phone, texting, calling, 911, money |
| [Commands](docs/COMMANDS.md) | Phone, economy and track commands |
| [Installation](docs/INSTALLATION.md) | Setting up the server and mods |
| [Bedrock, Geyser and Hydraulic](docs/BEDROCK_AND_GEYSER.md) | Letting Bedrock players join |
| [Admin guide](docs/ADMIN_GUIDE.md) | Operator tasks, data files, backups |
| [Phone](docs/PHONE.md), [Economy](docs/ECONOMY.md), [Government](docs/GOVERNMENT.md), [Signs](docs/SIGNS.md), [Tracks](docs/TRACKS.md), [Trains](docs/TRAINS.md) | How each system works |
| [Testing checklist](docs/TESTING.md) | What to verify in-game |
| [Troubleshooting](docs/TROUBLESHOOTING.md) | Common problems |
| [Architecture](docs/ARCHITECTURE.md), [Development](docs/DEVELOPMENT.md), [Roadmap](docs/ROADMAP.md) | Developers |

See also the [Changelog](CHANGELOG.md).

## Compatibility

The `main` branch is configured for:

| Component | Version |
| --- | --- |
| Minecraft (Java) | 26.3 |
| Java | 25 or newer |
| Fabric Loader | 0.20.1 or newer |
| Fabric API | 0.166.2+26.3 or a newer 26.3 build |
| Nexus Server | 1.2.0 |

Optional, for Bedrock players:

| Component | Notes |
| --- | --- |
| Geyser (Fabric) | Required for Bedrock access. Use a build that supports your players' Bedrock version. |
| Floodgate (Fabric) | Lets Bedrock players join without a Java account. |
| Hydraulic (Fabric) | Converts the Nexus Track block model into a Bedrock resource pack. Bedrock players must accept the pack. |

These versions come from `gradle.properties` and `fabric.mod.json`. Check the repository before using instructions from older releases.

**Java players must install the Nexus mod to join**, because it adds a real custom block (`nexus:track`).

## Features

Some parts are working systems and some are prototypes or placeholders. Where it matters, each item says which.

### Universal interface

The phone and government screens are vanilla **dialog** pop-ups with buttons, text fields and player pickers. Java shows them natively and Geyser shows them to Bedrock players as forms. If a screen cannot be built, the older chat menu or Bedrock form is used. Not yet tested in-game.

### In-game phone

- **Nexus Phone item:** a renamed clock. New players receive one when they first join; `/phone get` gives another. Right-click to open it.
- **Apps:** Phone (calls), Messages, Contacts, Banking, GPS, Trains, Business, Government and 911.
- **Texting:** one conversation per person with times, unread counts and Read/Delivered/Sent status; texts to offline players are saved.
- **Calling:** ring for 30 seconds, answer or decline, talk from the Phone screen or with `/c <message>`, then hang up.
- **911:** report an emergency; registered officers (or admins, if no officer is online) are alerted. When an officer accepts, a phone line opens to the caller.
- **Banking:** shows your balance and sends money to online players (same wallet as `/economy`).
- **GPS:** turn-by-turn arrows with distance and estimated time, saved places, locations sent by text and opt-in live location sharing. Directions are a straight line and do not route around terrain.
- The Trains app lists active trains from the older train simulation (see below). The Business app lists owned businesses; nothing can create businesses yet.

### Economy

- Player balances, `/economy pay` between online players, and admin-only `/economy give`. Balances are saved.
- **Earning (stopgap):** mining ores and stone, harvesting fully grown crops and killing hostile mobs pay small amounts, with a **daily cap of $150 per player** (resets at midnight Pacific time). Creative mode earns nothing. This is a placeholder and is planned to become a proper **jobs and market** system.
- **Planned:** jobs chosen on the phone, market stalls with price signs, player-to-player trading, and business jobs paid by owners.

### Government

An operator appoints a leader, who appoints officials. The treasury pays government jobs and logged payments with a reason; officials have a daily limit and nobody can pay themselves. It has a Government app on the phone; there is no election system yet. See [Government](docs/GOVERNMENT.md).

### Sign tags

Write `[open]`, `[business]` or `[bank]` on a sign's first line and right-click it with honeycomb. Open signs switch between glowing OPEN and CLOSED, business signs show who to pay, and bank signs (admin set up) open Banking. A `[business]` sign does not yet create a business in the phone's Business app. See [Signs](docs/SIGNS.md).

### Tracks (Create-style nodes with smooth curves)

- **Nexus Track block:** a rail-style block (gravel bed, wooden ties, iron rails) with 8 rail angles in 22.5-degree steps. Place straight pieces; the other angles are laid along curves.
- **Linking:** hold a Nexus Track, **sneak** and right-click one end of a placed straight track, then an end of another. The mod computes a smooth curve that leaves each end straight, checks it (max length 96 blocks, minimum turn radius 4, max slope 0.5) and **lays track blocks along it**. Breaking any block of a connection removes the whole connection. Admin only for now; Overworld only.
- **Smooth train path:** each connection also provides a path measured by distance, so a train can move by "how far along" it is instead of jumping between points.
- **Test train:** `/track testtrain <id>` shuttles a 3-car train (armor stands wearing blocks) along a connection to judge smoothness.
- **Planned:** stations, lines and timetables, fares by stations passed and station busyness, public lines (fares go to the government treasury) and private lines and stations, `[station]` and `[board]` sign tags, rider seats, and custom train-car models.

### Older train simulation

The `trains` package (passenger, cargo, metro and high-speed types, stations, lines, scheduling) is an earlier in-memory simulation. It is **not connected to the new track system**, has no visible trains in the world, and is not saved. `/nexus train spawn` (admin) only works for the types `metro`, `high_speed_passenger`, `regular_cargo`, `high_speed_cargo` and `government_supply`.

### Community and progression

Player progression, playstyles, community goals and events exist in the code but are mostly **placeholders** (for example, nothing awards XP or lets you pick a playstyle yet).

## Geyser / Bedrock support

1. Install Geyser (Fabric) and Floodgate (Fabric) on the server, plus Hydraulic if Bedrock players should see the track block.
2. Geyser must listen on a port that your host actually forwards. Check Geyser's `config/Geyser-Fabric/config.yml` for the port and use that port when adding the server in the Bedrock client. Recent Geyser builds use NetherNet; see Geyser's own documentation for port requirements.
3. Bedrock players accept the resource pack generated by Hydraulic when they join.
4. Floodgate adds a prefix (usually a dot) to Bedrock names; use the exact name in commands such as `op` and `/give`.

Nexus checks for Geyser at runtime. Without Geyser, everything on the Java side still works. `src/main/resources/geyser-config.yml` is an old configuration template; review it before use. More detail: [Bedrock, Geyser and Hydraulic](docs/BEDROCK_AND_GEYSER.md).

## Installation

1. Set up a Minecraft 26.3 server with Fabric Loader 0.20.1 or newer, running Java 25 or newer.
2. Install the matching Fabric API in `mods`.
3. Download `nexus-server-<version>.jar` (see [Build from source](#build-from-source)) and put it in `mods`.
4. For Bedrock players, add Geyser (Fabric), Floodgate (Fabric) and Hydraulic to `mods`.
5. Start the server and check the log for the Nexus startup lines.
6. Give yourself operator status from the console (`op <name>`) to use admin commands.

## Build from source

Requirements: Java 25 or newer, and Gradle 9.6.0 (the Gradle wrapper files are not committed). Opening the folder in IntelliJ IDEA as a Gradle project also works.

```bash
gradle build --no-daemon
```

The jar is written to `build/libs/`. GitHub Actions builds the project on changes to source or build files, uploads the jar as the `nexus-server-jar` artifact, and records the build result in `BUILD_LOG.txt`. See [Development](docs/DEVELOPMENT.md).

## Commands

Admin means server operator. Name arguments auto-complete. See also [docs/COMMANDS.md](docs/COMMANDS.md).

| Command | Who | Purpose |
| --- | --- | --- |
| `/phone`, `/phone get`, `/phone app <id>`, `/phone share <player>`, `/phone collect` | all | Open the phone, get one, open an app, share your location, collect business earnings |
| `/text <player> <message>`, `/reply <message>`, `/messages [player]` | all | Texting |
| `/gps`, `/gps to\|place\|coords\|save\|forget\|live\|unshare\|stop` | all | Navigation and location sharing |
| `/call <player>`, `/answer`, `/hangup`, `/c <message>` | all | Calling |
| `/911`, `/911 call <type> [description]` | all | Report an emergency |
| `/911 pending`, `accept <id>`, `resolve <id>` | officers, admins | Handle emergency calls |
| `/911 officer add\|remove <player>` | admin | Choose 911 officers |
| `/economy balance`, `pay <player> <amount>` | all | Check money, pay an online player |
| `/economy give <player> <amount>` | admin | Create money |
| `/earnings` | all | Today's earnings against the daily cap |
| `/gov`, `/gov donate`, `/gov jobs`, `/gov job take\|done` | all | Government info and jobs |
| `/gov pay`, `/gov job post\|approve\|cancel` | leader, officials | Spend the treasury |
| `/gov leader`, `official`, `limit`, `log` | admin (leader for official and limit) | Run the government |
| `/nexus info`, `stats`, `progress`, `playstyle`, `events`, `goals`, `crossplatform` | all | Information (some are placeholders) |
| `/nexus train list`, `info <uuid>`, `ride <uuid>` | all | Older train simulation |
| `/nexus train spawn <type>` | admin | Spawn a simulated train |
| `/track list`, `show`, `remove <id>`, `restamp <id>` | admin | Manage track connections |
| `/track testpieces`, `flip` | admin | Check the 8 rail angles; mirror them if curves turn the wrong way |
| `/track testtrain <id>`, `stoptrains` | admin | Run or remove the test train |

## Data and saving

Files are written to `config/nexus/` on the server:

| File | Contents |
| --- | --- |
| `economy.json` | Player balances |
| `earnings.json` | Daily earnings per player |
| `phone.json` | Contacts (names), texts, saved GPS places, 911 officers |
| `tracks.json` | Track connections, laid blocks, diagonal-mirror flag |
| `signs.json` | Activated sign tags and their owners (saved on every change) |
| `government.json` | Leader, officials, treasury, jobs and log (saved on every change) |

Other data is saved every 5 minutes and when the server stops. Trains, businesses, progression and playstyles are **not** saved. Test trains are removed on shutdown; if the server crashes while one is running, its armor stands stay behind (`/kill @e[type=armor_stand]` removes them if you have no real ones nearby).

## Verification status

| Item | Compiles | Seen working on a live server |
| --- | --- | --- |
| Server starts with Nexus, Fabric API, Geyser, Floodgate and Hydraulic | Yes | Yes (server log) |
| Hydraulic converts the Nexus mod's resources | Yes | Yes (server log); how it looks on Bedrock is unchecked |
| Phone, texting, calling, 911, banking, GPS | Yes | Not yet |
| Dialog screens on Java and Bedrock | Yes | Not yet |
| Track block, 8 angles, curve laying | Yes | Not yet |
| Test train smoothness and block height | Yes | Not yet |
| Earning system and daily cap | Yes | Not yet |
| Sign tags | Yes | Not yet |
| Government commands | Yes | Not yet |
| Saving and loading of data files | Yes | Not yet |

A successful build confirms compilation and packaging, not that every in-game feature behaves correctly. There are no automated tests yet. A step-by-step checklist is in [docs/TESTING.md](docs/TESTING.md).

## Known limitations

- Tracks work in the Overworld only, and linking is admin only.
- Laid track blocks on slopes rise in whole-block steps; the train path itself is smooth.
- Neighbouring angled track pieces overlap slightly at their edges and may flicker.
- Money is shown in whole dollars, so cents earned are invisible until they add up.
- Activated signs cannot be broken by other players, but can be lost if their supporting block is removed.
- The older train simulation, community goals, events, playstyles and progression are placeholders.
- Java players need the mod installed; Bedrock players need Hydraulic and its pack to see the track block.

## Roadmap

1. Verify the existing features on a live server and fix what breaks.
2. Stations, lines, timetables and distance-and-busyness fares on the new track system, with admin and private lines.
3. Jobs and a market (stalls, trading), replacing the stopgap earning system.
4. Government elections.
5. Station and board sign tags, and train-car models with rider seats.

Details in [docs/ROADMAP.md](docs/ROADMAP.md).

## Contributing and reporting problems

Before changing code, inspect the current implementation and build results, keep this README and `docs/` aligned with actual behaviour, build after every change, and do not call a feature complete without verification.

When reporting a bug, include the Minecraft, Java, Fabric Loader, Fabric API and Nexus versions, relevant server-log excerpts, steps to reproduce, and whether Geyser, Floodgate and Hydraulic are installed.

## License

Nexus Server is distributed under the MIT License. See [LICENSE](LICENSE).
