# Installation

## What you need

| Component | Version | Required for |
| --- | --- | --- |
| Minecraft Java server | 26.3 | everything |
| Java | 25 or newer | everything |
| Fabric Loader | 0.20.1 or newer | everything |
| Fabric API | 0.166.2+26.3 or a newer 26.3 build | everything |
| Geyser (Fabric) | a build that supports your players' Bedrock version | Bedrock players |
| Floodgate (Fabric) | matching Geyser | Bedrock players without a Java account |
| Hydraulic (Fabric) | a build for 26.3 | Bedrock players seeing the Nexus Track block |

The exact versions the mod is built against are in `gradle.properties`.

## Steps

1. Create a Minecraft 26.3 server with Fabric Loader and run it with Java 25.
2. Put these in the server's `mods` folder: Fabric API, the Nexus jar (see [Development](DEVELOPMENT.md) for where to get it), and for Bedrock support Geyser, Floodgate and Hydraulic.
3. Start the server. In the log you should see lines like `Nexus Server initializing...`, `Nexus commands registered` and `Nexus Server loaded successfully!`.
4. Make yourself an operator from the server console: `op <name>`. Bedrock players have a prefix (usually a dot) on their name, so use the exact name.
5. Set up the whitelist if you want one (vanilla `whitelist` commands for Java players, Floodgate's `fwhitelist add <name>` for Bedrock players). The mod no longer has its own whitelist.

## Java players

The mod adds a real block, so **every Java player must install the Nexus mod** (and Fabric API) to join. A vanilla client cannot join.

## Bedrock players

See [Bedrock, Geyser and Hydraulic](BEDROCK_AND_GEYSER.md).

## First-start checks

- `config/nexus/` is created when the server first saves (after 5 minutes or on shutdown).
- Join and confirm you were given a Nexus Phone item (a renamed clock). Right-click it.
- As an operator, run `/track` to confirm the admin commands are available.

## Updating

Stop the server, replace the Nexus jar, start again. Data in `config/nexus/` is kept. If a new version changes block states (for example the track block), blocks placed by an older version may need to be replaced.

## Removing the mod

Remove the jar. Any Nexus Track blocks placed in the world will disappear or be replaced by air, because the block no longer exists. Back up the world first.
