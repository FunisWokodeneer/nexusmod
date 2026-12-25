# Changelog

All notable changes to Nexus Server. Versions follow `gradle.properties`. "Compiles" means the GitHub build passed; most features have not yet been tested in-game (see `docs/TESTING.md`).

## 1.2.0 (current, in development)

### Added
- Nexus Phone item (a renamed clock) with apps: phone, messages, contacts, banking, GPS, trains, business, government and 911.
- Universal interface: the phone and government use the same vanilla dialog screens for Java and Bedrock, with the older chat menu and Bedrock forms as a fallback.
- Texting with offline delivery and saved inboxes; calling with ringing, answering, talking (`/c`) and missed-call texts.
- Messages as one conversation per person, with times, unread counts and Read/Delivered/Sent status.
- GPS navigation with turn-by-turn arrows, distance, estimated time, arrival alert, saved places, locations from texts and 15-minute live location sharing (straight-line directions).
- 911 emergency calls with officers (`/911 officer add|remove`), accept and resolve, and an automatic phone line to the caller.
- Nexus Track block (`nexus:track`) with 8 rail angles; sneak-click linking of two track ends into a smooth curve; laying of blocks along the curve; `/track` admin commands; `/track testtrain` smooth-motion test train.
- Earning from mining, crops and hostile mobs with a $150 daily cap per player, and `/earnings`.
- Name auto-complete and `@s` for `/economy pay` and `/economy give`; known-name suggestions for `/text`, `/call` and `/phone share`.
- Sign tags `[open]`, `[business]` and `[bank]`, activated with honeycomb (`docs/SIGNS.md`).
- Government with an appointed leader, officials, a treasury, paid jobs, daily spending limits and a log: `/gov` (`docs/GOVERNMENT.md`).
- Documentation under `docs/`.

### Changed
- Free-money and free-train commands are admin only: `/economy give`, `/nexus train spawn`, `/911 officer`, `/track`.
- Phone banking uses the same wallet as `/economy`.
- Geyser start-up message no longer claims a fixed port.

### Removed
- The mod's own whitelist (manage the whitelist on the server with vanilla and Floodgate commands).
- Loans and the separate bank account from the phone.

## 1.1.0

### Changed
- Ported to Minecraft 26.3 with Fabric Loader 0.20.1 and Fabric API for 26.3 (Java 25, Gradle 9.6.0, Loom 1.17), using Mojang's unobfuscated names. 26.3 is the newest Java version Geyser supported when this was decided.

### Fixed
- The mod now starts: removed a reference to a missing mixin file and made the server entrypoint a proper initializer.
- Commands were never registered; they are now.
- `/economy pay` took money from the sender without paying the receiver; it now transfers.
- A possible crash when government supply trains completed deliveries.

### Added
- Saving of balances to `config/nexus/economy.json`.
- GitHub Actions build that records its result in `BUILD_LOG.txt`.
- `/economy give` (admin).

## 1.0.0

The original mod for an earlier Minecraft version: economy, an in-memory train simulation, community-goal and playstyle placeholders and an in-mod whitelist.
