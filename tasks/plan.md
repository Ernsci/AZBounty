# Implementation Plan: AZBounty — Player Bounties (new Minecraft plugin)

## Instruction (persisted)

New Minecraft plugin: **AZBounty** — players put bounties on other players using hearts,
diamonds, or custom items; kill the target and collect the reward.
- Bounty GUI and leaderboard.
- Multiple reward types (hearts / diamonds / custom item).
- Expiration and anonymous bounties.
- **Anti-farming protection that supports the famous lifesteal plugin (API like LifestealCore).**
**Free plugin — no license key needed (Eren, 2026-11-21).**

## Overview

New plugin at `Minecraft-Plugins/AZBounty/` (git repo, dev tree; customer bundle
`AZBounty (Customer)` later, per the standard template). Zero-config design.
Deterministic, versioned `1.0.0`; banner `By: ItsAzStudio - AZBounty - V 1.0.0`; **free — no
license client, no license-key, no gate** (Eren, 2026-11-21); open-source plain jar (no obfuscation, 2026-12-03) + customer
bundle on release (later phases).

**Vault/economy support** (added 2026-11-21, Eren): `/azbounty put` accepts the `money`
reward type — players can put bounties using money via the Vault economy API.

## Target assumptions (grounded in local paper-api 26.3 jars)

- Stack: Paper `26.3` (Java 25, Gradle 9.9.0, shadowJar, JUnit). `api-version: '26.3'`.
- Folia: supported by design — `FoliaCompat` (util; `RegionizedServer` detection —
  verified present on the Folia 26.3 server jar, absent on Paper 26.3). **Folia 26.3
  runtime: verified for the AZAudit pattern** (boot + scan clean); AZBounty reuses the
  pattern for its kill-verification and expiry paths.
- Write paths on Folia: async scheduler (`GlobalRegionScheduler`/`AsyncScheduler`);
  reads from event handlers run on the death region.

## Design

### Core model
- `Bounty`: `target` (username string), `placer` (username or null → anonymous),
  `reward` (`Reward`), `expiresAt` (epoch ms, -1 = never), `placedAt`, `lastClaimedAt`
  (-1 = never), `claimCount`.
- `Reward`: `type` (HEARTS | DIAMONDS | CUSTOM_ITEM | **MONEY**), `amount`, `item` (NamespacedKey
  string; for CUSTOM_ITEM). Money amounts are `double`; heads/diamond counts are integers
  (hearts = whole hearts to heal).
- Placement validation: placer pays the placer-side of the reward at place time
  (`EconomySupport.has` / inventory check); killers get paid at claim.

### Storage
- `data/bounties.yml` (Parsed/saved via `YamlConfiguration`; reads happen on demand,
  saves via `getAsyncScheduler()` — Folia-safe).

### Economy support (Vault)

- `EconomySupport` (util): `of(Server)` detects Vault (`server.getPluginManager().getPlugin("Vault") != null`)
  and the economy provider via `server.getServicesManager().getRegistrations(Economy.class)`
  (first non-null `getProvider()`). API verified from `MilkBowl/VaultAPI` (v1.7, package
  `net.milkbowl.vault.economy.Economy`; `hasAccount`, `has(player, amount)`,
  `depositPlayer(player, amount)` → `EconomyResponse.transactionSuccess()`).
  - Compile dep: `compileOnly("com.github.MilkBowl:VaultAPI")` (jitpack repo — VaultAPI is
    not on Maven Central).
  - `balance(player)`, `payTo(player, amount)` — used by put-validation (placer) and
    payout (killer). All on the region thread where called (claim happens on the death
    region on Folia; Vault access is main-thread-safe).
- Config: `economy.max-amount` (default 0 = unlimited) — anti-farm money cap;
  `place.default-type` (`diamonds`), `place.default-amount` (5); `menu.enabled` (true),
  `menu.buttons: [put, collect, leaderboard, status]` (defaults).

### Commands (Brigadier via `LifecycleEvents.COMMANDS`, Folia-safe)
| Command | Permission | Function |
|---|---|---|
| `/azbounty` | — | No args: open the **configurable main menu** (if `menu.enabled`; else usage). With args: as below. |
| `/azbounty put <player> [amount] [type]` | `azbounty.place` (op) | Place bounty; type = `hearts` \| `diamonds` (default) \| `money` (Vault). |
| `/azbounty putitem <player>` | `azbounty.place` (op) | Place bounty with the placer's held item as the reward. |
| `/azbounty collect` | `azbounty.collect` (true) | Open the **collect GUI** — active bounties as clickable items; click = claim (reward to killer). |
| `/azbounty leaderboard [n]` | `azbounty.leaderboard` (true) | Top bounty collectors + top active bounties. |
| `/azbounty usage` | — | Usage text. |
| `/azbounty support` | `azbounty.support` (true) | Support Discord invite (`https://discord.gg/MwjpYSA5jg`). |

### Kill verification (`BountyCollector` — PlayerDeathEvent)
- Killer must exist (`e.getEntity().getKiller()`) — kills with no killer (incl.
  lifesteal-suicide deaths) are not claimable: the lifesteal-farm protection.
- Killer != victim required.
- On claim: payout to killer by reward type:
  - DIAMONDS: `killer.getInventory().addItem(stack)` (space check).
  - HEARTS: `killer.heal(amount)` (hearts; amount >= 1).
  - MONEY: `EconomySupport.payTo(killer, amount)` — log warn on failure, bounty stays in
    storage until expiry for the log.
  - CUSTOM_ITEM: `killer.getInventory().addItem(stack)` (space check).
- Claim cooldown per target: `claim-cooldown-minutes` (config, default 10) — a target
  can't be claimed again within this time of the last claim on them.
- Update bounty: `lastClaimedAt`, `claimCount`, remove if expired.

### Menus (configurable)
- `AZBountyMenu` (`me.eren.azbounty.command`, same package as other GUI) — **main menu**
  (chest, title `menu.title`): one clickable button per `menu.buttons` entry
  (config, default `[put, collect, leaderboard, status]`):
  - **put** (GOLD_INGOT, "Place a bounty") → opens `PutForm` (put form).
  - **collect** (DIAMOND_SWORD, "Claim active bounties") → opens
    the collect GUI (same as `/azbounty collect`).
  - **leaderboard** (PAPER, "Leaderboard") → sends the leaderboard message
    (same as `/azbounty leaderboard`).
  - **status** (BOOK, "My stats") → sends the player's stats message
    (active bounties on them + placed + claimed counts).
  - Unconfigured buttons are simply not shown.
- `PutForm` (chest, title `menu.put-title`): one `NAME_TAG` item per online player
  (lore "Place a bounty on this player"). The form keeps a `Map<slot, Player>`; clicking
  a player's slot places a bounty on them immediately with defaults:
  `place.default-type` (diamonds), `place.default-amount` (5, type-specific).
  Close: nothing to close; message on place.
- Main menu opens from `/azbounty` (no args) when `menu.enabled: true`.

### GUI (`BountyMenu` — chest GUI, Folia-safe)
- `/azbounty collect` — inventory of **active bounties** (one item per bounty):
  name = `Target: <name>` (+ "anonymous" if placed by nobody), lore = reward summary
  (type + amount; money via `EconomySupport` name) + placer + time to expiry. Material
  by severity/type: HEARTS → lapis, DIAMONDS → diamonds, MONEY → gold_ingot,
  CUSTOM_ITEM → the actual item. Click (left, `azbounty.collect`) = claim the bounty
  for the clicking player if not on cooldown. Right-click? — keep LEFT only.

### Anti-farm (`AntiFarm` — config-driven, Folia-safe)
- **Place cooldown per target**: `place-cooldown-minutes` (default 15).
- **Max active bounties per placer**: `max-active-per-player` (default 5).
- **Self-bounty**: disallowed (placer == target → refuse + message).
- **Claim cooldown per target**: `claim-cooldown-minutes` (default 10).
- **Expiry**: `expires-after-hours` (default 24; 0 = never).
- **Money anti-farm**: `economy.max-amount` (default 0 = unlimited) — applied at place
  for MONEY rewards.
- **Lifesteal support (v1)**: when a lifesteal plugin is detected (names configurable:
  `lifesteal.plugin-names`, default `[LifestealCore]` — research question to Eren: which
  is the famous one — see "Research notes"), death events without a killer are treated
  as non-claimable (anti-farm vs. lifesteal-farm). Design v2: hook lifesteal API events.

### Expiry ticker
- `AZBountyScheduler` — `GlobalRegionScheduler`/`AsyncScheduler.runAtFixedRate` (every
  30 min) — remove expired bounties; log + optional alert.

### Discord alerts (mirror AZAudit pattern)
- Webhook config (`discord.webhook-url`, throttle, timeout). Alerts: bounty **claimed**
  (target + reward incl. money via `EconomySupport` name + killer) + **placed**
  (placer + target + reward). (v1 scope.)

### Folia
- Same pattern as AZAudit: `FoliaCompat`, region-safe reads/writes, `GlobalRegionScheduler`/`AsyncScheduler` dispatch.
- Vault (economy) path on Folia: runtime note — Vault 1.7 registers its economy via
  `ServicesManager`; `EconomySupport` calls happen from the death region/main — worth a
  live test on Folia if a Vault provider is present (Eren — add EssentialsX to the Folia
  test world if possible).

### Platform
- Paper 26.3 / Java 25 / Folia required. **Free plugin — no license key** (Eren, 2026-11-21).
- Compile dep: `compileOnly("com.github.MilkBowl:VaultAPI")` (jitpack — VaultAPI not on Central; verified pom coordinates + API source at MilkBowl/VaultAPI@master, package `net.milkbowl.vault.economy.Economy`).

## Phases

- **Phase 1 — Scaffold**: skeleton (`build.gradle.kts`, `gradle.properties` v1.0.0, `gradlew`, `settings.gradle.kts`, `paper-plugin.yml`, `config.yml` skeleton, `.gitignore`); `AZBountyPlugin` main, `BannerArt`, `LangManager`, `AZBountyConfig`; `runServer` → banner + `AZBounty enabled` (no license gate). **C1 — boots on run-paper.**
- **Phase 2 — Core model**: `Bounty`, `Reward`, `BountyStore` (YAML), bounty put/expire logic + `BountyStoreTest`; `EconomySupport` (Vault detection + balance/pay) + `EconomySupportTest` (**C2 — unit green**).
- **Phase 3 — Anti-farm + kill verification**: `AntiFarm`, `BountyCollector` (PlayerDeathEvent) + payout branches (MONEY payout via `EconomySupport`) + tests (**C3 — events verified on Paper**).
- **Phase 4 — GUI + commands**: `AZBountyMenu` + `PutForm` (configurable main menu `AZBountyMenu` — buttons per `menu.buttons`: put/collect/leaderboard/status; `PutForm` — online players as NAME_TAGs, click = place) + `BountyMenu` (collect GUI); `/azbounty` (no args → menu) and `/azbounty put/putitem/collect/leaderboard/usage/support` via Brigadier (money type in `put`); lang keys; permissions (**C4 — live smoke**).
- **Phase 5 — Alerts + expiry**: `DiscordAlerter` (money in alerts), expiry ticker + tests (**C5 — smoke + verify**).
- **Phase 6 — Launch assets** (mandate): photos (`market-ads` → `Minecraft-Plugins/photos/AZBounty/pictures/`), `/brag` video, BuiltByBit set + `04-commands.png` (real commands: put/collect/leaderboard/info?/support), docs site page (`personal/documentation-site/docs/azbounty/index.md` + sidebar), `README.md`/`INTRODUCTION.md`/`INTRODUCTION.bbcode`, AGENTS.md product mandates update (**C6 — launch assets**).

## Research notes (2026-11-21)

Searched (web): lifesteal plugins on Paper 1.21/26.3:
- `oneecommerceexpert-cpu/LifestealCore` — "feature rich Paper 1.21.1" plugin with `BountyCommand`.
- `N0RSKA/LifestealCoreAPI` — "API for LifestealCore" with `HeartConsumeEvent`, `LSCPlayerByGeneralCauseDeathEvent`, etc.
- `Snaky101/Lifesteal` — GitHub repo not found (famous Snaky Lifesteal location unknown).

Searched (web, 2026-11-21): Vault
- `MilkBowl/Vault` + `MilkBowl/VaultAPI` (GitHub; author MilkBowl). API (verified): `net.milkbowl.vault.economy.Economy` — `hasAccount(OfflinePlayer)`, `has(OfflinePlayer, double)`, `getBalance(OfflinePlayer)`, `depositPlayer(OfflinePlayer, double)` → `EconomyResponse.transactionSuccess()`; economy providers registered in `ServicesManager` (`getRegistrations(Economy.class)` → `.getProvider()`).
- `net.milkbowl.vault` jar on Spigot (resource 34,315) — distributes API inside the jar; Maven Central: no `net.milkbowl` (404) — jitpack has `com.github.MilkBowl:VaultAPI` 1.7.

**Question to Eren:** which plugin is "the famous lifesteal plugin"? (The two candidates
above; if there's a canonical one, tell me — the anti-farm "supports it" via the
`lifesteal.plugin-names` config list, default `[LifestealCore]`; v1 covers killer-less
deaths = non-claimable.)

## Open items

- Eren approves the plan; **AZBounty is free — no key** (Eren, 2026-11-21); then scaffolding begins.
- Which lifesteal plugin(s) to target in `lifesteal.plugin-names` (default `[LifestealCore]`;
  candidates from research: `LifestealCore` (oneecommerceexpert-cpu), `LifestealCoreAPI` (N0RSKA)).
- Anti-farm default values confirmed as-is: place 15m/claim 10m per target, 5 active/placer,
  expiry 24h, kill must have a killer, self-bounty disallowed, money cap 0 (unlimited).
