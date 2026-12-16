# Admin guide

"Admin" means a server operator (`op <name>` in the console). The admin-only commands are hidden from everyone else.

## Admin-only commands

| Command | What it does |
| --- | --- |
| `/economy give <player> <amount>` | Creates money for an online player |
| `/nexus train spawn <type>` | Spawns a simulated train (older system) |
| `/911 officer add <player>` / `remove <player>` | Choose who responds to 911 calls (the player must have joined once) |
| `/track ...` | List, show, remove, re-lay and test track connections |

Admins can also handle 911 calls even if they are not officers.

## Setting up 911 officers

1. Have the player join once so they appear in contacts.
2. Run `/911 officer add <name>` from the console or in-game.
3. They can now use `/911 pending`, `accept` and `resolve`.

Officers are saved in `phone.json`.

## Tracks (admin tasks)

See [Tracks](TRACKS.md) for the full workflow. In short:

1. Give yourself track blocks: `/give <your name> nexus:track 8`.
2. Place two straight pieces.
3. Hold a Nexus Track, sneak, and right-click an end of one, then an end of the other.
4. `/track show` previews the curve; `/track testtrain <id>` runs a test train; `/track remove <id>` undoes a connection and its blocks.

Before building a real line, run `/track testpieces` and check that the 8 angles turn clockwise like a clock hand. If they turn the other way, run `/track flip` once.

## Data files and backups

Everything is stored in `config/nexus/`:

| File | Contents | Safe to edit by hand? |
| --- | --- | --- |
| `economy.json` | UUID to balance | Yes, while the server is stopped |
| `earnings.json` | UUID to date and amount earned today | Yes, while stopped |
| `phone.json` | Names, texts, officers | Yes, while stopped |
| `tracks.json` | Connections, laid blocks, flip flag | Careful: laid blocks are tracked here |

Back up this folder together with the world. Data is written every 5 minutes and on shutdown, so a crash can lose up to 5 minutes. If a file cannot be read at startup, the mod logs an error and leaves the file untouched.

Not saved: simulated trains, businesses, progression, playstyles.

## Whitelist

The mod no longer manages a whitelist. Use vanilla `whitelist add|remove|list|on|off|reload` for Java players and Floodgate's `fwhitelist add <name>` for Bedrock players (the player must have joined Geyser at least once).

## Test trains and crashes

The test train uses invisible armor stands. They are removed when the server stops normally. After a crash they may remain; remove them with `/kill @e[type=armor_stand]` if there are no real armor stands nearby.

## Server pause

Some hosts pause an empty server. Texts and balances are saved normally; calls end when players disconnect.
