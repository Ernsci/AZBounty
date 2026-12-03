# Hyperframes Composition Brief: AZBounty — Bounties on Players

## Objective
Create a short launch-style brag video for AZBounty: real chat/console strings from
the plugin (LangManager, commands), a chest-GUI mock with real lores, leaderboard lines.

## Output
- Composition directory: `Minecraft-Plugins/AZBounty/brag-output-20261121-213127/composition/`
- Rendered video: `Minecraft-Plugins/AZBounty/brag-output-20261121-213127/brag.mp4`
- Format: landscape — 1920x1080
- Duration: 18s (3 + 3.5 + 4 + 4 + 3.5)

## Source Material
- Project root: `/home/eren/Desktop/work/Minecraft-Plugins/AZBounty/`
- Product name: AZBounty
- Tagline: Put bounties on your players.
- Key copy that must appear verbatim:
  - "Put bounties on your players."
  - "/azbounty put <player> 5"
  - "Bounty placed on Alice — reward: 5 diamonds."
  - "Target: Alice" (GUI item name, collect.item-name)
  - "Reward: 5 diamonds" (collect.reward)
  - "Placer: Bob" (collect.placer)
  - "AZBounty — Leaderboard — claimed by players:" (leaderboard.claimed)
  - "ALICE — 2" (leaderboard rows: name + " — " + count)
  - "AZBounty — Support Discord: https://discord.gg/MwjpYSA5jg" (support line)

## Creative Direction
- Tone preset: default
- Hook: big wordmark "AZBounty" + "Put bounties on your players."
- Workflow: typed chat "/azbounty put <player> 5" → "Bounty placed on Alice — reward: 5 diamonds." → collect-GUI items (Target/Reward/Placer) → leaderboard lines.
- Avoid: generic SaaS language, abstract filler visuals.

## Visual Identity
- Background: #1B1815
- Text: #EDE5D8
- Accent: #E7B558
- Display font: Space Grotesk (SpaceGrotesk-Bold); Body: IBM Plex Mono (from theAZBounty? use market-ads Inter/SpaceGrotesk? — keep SpaceGrotesk + IBM Plex Mono like AZAudit brag — the fonts exist in /home/eren/.config/opencode/skills/market-ads/assets/ and in AZBounty/marketing assets? — check: /home/eren/Desktop/work/Minecraft-Plugins/AZBounty/marketing/fonts? — for the brag, embed fonts from the market-ads bundle (SpaceGrotesk-Bold, Inter) — the AZAudit brag used its own fonts — use market-ads fonts).

## Audio
- Role: sparse sound effects; no music.
- Audio: typing ticks on the chat-mock type-ins; soft pop on chat line reveals; card pop per GUI item; tick per leaderboard reveal; final soft pop.
- Audio-coupled moments: command typing, per-line reveals, GUI item reveals, leaderboard reveal.
- Music: none.

## Storyboard (see brag-plan.md)
5 scenes: Hook (3s) → Put flow (3.5s) → Collect GUI (4s) → Leaderboard (4s) → Outro (3.5s).

## Hyperframes Instructions
Same as AZAudit's brag brief: composition in `composition/`, `npx hyperframes check` gate, render `--output ../brag.mp4`, pick poster, bake frame 0, write share-copy.txt.
