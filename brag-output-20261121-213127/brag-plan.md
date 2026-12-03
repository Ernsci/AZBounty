# Brag Plan: AZBounty

## What is this app?
AZBounty — a free Minecraft plugin (Paper/Folia): players put bounties on other players —
rewards in diamonds, hearts, Vault money, or custom items; the killer of the target collects.

## The angle
Workflow: `/azbounty put <player> 5` (typed chat → "Bounty placed on Alice — reward: 5 diamonds")
→ collect GUI ("Target: Alice / Reward: 5 diamonds / Placer: Bob") → leaderboard
("AZBounty — Leaderboard — claimed by players:" + "ALICE — 2"). Real strings from the plugin.

## Hook (first 2-3 seconds)
Big "AZBounty" wordmark + line: "Put bounties on your players."

## Key moments (middle)
- Chat mock: "/azbounty put <player> 5" → "Bounty placed on Alice — reward: 5 diamonds." (typed)
- Collect GUI mock: items with real lores ("Target: Alice", "Reward: 5 diamonds", "Placer: Bob") appearing one by one.
- Leaderboard chat mock: "AZBounty — Leaderboard — claimed by players:" + rows "ALICE — 2", "BOB — 1".

## Outro / punchline
"AZBounty — Support Discord: https://discord.gg/MwjpYSA5jg" + v1.0.0? — keep: "AZBounty" + the support line.

## User flow worth showing (from Step 1 Q9)
put (chat) → collect (GUI) → collect.claimed message ("Collected bounty on Alice"). Show the product doing it.

## Tone
- Preset: default
- Creative direction: playful launch banner for a player-economy Minecraft plugin — chat-mock style, colors accent the UI strings.
- Interpretation: comfortable pace, 4-5 scenes, each line holds long enough to read, fast transitions.

## Format: landscape — 1920x1080
## Duration: 18s

## Visual identity (from the plugin)
- Background: #1B1815 (AZStudio dark)
- Accent: #E7B558 (brass/gold)
- Text: #EDE5D8
- Display font: Space Grotesk (bundled with AZAudit/marketing assets? use Inter from market-ads bundle — actually reuse: 'SpaceGrotesk-Bold, Inter' per market-ads; keep Space Grotesk + IBM Plex Mono like AZAudit brag)
- Display: Space Grotesk; Mono: IBM Plex Mono.

## Share copy (draft)
"AZBounty: bounties on players — put, kill, collect. The plugin is free, Paper/Folia-ready."

## Audio direction
- Role: none. The plan specified typing ticks + pops, but the delivered video has no audio (fast turnaround; SFX can be added in a v2 if Eren wants it).
- Audio: none.

## Music cue guidance
Music: none.

## Storyboard

### Scene 1 — Hook — 3s
Screen: ItsAzStudio chrome (A mark), then "AZBounty" big display type — "Put bounties on your players."
Sequential: none (two text blocks).
Audio: typing tick subtly? — no — hook with a soft pop.
Transition: clean wipe → Scene 2.

### Scene 2 — Put flow — 3.5s
Screen: terminal-ish chat mock. Types: "/azbounty put <player> 5" then Enter. Chat line slides in: "Bounty placed on Alice — reward: 5 diamonds."
Sequential: type-in of the command (real string), chat line reveal.
Audio: typing ticks on the command.
Transition: clean → Scene 3.

### Scene 3 — Collect GUI — 4s
Screen: chest GUI mock: GUI frame, then items appear one by one: "Target: Alice", "Reward: 5 diamonds", "Placer: Bob". Plus message "Collected bounty on Alice"? — hmm — GUI list: name/lore — from product: "Target: Alice" + lore "Reward: 5 diamonds" + "Placer: Bob" (collect.item-name/reward/placer).
Sequential: 3 items one by one (0.6s each).
Audio: soft pop per item.
Transition: clean → Scene 4.

### Scene 4 — Leaderboard — 4s
Screen: chat mock: "/azbounty leaderboard" types, chat lines: "AZBounty — Leaderboard — claimed by players:" then rows "ALICE — 2", "BOB — 1" (from printLeaderboard format: `leaderboard.claimed` + rows `name — count`).
Sequential: command type-in, header, 2 rows.
Audio: typing ticks + pops.
Transition: crossfade → Scene 5.

### Scene 5 — Outro — 3.5s
Screen: "AZBounty — Support Discord: https://discord.gg/MwjpYSA5jg"? — hmm — real outro strings — plus version: "v1.0.0"? — keep: "AZBounty — Support Discord: https://discord.gg/MwjpYSA5jg".
Audio: soft pop.

Music mood for this video: none.
Audio summary: typing + pops; no music; movement-matched reveals.

Scene durations: 3 + 3.5 + 4 + 4 + 3.5 = 18s ✓.
