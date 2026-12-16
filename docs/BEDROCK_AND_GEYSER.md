# Bedrock, Geyser and Hydraulic

Nexus runs on a Java server. Bedrock players join through **Geyser**; **Floodgate** lets them join without owning Java; **Hydraulic** turns the Nexus Track block into something Bedrock can display.

## What each piece does

| Piece | Role | Needed? |
| --- | --- | --- |
| Geyser (Fabric) | Translates Bedrock clients to the Java server | Yes, for any Bedrock player |
| Floodgate (Fabric) | Bedrock login without a Java account; adds a name prefix (usually a dot) | Yes if your Bedrock players have no Java account |
| Hydraulic (Fabric) | Converts the models in `assets/nexus` into a Bedrock resource pack | Yes, to see the Nexus Track block |

Hurricane is a Spigot/Paper plugin and does not work on Fabric. The other Geyser extensions (GeyserConnect, Thunder, Rainbow and so on) are not needed for Nexus.

The Hydraulic build used during development has no entity-model support. It converts blocks, items, armor, bows and textures only. That is why trains cannot have true custom entity models on Bedrock yet.

## What works on Bedrock

- The phone: right-click the Nexus Phone item (a renamed clock) and you get touch forms with icons. This needs the Geyser API at runtime; without it you get the Java chat menu.
- Typing commands, with name auto-complete.
- The Nexus Track block, if Hydraulic generated its pack and you accepted it when joining.

## What is not visible to Bedrock

- Display entities (a Java feature). Nothing in Nexus relies on them.
- Anything that needs custom client code.

## Connecting from Minecraft for Windows or mobile

1. Play, then Servers, then Add Server.
2. Address: your server's address. Port: the port **Geyser listens on**, which is in `config/Geyser-Fabric/config.yml` under `bedrock:`. It is not necessarily 19132.
3. The host must forward that port to the server. Many hosts only open the ports listed on their panel. If the panel lists only some ports, set Geyser's Bedrock port to one of them.

Recent Geyser builds use NetherNet for newer Bedrock clients. Geyser's log prints lines such as `Built-in signaling started on http://0.0.0.0:<port>` and STUN lines. If the STUN lines say the public UDP port differs from the configured one, your host remaps UDP ports; check Geyser's `advertise-addresses` setting and its documentation. Geyser's `/geyser nethernet` command shows NetherNet diagnostics.

## Bedrock names in commands

Floodgate prefixes Bedrock names (usually with a dot). Use the exact name shown in `/list` for `op`, `/give` and similar commands. `fwhitelist add` takes the name without the prefix.

## Version compatibility

Geyser only supports certain Bedrock versions at a time. Bedrock updates itself, so a new Bedrock release can stop connecting until Geyser is updated. Keep Geyser current.

## Not yet verified

As of this writing the Bedrock connection, the phone forms, the icon images on the phone buttons, and the Nexus Track block on Bedrock have not been confirmed in-game. See [Testing](TESTING.md).
