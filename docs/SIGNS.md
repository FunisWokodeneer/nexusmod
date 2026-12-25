# Sign tags

Ordinary signs that do something. Compiles, but not yet tested in-game.

## Setting one up

1. Place a sign and write the tag on the **first line of the front**.
2. For `[open]` and `[business]`, write a name on the second line (required for business). Only the first two lines are kept.
3. Right-click the sign with **honeycomb**. This uses one honeycomb, locks the sign and makes you its owner.

| Tag | Who can set it up | Right-click |
| --- | --- | --- |
| `[open]` | anyone | Owner or admin switches OPEN (green) / CLOSED (red). Others are told the status. New signs start closed. |
| `[business]` | anyone | Shows the business name, owner and how to pay them. |
| `[bank]` | admins | Opens the phone's Banking app. |

Only the owner or an admin can break an activated sign. Breaking the block it hangs on, explosions and similar can still remove it.

The neon look is glowing coloured sign text; there is no custom neon block yet. Sign data is saved to `config/nexus/signs.json`.
