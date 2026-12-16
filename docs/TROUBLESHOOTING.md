# Troubleshooting

## Bedrock can't connect (error "Terracotta", `InitialConnection`)

The Bedrock client could not complete the connection to the server. Common causes:

1. **Port not reachable.** Geyser listens on the port in `config/Geyser-Fabric/config.yml` (`bedrock:`). Hosts often forward only the ports on their panel. Set Geyser's Bedrock port to a port your host gives you and use it in the client.
2. **Geyser too old for your Bedrock version.** Update Geyser (Fabric).
3. **Wrong address or port in the Bedrock server entry.**

Watch the server log while you try to join. If Geyser logs nothing at all, the connection is not reaching it (port or firewall). `/geyser nethernet` prints diagnostics. See [Bedrock](BEDROCK_AND_GEYSER.md).

## Java players can't join

The mod adds a real block, so Java clients need the Nexus mod and Fabric API installed. A vanilla client cannot join.

## The track block is invisible, black-purple or a full cube on Bedrock

- Hydraulic must be installed and its pack accepted when joining.
- Check the server log for Hydraulic lines mentioning `nexus`.
- Report which angle number (use `/track testpieces`) looks wrong.

## Curves turn the wrong way

Run `/track testpieces`. If the pieces do not turn clockwise from first to fifth, run `/track flip` once, then `/track remove <id>` and reconnect.

## "Too sharp", "Too long" or "Too steep" when linking

See the limits in [Tracks](TRACKS.md). Make the ends face each other, move them further apart, or reduce the height difference.

## Laid track has gaps

Other blocks were in the way. Clear them and run `/track restamp <id>`.

## Phone icons are blank on Bedrock

The icon texture paths are guesses. Everything else still works. Tell me which app's icon is blank.

## `/give @s ...` doesn't work

`@s` was reported not to work for `/give` from a Bedrock client. Use your exact name (for example `.YourName`). `/economy pay` and `/economy give` use the player argument, which does accept `@s`.

## A command does not appear in tab-complete

Admin commands (`/economy give`, `/track`, `/911 officer`, `/nexus train spawn`) are hidden unless you are an operator.

## Armor stands left behind

A crash while a test train was running can leave its stands. Remove them with `/kill @e[type=armor_stand]` if you have no real armor stands nearby.

## Money looks wrong by a few cents

Most screens round to whole dollars. Balances are stored with decimals.

## Data didn't load

Check the server log for "Could not load ...json". The file is left untouched so you can repair it. Back up `config/nexus/` before editing.
