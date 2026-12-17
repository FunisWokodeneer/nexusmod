# Commands

`Admin` means server operator. Everything else is available to all players. Player names auto-complete.

## Phone and messaging

| Command | Who | Description |
| --- | --- | --- |
| `/phone` | all | Open the phone |
| `/phone get` | all | Get a Nexus Phone item |
| `/phone app <id>` | all | Open an app: `calls`, `messages`, `contacts`, `911`, `banking`, `gps`, `trains`, `business` |
| `/phone share <player>` | all | Text your coordinates to someone |
| `/phone collect` | all | Collect earnings from your businesses |
| `/text <player> <message>` | all | Send a text (max 200 characters) |
| `/reply <message>` | all | Reply to the last person who texted you |
| `/messages` | all | List your conversations |
| `/messages <player>` | all | Open one conversation |
| `/call <player>` | all | Call an online player |
| `/answer` | all | Answer an incoming call |
| `/hangup` | all | Hang up, cancel or decline |
| `/c <message>` | all | Talk during a call |

## GPS

| Command | Who | Description |
| --- | --- | --- |
| `/gps` | all | Open the GPS app |
| `/gps to <player>` (or `pin`) | all | Follow their live location, or go to their last pin |
| `/gps place <name>` | all | Go to a saved place |
| `/gps coords <x> <z>` | all | Go to coordinates |
| `/gps save <name>`, `/gps forget <name>` | all | Manage saved places |
| `/gps live <player>`, `/gps unshare` | all | Share your live location (15 minutes), or stop |
| `/gps stop` | all | End navigation |

## 911

| Command | Who | Description |
| --- | --- | --- |
| `/911` | all | General emergency |
| `/911 call <type> [description]` | all | FIRE, MEDICAL, POLICE, ACCIDENT, THEFT or OTHER |
| `/911 pending` | officers, admins | List open calls |
| `/911 accept <id>` | officers, admins | Respond to a call (opens a phone line to the caller) |
| `/911 resolve <id>` | the responding officer, admins | Close a call |
| `/911 officer add\|remove <player>` | admin | Choose officers |

The id is the first 8 characters shown in the call list.

## Economy

| Command | Who | Description |
| --- | --- | --- |
| `/economy balance` | all | Your money |
| `/economy pay <player> <amount>` | all | Pay an online player (not yourself) |
| `/economy give <player> <amount>` | admin | Create money |
| `/economy activities [category]` | all | Lists activity types (informational) |
| `/economy profile` | all | Job profile (informational) |
| `/economy market` | all | Economy totals |
| `/economy top` | all | Placeholder |
| `/earnings` | all | Today's earnings against the daily cap |

## Nexus information and older trains

| Command | Who | Description |
| --- | --- | --- |
| `/nexus info` | all | Version message |
| `/nexus stats`, `progress`, `playstyle`, `events`, `goals` | all | Mostly placeholders |
| `/nexus crossplatform` | all | Whether Geyser is present |
| `/nexus train list` | all | Simulated trains |
| `/nexus train info <uuid>` | all | One simulated train |
| `/nexus train ride <uuid>` | all | Adds you to a simulated passenger train's list (does not move you) |
| `/nexus train spawn <type>` | admin | Types: `metro`, `high_speed_passenger`, `regular_cargo`, `high_speed_cargo`, `government_supply` |

## Tracks (all admin)

| Command | Description |
| --- | --- |
| `/track` | Help |
| `/track list` | All connections with length and laid blocks |
| `/track show` | Sparkles along nearby connections for 10 seconds |
| `/track remove <id>` | Delete a connection and the blocks it laid |
| `/track restamp <id>` | Lay any missing blocks again (after clearing obstacles) |
| `/track testpieces` | Place the 8 rail angles in a row east of you |
| `/track flip` | Mirror the diagonal angles if curves turn the wrong way |
| `/track testtrain <id>` | Run a 3-car test train on a connection (max 3 at once) |
| `/track stoptrains` | Remove test trains |

Connecting tracks is done in the world: hold a Nexus Track, **sneak** and right-click an end of a placed straight track, then an end of another.

## Useful vanilla and add-on commands

| Command | Description |
| --- | --- |
| `/give <name> nexus:track <count>` | Get Nexus Track blocks (op) |
| `op <name>` | Make someone an operator (console) |
| `whitelist ...` / `fwhitelist add <name>` | Java and Bedrock whitelists |
| `/geyser nethernet`, `/geyser list` | Geyser diagnostics |
