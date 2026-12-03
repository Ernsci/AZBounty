# AZBounty — Server native — Player bounties

AZBounty is a free Minecraft plugin (Paper/Folia) where players put bounties on other
players: rewards of money (Vault), hearts, custom items, or diamonds. Kill the target,
collect the reward.

## Features

- **Place bounties on players** with any reward type: Diamonds (stacked), Hearts (heal
  the killer), Vault money, and Custom items (via `/azbounty putitem` with the held item).
- **GUI** — `/azbounty` opens a configurable chest menu: put, collect, leaderboard, status.
- **Leaderboard** — `/azbounty leaderboard`: top players by claimed bounties + active-bounty rows.
- **Status** — `/azbounty status`: your active bounties, placed, and claimed counts.
- **Anti-farm** — place cooldown, claim cooldown, self-bounty ban, max-active limit,
  expiry, and a money cap (`economy.max-amount`).
- **Lifesteal support** — killers must be present (lifesteal-farm protection);
  lifesteal plugin names configurable via `lifesteal.plugin-names` (default `[LifestealCore]`).
- **Folia** — region-aware by design (FoliaCompat; `folia-supported: true`).
- **Free** — open source, no key.

## Commands

| Command | Permission | Description |
|---|---|---|
| `/azbounty` | — | Open the main menu (configurable buttons: put, collect, leaderboard, status). |
| `/azbounty put <player> [amount] [hearts\|diamonds\|money]` | `azbounty.place` (op) | Place a bounty. |
| `/azbounty putitem <player>` | `azbounty.place` (op) | Place a bounty with the held item as reward. |
| `/azbounty collect` | `azbounty.collect` | Open the collect GUI. |
| `/azbounty leaderboard` | `azbounty.leaderboard` | Leaderboard (claimed + active). |
| `/azbounty status` | `azbounty.status` | Player stats (active, placed, claimed). |
| `/azbounty support` | `azbounty.support` | Support Discord invite. |

## Permissions

| Permission | Default | Description |
|---|---|---|
| `azbounty.place` | op | Place a bounty. |
| `azbounty.collect` | true | Open the collect GUI. |
| `azbounty.leaderboard` | true | Print the leaderboard. |
| `azbounty.status` | true | Print the player status. |
| `azbounty.support` | true | Print the support invite. |

## Requirements

- Paper 26.3 or Folia 26.3 (Java 25 to build).

## Benefits

- A player-economy layer for SMP servers: bounties create tension, play, and competition.
- Deterministic, transparent rules — anti-farm protections keep farming from being a Profession.
- Free, open source, zero gate.

## Notes

- Kill verification: a bounty is claimable when the victim died with a player killer
  (Paper 26.3 death model: `DamageSource.getDirectEntity()`); self-kills never count.
- Kill of bounty = payout; BountyStore persists bounties in `data/bounties.yml`.
