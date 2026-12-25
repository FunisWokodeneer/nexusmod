# Government

A leader, officials, a treasury and paid jobs. Compiles, but not yet tested in-game.

## Setting up

1. An operator runs `/gov leader <player>`.
2. The leader (or an operator) runs `/gov official add <player>`.
3. Put money in the treasury with `/gov donate <amount>`. It starts empty; train fares will feed it later.

## Commands

| Command | Who | Purpose |
| --- | --- | --- |
| `/gov`, `/gov info` | all | Leader, officials, treasury balance |
| `/gov donate <amount>` | all | Give your money to the treasury |
| `/gov jobs` | all | List government jobs |
| `/gov job take <id>`, `done <id>` | all | Take a job, then report it finished |
| `/gov job post <amount> <description>` | leader, officials | Post a job at a fixed price |
| `/gov job approve <id>`, `cancel <id>` | leader, officials | Pay a finished job, or remove one |
| `/gov pay <player> <amount> <reason>` | leader, officials | Spend from the treasury |
| `/gov official add\|remove <player>`, `/gov limit <amount>` | leader, operators | Manage officials and their daily limit |
| `/gov leader <player>\|none` | operators | Appoint the leader |
| `/gov log` | operators | Last 20 log entries |

## Rules

- Every payment has a reason and is logged (the last 500 entries are kept).
- Each official can spend $500 a day by default (resets at midnight Pacific time). The leader has no limit.
- Nobody can pay themselves from the treasury, including by approving their own job.
- A posted job does not reserve money: the treasury is checked when it is approved.

Data is saved to `config/nexus/government.json`. If that file cannot be read, government money is frozen and the file is left untouched.
