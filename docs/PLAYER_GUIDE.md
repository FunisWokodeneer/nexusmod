# Player guide

## Your phone

When you first join you get a **Nexus Phone** (a renamed clock). If you lose it, run `/phone get`. **Right-click it** to open the phone, or type `/phone`.

- On **Java** the phone is a boxed chat menu with clickable buttons. The top shows the time (Pacific) and your money, and any notification such as unread texts or an incoming call.
- On **Bedrock** it is a form with an icon for each app.

### Apps

| App | What it does |
| --- | --- |
| Phone | Call someone, answer, decline or hang up |
| Messages | Read texts, send a new one, reply |
| Contacts | Everyone who has ever joined; online ones first. Text, call or share your location |
| Banking | See your money and send it to an online player |
| GPS | Your coordinates and facing direction; share your location by text |
| Trains | Lists trains from the older train simulation |
| Business | Lists businesses you own and lets you collect earnings (businesses cannot be created yet) |
| 911 | Report an emergency |

## Texting

- `/text <player> <message>` sends a text (up to 200 characters). Names auto-complete.
- `/reply <message>` answers the last person who texted you.
- Texts to someone who is offline are saved; they see them when they join. You keep your latest 40 texts.

## Calling

1. `/call <player>` (they must be online and not on another call).
2. They hear a bell and see a prompt. They have 30 seconds to `/answer`, or `/hangup` to decline.
3. Once connected, talk with `/c <message>`. Only the two of you see it.
4. `/hangup` ends the call. Unanswered calls leave a "Missed call" text.

## Emergencies (911)

- `/911` or the 911 app: choose FIRE, MEDICAL, POLICE, ACCIDENT, THEFT or OTHER and add a description.
- Your coordinates are sent to the officers. If no officer is online, admins are alerted.
- When an officer accepts, a phone line opens to you so you can talk with `/c`.
- Officers can see open calls with `/911 pending`, accept with `/911 accept <id>`, and close with `/911 resolve <id>`. Officers are chosen by admins.

## Money

- `/economy balance` shows your money; the phone's status line shows it too (whole dollars).
- `/economy pay <player> <amount>` pays an online player.
- You earn small amounts by mining ores and stone, harvesting fully grown crops and killing hostile mobs. There is a daily limit of $150 per player, and `/earnings` shows how much you have left today. You earn nothing in creative mode.
- Only admins can create money out of nothing, so what you get from other players is real.

## Trains and tracks

Tracks and trains are still being built. Players cannot yet ride real trains. See [Tracks](TRACKS.md) and [Trains](TRAINS.md).
