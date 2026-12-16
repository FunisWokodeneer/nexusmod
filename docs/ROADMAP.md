# Roadmap

Stages in rough order. Each stage is built, compiled in CI, then tested in-game before the next relies on it.

## Stage 0: verify what exists (next)

Run [the testing checklist](TESTING.md) on a live server. Fix what breaks: phone icons, rail angle mapping, curve laying, test train height and smoothness, earning, saving.

## Stage 1: jobs and market

- Pick a job on the phone. Starter jobs pay from the capped daily allowance (the current mining, farming and monster payouts become these).
- Market stalls (chest plus price sign), player-to-player trading, businesses that players can create.
- Phone apps for the market and for jobs.

## Stage 2: stations, lines and timetables

- Stations and lines on the track network (admin first, private lines later).
- Timetables, automatic departures, gaps between trains, stops of about 15 seconds.
- Fares by stations passed and station busyness, shown before boarding.

## Stage 3: seats and car models

- Invisible rider seats, `/train exit`, accident handling (seat recovery, disconnect handling).
- Custom train-car item models on the armor-stand heads, tested on Bedrock through Hydraulic.

## Stage 4: government

- Appointed leader and officials, a treasury funded by public fares and fees, government jobs paid from it, a spending log and limits. Elections later.
- Private lines and stations with owner-controlled access.

## Stage 5: signs

- `[station]`, `[board]`, `[open]` (neon-style), `[business]`, `[bank]` sign tags. Remove the unused `/sign` and `/light` code.

## Later ideas

- Real progression, playstyles, community goals and events (currently placeholders).
- Cargo trains and deliveries on the new track system.
- Tracks in other dimensions, junctions, slopes with matching track shapes.
- Automated tests.

## Housekeeping

- Remove or rewrite the unused classes listed in [Architecture](ARCHITECTURE.md).
- Commit the Gradle wrapper so local builds need no separate Gradle install.
