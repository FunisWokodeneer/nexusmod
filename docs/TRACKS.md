# Tracks

Tracks are built from the **Nexus Track** block (`nexus:track`) and the node-linking system, modelled loosely on Create's tracks: each track end is a node, two ends are linked, and the connection is a smooth curve.

> Status: compiles. Not yet seen working in-game. See [Testing](TESTING.md).

## The block

- A custom block, 3/16 of a block high: gravel bed, dark-oak ties and two iron rails. Textures are vanilla ones, so no custom images are needed.
- **Java players need the mod installed.** Bedrock players see it through Hydraulic's generated resource pack.
- The block has an `angle` property from 0 to 7, in steps of 22.5 degrees clockwise from north-south:

| angle | rails run | placed by |
| --- | --- | --- |
| 0 | north-south | players (when facing north or south) |
| 1 | 22.5 degrees | the track tool |
| 2 | like `/` | the track tool |
| 3 | 67.5 degrees | the track tool |
| 4 | east-west | players (when facing east or west) |
| 5 | 112.5 degrees | the track tool |
| 6 | like `\` | the track tool |
| 7 | 157.5 degrees | the track tool |

- Get blocks with `/give <name> nexus:track <count>` (op).

## Linking two ends

1. Place two straight track blocks.
2. Hold a Nexus Track item, **sneak** and right-click one end of the first block. The end is the half of the block you pointed at (the two ends of a north-south piece are its north and south halves).
3. Still sneaking, right-click an end of the second block.
4. The mod checks the curve, saves the connection and lays track blocks along it.

Rules and limits:

- Admin only for now; Overworld only.
- Only straight pieces (angle 0 or 4) can be linked. The pieces laid along curves cannot.
- An end can have only one connection.
- Click the same end twice to cancel a selection. Selections are not saved and are lost on restart.

## The curve

The path is a cubic Bezier curve. Each end pulls the curve straight out of its block first (control distance is the larger of 1.5 blocks and 40 percent of the distance), then it bends smoothly. Height eases from one end's height to the other's.

A connection is rejected with an explanation if:

| Rule | Limit |
| --- | --- |
| Length | 96 blocks at most |
| Tightest turn radius | at least 4 blocks |
| Steepest slope | at most 0.5 (one block up per two along) |
| Ends | must be different blocks, each end free |

Tips: ends that face each other connect easily; ends facing the same way or away from each other usually make a loop that is too sharp.

## Laying blocks along the curve

For every block column the curve passes through, the mod places a Nexus Track block using the rail angle closest to the curve's direction there. It leaves existing blocks alone and counts them as blocked; after clearing them, `/track restamp <id>` places the missing pieces. Laid blocks are remembered in `tracks.json`.

On slopes the laid blocks rise in whole-block steps, so a rising curve looks like stairs. The path that trains follow is still smooth.

Breaking any block that belongs to a connection (an end or a laid piece) removes the whole connection and its laid blocks. Explosions and other non-player removal do not trigger this; use `/track remove <id>` to clean up.

## Checking the angles (do this once)

The model rotation direction could not be verified without a game client. Run `/track testpieces`: eight pieces appear east of you. From first to fifth the rails should turn like a clock hand going clockwise (seen from above): first north-south, third like `/`, fifth east-west, seventh like `\`. If they turn the other way, run `/track flip` once. The flip affects which angle is chosen when laying curves.

## Commands

See [Commands](COMMANDS.md#tracks-all-admin). `/track show` sparkles the saved paths near you for 10 seconds (within 48 blocks).

## Known limitations

- Neighbouring angled pieces overlap slightly at their edges and may flicker where textures coincide.
- No stations, signals, junctions or visible trains on these tracks yet; see [Trains](TRAINS.md).
- Hydraulic's handling of the 8 block states, and the angled models, on Bedrock is unverified.
- Tracks cannot be linked in the Nether or End.
