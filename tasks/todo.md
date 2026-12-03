# TODO — AZBounty — Player Bounties (new Minecraft plugin)

Plan: `Minecraft-Plugins/AZBounty/tasks/plan.md`. Project dir: `Minecraft-Plugins/AZBounty/`.

## Phase 1 — Scaffold

- [x] T1 [S] Skeleton (`Minecraft-Plugins/AZBounty/`: build.gradle.kts, gradle.properties v1.0.0, gradlew, settings.gradle.kts, paper-plugin.yml, config.yml skeleton, .gitignore); `./gradlew compileJava` green.
- [x] T2 [M] `AZBountyPlugin` main, `BannerArt`, `LangManager`, `AZBountyConfig`; `./gradlew build` green; runServer → banner + `AZBounty enabled` (no license gate).
- [x] T2b [M] `EconomySupport` (Vault detection + balance/pay) + `EconomySupportTest` (fake `Economy`); `compileOnly("com.github.MilkBowl:VaultAPI:1.7.1")` in build.gradle.
- [x] C1 — scaffold boots on run-paper (banner + `AZBounty enabled.`, 0 exceptions). Note: AZBounty is free — no license gate (Eren, 2026-11-21).

## Phase 2 — Core model

- [x] T3 [M] `Bounty` + `Reward` records, `BountyStore` (YAML file, async writes); `BountyStoreTest`; green.
- [x] C2 — core model unit green.

## Phase 3 — Anti-farm + kill verification

- [x] T4 [M] `AntiFarm` (place/claim cooldowns, self-bounty, max-active, expiry) — tests.
- [x] T5 [M] `BountyCollector` (PlayerDeathEvent claim, payout: hearts/diamonds/money/custom item) + tests.
- [x] C3 — events verified on Paper.

## Phase 4 — GUI + commands

- [x] T6 [M] `AZBountyMenu` + `PutForm` (configurable main menu, buttons per `menu.buttons`) + `BountyMenu` (chest collect GUI); `/azbounty` (no args → menu; `menu.enabled`), `/azbounty put` (type: hearts|diamonds|money), `/azbounty putitem`, `/azbounty collect` (GUI), `/azbounty leaderboard`, `/azbounty status`, `/azbounty usage` (Brigadier via LifecycleEvents.COMMANDS, Folia-safe); lang keys; permissions (`azbounty.place`, `azbounty.collect`, `azbounty.leaderboard`, `azbounty.status`, `azbounty.support`).
- [x] C4 — live smoke: banner, `AZBounty enabled.`, brigs registered, 0 exceptions (boot on Paper 26.3 with new code). Console-command smoke not set up (gradle runServer stdin not forwarded; GUIs need players).

## Phase 5 — Alerts + expiry

- [x] T7 [S] `DiscordAlerter` (mirror AZAudit pattern) + claimed/placed alerts + tests; expiry ticker (`AZBountyScheduler`).
- [x] C5 — smoke + verify pass.

## Phase 6 — Launch assets (per mandate)

- [x] T8 [S] Photos — 5-photo set via market-ads → `Minecraft-Plugins/photos/AZBounty/pictures/` (5 × 1920×1080 jpg, pixel-checked).
- [x] T9 [S] `/brag` video.
- [x] T10 [S] BuiltByBit set: `marketing/00-introduction.png`, `01-features-overview.png`, `02-product-showcase.png`, `03-how-it-works.png`, `04-product-showcase.mp4` (from /brag), `05-product-showcase.gif`; `marketing/04-commands.png` (real commands: put/collect/leaderboard/support).
- [x] T11 [S] Customer-facing docs: `README.md`, `INTRODUCTION.md`, `INTRODUCTION.bbcode`, `marketing/README.md`.
- [x] T12 [S] Docs site page under `personal/documentation-site/docs/azbounty/index.md` + sidebar entry; `npm run docs:build` green.
- [x] T13 [S] AGENTS.md mandates update (AZBounty mandate block + marketing instruction).
- [x] C6 — launch assets complete (T8 photos, T9 /brag, marketing set + GIF, docs, docs-site, AGENTS mandates).
- [x] T15 [S] Obfuscation: originally shipped obfuscated; **2026-12-03 switched to open source (no obfuscation)**, plain `shadowJar` in `build/libs/`.
- [x] T14 [S] Modrinth logo: AI image gen out of credits → Pillow fallback via `tools/gen_logo.py` → `icon.png` (512×512) + `logo.png` (1536×432) at dev tree root. Built on ItsAzStudio brand (ink #0D0D0F, gold #E7B558, cream), WANTED rhombus + cream star, real `az-mark.png` composited bottom-right. Pillow-validated (ink bg, gold+cream present, corners clean, no content clipping).
