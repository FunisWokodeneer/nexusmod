# Trains

## What exists today

### Test train (new system)

`/track testtrain <id>` (admin) runs a 3-car train back and forth along a track connection, so smoothness can be judged. Each car is an invisible armor stand wearing a block (iron block for the front car, diamond blocks behind). It is a test, not a transport system: nobody can ride it.

How it moves (the rules real trains will follow):

1. A train keeps one number: how far along the curve it is, in blocks. Every tick that number grows by speed divided by 20, and position and facing come from the curve (`TrackPath`). It never hops between points.
2. Speed changes gradually: acceleration of 2 blocks per second squared up to 6 blocks per second, and it brakes early enough to roll to a gentle stop at the end.
3. Cars behind use a smaller distance (2.6 blocks apart), so every car follows the same curve and the train turns as a whole. Past either end of the curve the path continues in a straight line so back cars sit properly.
4. Positions update every tick.
5. The stands cannot be punched or looted; they are removed when the server stops.

Unverified: how smooth this looks on Java and especially on Bedrock (Geyser's translation of moving entities), and whether the armor-stand height offset (`Y_OFFSET = -1.45`) puts the block on the rails.

### Older train simulation (not connected)

The `com.nexus.server.trains` package (passenger, cargo, metro, high-speed and government supply types, stations, tracks, routes, deliveries, derailment) is an earlier in-memory simulation. It has no world visuals, is not saved, and does not use the new track system. `/nexus train spawn|list|info|ride` operate on it, and `ride` only adds your name to a list.

## Planned design

These are agreed design plans, not implemented features.

### Lines, stations and timetables

- Stations and lines are created by admins first, with private lines and stations for players later (a fee to the treasury, a limit per player, and an owner-controlled access list).
- Lines run on timetables (for example every 5 minutes), looping or back and forth; trains start automatically.
- At each station a train stops for about 15 seconds with a countdown, and trains on one line keep a gap so they never pile up.
- Riders sit in an invisible seat that moves with the car; the plan is an invisible boat or minecart as the seat.

### Fares

- Fare = base + a price per **station passed**, multiplied by a **busyness factor** (roughly 0.8x to 1.5x) based on how many people recently boarded compared with normal, like Japan's pricing. The exact price is shown before boarding.
- Riders tap in and out; the final fare is charged at the exit.
- **Public lines:** fares go to the government treasury and never to players.
- **Private lines:** fares go to the owner.

### Accidents

- Leaving the seat between stations puts you back in it; `/train exit` leaves immediately and charges only the distance so far.
- A disconnect or kick charges the distance covered and puts you at the last station you passed.

### Signs

Sign tags are planned: `[station]` (opens the station menu), `[board]` (a self-updating departure board), plus `[open]`, `[business]` and `[bank]` for the economy. `/sign` and `/light` are to be removed.

### Car appearance

Armor stands are a stopgap. The plan is a custom item model (a train car built from boxes) on each stand's head, which Java would show and Bedrock might show through Hydraulic. The Hydraulic build used does not convert custom entity models, so true custom train entities are not available.

### Not planned

- The Create mod itself: its trains and contraptions are entities and client rendering that Geyser and Hydraulic cannot show to Bedrock.
- Anything based on display entities, which Bedrock cannot see.
