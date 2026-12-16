# Phone system

The phone is a set of actions (`PhoneService`) with two front ends: a clickable chat menu for Java players and Geyser forms for Bedrock players. Both call the same rules, so behaviour is identical on every platform.

## The item

The Nexus Phone is a clock with a custom name and a hidden data tag (`nexus_phone`). Right-clicking it opens the phone. It needs no resource pack. New players receive one when they first join (detected by their name not being in the saved contact list); `/phone get` gives another.

## Screens

- **Java:** a boxed chat layout. The header shows the time (America/Los_Angeles), money and a notification line. Buttons run commands such as `phone app messages`. "Suggest" buttons fill the chat box (for example `text `) so the player only types the rest.
- **Bedrock:** `SimpleForm` and `CustomForm` through the Geyser API. The home screen lists the apps with icons (Bedrock texture paths such as `textures/items/emerald`). The icon paths are best guesses at vanilla Bedrock texture names; a wrong path simply shows no icon.
- A player counts as Bedrock if Geyser is present and reports them as a Bedrock player. If a form fails to send, the Java menu is used instead.
- Bedrock form results arrive on a network thread, so each handler hops back to the server thread before touching the game.

## Texting

- Max 200 characters; the latest 40 texts per player are kept.
- Texts to offline players are stored; on join the player is told how many are unread.
- Texts are saved in `config/nexus/phone.json`.
- Missed calls are stored as a "Missed call" text.

## Calling

- One call per player at a time; both must be online.
- Ringing lasts 30 seconds (600 ticks). Every 3 seconds the callee hears a bell and sees an action-bar prompt.
- Answering makes the call active; `/c <message>` sends to the other person only.
- A disconnect ends the call and notifies the other player.
- Calls are not saved across restarts.

## 911

- Types: FIRE, MEDICAL, POLICE, ACCIDENT, THEFT, OTHER, with a free-text description. The caller's coordinates are included.
- Online officers are notified. If none are online, online admins are notified. If nobody can respond, the caller is told the call stays open.
- `accept` assigns the officer and, if both are free, opens a phone line between officer and caller.
- `resolve` can be done by the responding officer or an admin.
- Open 911 calls live in memory (the older `EmergencyServices` class) and are lost on restart. Officer status is saved.

## Banking, GPS, trains, business

- Banking uses the same wallet as `/economy` and pays online players only. Loans from the old design are no longer reachable.
- GPS shows block coordinates and a compass direction computed from yaw; sharing sends them as a text.
- The Trains app lists the older simulated trains.
- The Business app lists businesses the player owns and collects earnings into the wallet. Nothing creates businesses yet.

## Known gaps

- Not yet tested in-game (see [Testing](TESTING.md)).
- No group chats, no photos, no phone contacts beyond "everyone who has joined".
- Old, unused phone-app classes remain in `com.nexus.server.phone` (`PhoneApp`, `PhoneSystem`, `BankingApp`, `BusinessApp`, `CargoDeliveryApp`, `GPSApp`, `TrainScheduleApp`).
