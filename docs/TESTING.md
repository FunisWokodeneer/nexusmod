# Testing checklist

Nothing below has been confirmed in-game yet unless marked. Work top to bottom; stop and report at the first failure (with the server log).

Report results like: `A2 OK`, `D4 FAIL: <what you saw>`.

## A. Startup and connection

- [ ] A1. Server starts with Nexus, Fabric API, Geyser, Floodgate and Hydraulic. *(Confirmed in a server log.)*
- [ ] A2. Join from Java (mod installed).
- [ ] A3. Join from Bedrock and accept the resource pack. See [Bedrock](BEDROCK_AND_GEYSER.md).
- [ ] A4. You received a Nexus Phone on first join.

## B. Phone

- [ ] B1. Right-click the phone: Java chat menu, or Bedrock form.
- [ ] B2. Status bar shows a plausible time and your money.
- [ ] B3. Bedrock: app icons appear (a blank icon means a wrong texture path; tell me which app).
- [ ] B4. `/text` another player; they get it with a chime. `/reply` works.
- [ ] B5. Text an offline player; they see it on joining.
- [ ] B6. `/call`, `/answer`, `/c hello`, `/hangup`. A Bedrock callee sees an Answer/Decline form.
- [ ] B7. Let a call ring out: both get a missed-call message.
- [ ] B8. `/911` from a normal player. With an officer online, only the officer is alerted.
- [ ] B9. `/911 officer add <name>`, then `/911 pending`, `accept <id>` (a phone line opens), `resolve <id>`.
- [ ] B10. Banking: send money to another player from the phone and with `/economy pay`.
- [ ] B11. GPS: coordinates are right; share location by text.

## C. Admin

- [ ] C1. As op, `/economy give <name> 100`; a normal player does not see `give` in tab-complete.
- [ ] C2. Player-name auto-complete works for `/economy pay`, `/text`, `/call`.

## D. Tracks

- [ ] D1. `/give <name> nexus:track 8` and place a block: a flat rail-style block, not a purple-black cube.
- [ ] D2. `/track testpieces`: the 8 angles turn like a clock hand. If not, `/track flip`.
- [ ] D3. Place two straight pieces about 10 blocks apart, sneak-right-click each end. Message says connected.
- [ ] D4. Blocks appear along the curve with sensible angles.
- [ ] D5. `/track show` sparkles along the curve (also on Bedrock).
- [ ] D6. A very sharp link is refused with a clear reason.
- [ ] D7. Break a laid block: the whole connection and its blocks disappear.
- [ ] D8. `/track restamp <id>` after clearing an obstacle fills the gap.

## E. Test train

- [ ] E1. `/track testtrain 1`: three cars appear at the start.
- [ ] E2. Is the block sitting on the rails, above them or below them? (Report which.)
- [ ] E3. Is the motion smooth on Java? On Bedrock? Describe any jerking.
- [ ] E4. It slows gently, waits at the end and returns. `/track stoptrains` removes it.

## F. Earning

- [ ] F1. Mine a few ores: a small `+$` message appears; `/earnings` increases.
- [ ] F2. Harvest a fully grown crop and kill a zombie: both pay.
- [ ] F3. The daily cap stops further earning and tells you once.
- [ ] F4. Creative mode earns nothing.

## G. Saving

- [ ] G1. Restart the server. Balances, texts, officers and track connections are still there.
- [ ] G2. `config/nexus/` contains `economy.json`, `earnings.json`, `phone.json`, `tracks.json`.

## What to send back

The step number, what you expected, what happened, and the relevant lines of the server log.
