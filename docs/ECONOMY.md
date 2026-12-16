# Economy and earning

## Balances

- One wallet per player, stored in `config/nexus/economy.json` (UUID to amount), saved every 5 minutes and on shutdown.
- `/economy pay <player> <amount>` moves money between online players. It cannot go negative, cannot pay yourself, and the sender must have the money.
- `/economy give <player> <amount>` (admin) creates money. It is the only free faucet apart from the capped earning below.
- Amounts are decimals internally but most screens show whole dollars, so small earnings look invisible until they add up.

## Earning today (stopgap)

Players earn small amounts for:

| Action | Reward |
| --- | --- |
| Stone, deepslate, andesite, diorite, granite | $0.05 |
| Coal ore | $0.50 |
| Iron or copper ore | $1.00 |
| Redstone or lapis ore | $1.50 |
| Gold ore (including nether gold) | $2.00 |
| Nether quartz ore | $1.00 |
| Diamond or emerald ore | $8.00 |
| Ancient debris | $12.00 |
| Fully grown crop | $0.50 |
| Hostile mob kill | $2.00 |

- **Daily cap: $150 per player**, resetting at midnight Pacific time. When the cap is reached the player is told once.
- Creative-mode players earn nothing.
- Each payout briefly shows above the hotbar with the day's total. `/earnings` shows the total.
- Daily totals are saved in `config/nexus/earnings.json`.
- The cap exists because players can place and re-break blocks. The reward numbers and the cap are constants in `EarningService.java`.

This system is a placeholder. It is planned to become the "starter jobs" of a fuller jobs and market economy.

## Planned: jobs and market

These are design plans, not features yet:

- **Jobs** chosen on the phone. Pay would come from the capped daily allowance (starter jobs), from the government treasury (government jobs), or from business owners (business jobs).
- **Market stalls:** a chest plus a price sign; buyers right-click to buy and the item and money change hands automatically.
- **Player-to-player trading** with a confirmation window, and possibly auctions.
- **Businesses** that players can create, with income coming from other players, not from nothing.
- **Government treasury:** funded by public train fares, fees and taxes; spent on materials and on paying workers through posted government jobs; never paid out as free money. The leader is appointed by the server owner at first (elections later) and appoints officials. Spending needs a recorded reason, daily limits per official and a log admins can read.
- **Fares** based on stations passed and how busy a station is (see [Trains](TRAINS.md)).

See [Roadmap](ROADMAP.md).

## Old economy classes

`EconomySystem` also contains an older "activity" and job-category model (`EconomyActivity`, `JobCategory`, `PlayerJobProfile`, `EconomyBoost`), plus `Business`, `BusinessManager`, `BankingSystem` and `AccountSystem`. They are mostly unused. Loans and the separate bank account from `AccountSystem` are no longer reachable from the phone.
