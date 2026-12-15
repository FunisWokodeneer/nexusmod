# Nexus Server

Nexus Server is an actively developed, server-focused Fabric mod for Minecraft. It adds social, roleplay, economy, phone, emergency-service, and public-transport systems intended to make a shared multiplayer world feel more like a connected community.

The mod is designed with Java Edition servers in mind and includes optional integration with Geyser for Bedrock players.

## Compatibility

The current `main` branch is configured for:

| Component | Version |
| --- | --- |
| Minecraft | 26.3 |
| Java | 25 or newer |
| Fabric Loader | 0.20.1 or newer |
| Fabric API | 0.166.2+26.3 |
| Nexus Server | 1.2.0 |

These versions come from the current Gradle and Fabric mod configuration. Check the repository before using instructions from older releases.

## Features

The codebase currently contains the following systems. Some parts are still prototypes or works in progress, so availability and completeness can vary.

### In-game phone

- A phone item and phone menu.
- Messages, replies, contacts, calls, answering, and hanging up.
- GPS-style display of player coordinates and compass direction, plus location sharing.
- Phone apps for banking, businesses, trains, and emergency services.
- Java players receive a clickable chat-based interface.
- When the required Geyser integration is available, Bedrock players can receive touch-friendly forms; the phone falls back to the chat interface if a Bedrock form cannot be opened.

### Economy and businesses

- Player balances and transfers between online players.
- Economy activity categories and player job profiles.
- Business ownership and collecting business earnings.
- Economy status and market information.
- Administrative money grants are permission-restricted.

### Trains and track networks

- Passenger and cargo train types, including metro and high-speed variants.
- Train lines, stations, tracks, scheduling, and passenger boarding.
- Commands to inspect active trains and ride passenger trains.
- Custom track block and related resources.

### Community and progression

- Player progression and experience information.
- Playstyle choices such as explorer, builder, fighter, and collector.
- Community event and shared-goal systems.

### Infrastructure and emergency services

- Emergency call dispatch, officer assignment, and call resolution.
- Infrastructure-related systems for signs and lighting are present in the codebase; some command actions are still placeholders.

## Geyser / Bedrock support

Geyser is optional. Nexus checks whether Geyser is available at runtime and uses its integration for Bedrock-specific phone forms when possible. Without Geyser, Java-side phone functionality remains available.

Install and configure a version of Geyser compatible with your server separately. Floodgate may also be useful depending on how your server handles Bedrock authentication. The repository includes `src/main/resources/geyser-config.yml` as a configuration template; review it for your actual server setup rather than copying it blindly.

## Installation

1. Set up a Minecraft 26.3 server with Fabric Loader 0.20.1 or newer.
2. Run the server with Java 25 or newer.
3. Install the matching Fabric API release (currently 0.166.2+26.3).
4. Place the Nexus Server JAR in the server's `mods` folder.
5. Start the server and review the server log for Nexus initialization messages.
6. If you want Bedrock access, install and configure Geyser separately.

Use versions compatible with one another. Do not assume a JAR built for this branch will work on a different Minecraft version.

## Build from source

The project uses Gradle and Fabric Loom.

Requirements:
- Java 25 or newer.
- Gradle 9.6.0 (the version currently used by the GitHub Actions build).

From the repository root, run:

```bash
gradle build --no-daemon
```

The built mod JAR is written to `build/libs/`.

GitHub Actions also has a build workflow that runs on relevant source/build-file changes and can be started manually. It uploads the generated JAR as a workflow artifact when one is produced and records build output in `BUILD_LOG.txt`.

## Useful commands

The in-game help messages provide the most current command guidance. The following commands are registered in the current source:

| Command | Purpose |
| --- | --- |
| `/nexus info` | Display mod information |
| `/nexus stats` | Display server progression statistics |
| `/nexus progress` | View your progression |
| `/nexus playstyle` | View your playstyle |
| `/nexus events` | View the events message |
| `/nexus goals` | View active community goals |
| `/nexus crossplatform` | Check Geyser availability |
| `/nexus train list` | List active trains |
| `/nexus train info <uuid>` | Inspect a train |
| `/nexus train ride <uuid>` | Board a passenger train |
| `/economy balance` | Check your balance |
| `/economy activities [category]` | View economy activities |
| `/economy profile` | View your job profile |
| `/economy market` | View economy status |
| `/economy pay <player> <amount>` | Transfer money to an online player |
| `/phone` | Open the in-game phone |
| `/text <player> <message>` | Send a message |
| `/call <player>` | Call an online player |
| `/911 call <type> [description]` | File an emergency call |

Additional train, phone, and emergency-service subcommands are available. Some administrative actions require operator permissions. Use each command's help output for syntax and permission details.

## Data and saves

The server currently loads, saves, and periodically autosaves economy data, phone data, and track-network data. Do not assume every system (including progression, playstyles, events, goals, or active trains) is persisted across restarts; verify the relevant implementation before relying on it.

## Development status

Nexus Server is under active development. Some systems are functional while others are incomplete, experimental, or represented by placeholder command responses. The repository's source code is the authoritative reference for what is implemented in a given commit.

There are currently no automated test sources in the Gradle test source set. A successful build confirms compilation and packaging, not that every in-game feature has been tested on a live server.

## Contributing and reporting problems

Before changing code:
1. Inspect the current implementation and relevant configuration.
2. Check the latest commits, open issues, pull requests, and build results.
3. Keep documentation aligned with actual behavior.
4. Build the project after code changes and report the exact result.
5. Do not describe a feature as complete unless the implementation and verification support that claim.

When reporting a bug, include the Minecraft, Java, Fabric Loader, Fabric API, and Nexus versions, relevant server-log excerpts, steps to reproduce, and whether Geyser is installed.

## License

Nexus Server is distributed under the MIT License. See [LICENSE](LICENSE).
