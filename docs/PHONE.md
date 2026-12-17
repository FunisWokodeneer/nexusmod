# Phone system

The phone is a set of actions (`PhoneService`, `GpsService`) with two front ends: a clickable chat menu for Java players and Geyser forms for Bedrock players. Both call the same rules.

## The item

The Nexus Phone is a clock with a custom name and a hidden data tag (`nexus_phone`). Right-clicking it opens the phone. It needs no resource pack. New players receive one when they first join (detected by their name not being in the saved contact list); `/phone get` gives another.

## Screens

- **Java:** a boxed chat layout. The header shows the time (America/Los_Angeles), money and a notification line. Buttons run commands. "Suggest" buttons fill the chat box (for example `text `) so the player only types the rest. Messages and GPS are in `JavaApps`.
- **Bedrock:** `SimpleForm` and `CustomForm` through the Geyser API. The home screen lists the apps with icons (guessed vanilla Bedrock texture paths; a wrong path shows no icon). Messages and GPS are in `BedrockApps`.
- If a form fails to send, the Java menu is used instead.
- Bedrock form results arrive on a network thread, so each handler hops back to the server thread.

## Messages

- One conversation per person, newest first, with unread counts and a preview.
- A conversation shows both sides with times, then Reply, Call and Send my location.
- The latest message you sent is marked **Read** (they opened the conversation), **Delivered** (they are online, not opened) or **Sent** (they are offline).
- Java: `/messages` lists conversations, `/messages <player>` opens one.
- Max 200 characters; 200 texts per player are kept, sent and received together.
- Saved in `config/nexus/phone.json`. Texts saved before conversations were added appear as received messages; there is no sent copy of them.
- Missed calls appear as a "Missed call" text.
- A text containing coordinates such as `120, 64, -340` becomes a location you can get directions to.

## GPS

- Destinations: friends sharing live, your saved places (up to 20), the latest location each person texted you, or typed X and Z coordinates.
- While navigating, the line above the hotbar shows an arrow, a turn instruction, distance, estimated time and the destination. A short particle trail that only you can see points the way. It chimes on arrival.
- **Directions are a straight line.** They do not route around mountains, water or buildings.
- If the destination is in another dimension, the GPS says so.
- Live location is opt-in, to one online player at a time per command, and ends after 15 minutes, on `/gps unshare`, or when you disconnect.

| Command | What it does |
| --- | --- |
| `/gps` | Open the GPS app |
| `/gps to <player>` | Follow their live location, or go to their last pin |
| `/gps pin <player>` | Same as `to` |
| `/gps place <name>` | Go to a saved place |
| `/gps coords <x> <z>` | Go to coordinates |
| `/gps save <name>` / `/gps forget <name>` | Save or remove the spot you are standing on |
| `/gps live <player>` / `/gps unshare` | Start or stop sharing your live location |
| `/gps stop` | End navigation |

## Calling

- One call per player at a time; both must be online.
- Ringing lasts 30 seconds. Every 3 seconds the callee hears a bell and sees an action-bar prompt.
- Answering makes the call active; `/c <message>` sends to the other person only.
- A disconnect ends the call and notifies the other player.
- Calls are not saved across restarts.

## 911

- Types: FIRE, MEDICAL, POLICE, ACCIDENT, THEFT, OTHER, with a free-text description. The caller's coordinates are included.
- Online officers are notified. If none are online, online admins are notified. If nobody can respond, the caller is told the call stays open.
- `accept` assigns the officer and, if both are free, opens a phone line between officer and caller.
- `resolve` can be done by the responding officer or an admin.
- Open 911 calls live in memory and are lost on restart. Officer status is saved.

## Banking, trains, business

- Banking uses the same wallet as `/economy` and pays online players only.
- The Trains app lists the older simulated trains.
- The Business app lists businesses the player owns and collects earnings. Nothing creates businesses yet.

## Known gaps

- Not yet tested in-game (see [Testing](TESTING.md)).
- No group chats or photos. Contacts are everyone who has joined.
- Old, unused phone-app classes remain in `com.nexus.server.phone` (`PhoneApp`, `PhoneSystem`, `BankingApp`, `BusinessApp`, `CargoDeliveryApp`, `GPSApp`, `TrainScheduleApp`).
