# Stations and lines

Trains that run by themselves on the Nexus tracks. Compiles, but not yet tested in-game.

## Setup (operators)

Use the Trains app on the phone, or these commands. Names are one word.

1. Link your tracks (see [Tracks](TRACKS.md)). To continue past a block, link its other end.
2. Stand on the track block at the end of a connection: `/station add <name>`.
3. `/line create <name>`
4. `/line addstop <line> <station>`, in travel order.

With two or more stops, a three-car train starts running: 15 seconds at each stop, then back again at the end of the line. Nearby players see the station and next stop.

Also: `/station list`, `/station remove <name>`, `/line list`, `/line remove <name>`.

## Not built yet

Boarding and riding, fares and tap in/out, private lines, more than one train per line, `[station]` and `[board]` signs, and train-car models.

Data is saved to `config/nexus/transit.json`.
