# PIXY Custom Capes (Fabric, Minecraft 1.21.11)

Client-side cosmetic mod with exactly two capes: **Shadow Cape** and **Phantom Cape** (purple + black).
Only your own account's avatar gets the cape; no server install, no one else needs the mod.

## Build
1. Install JDK 21.
2. Check https://fabricmc.net/develop (Minecraft 1.21.11) and update `loader_version`, `loom_version`, `fabric_version` in `gradle.properties` if needed.
3. In this folder run `gradle wrapper` once (or copy the wrapper from the Fabric example mod), then `./gradlew build`.
4. Jar: `build/libs/pixy-custom-capes-1.0.0.jar`.

## Install
Put the jar and Fabric API in `.minecraft/mods`. Flashback is optional.

## Use
- Press Esc and click **PIXY Capes** (top-left), or type `/pixycapes`: equip Shadow/Phantom, unequip, live preview.
- `/pixycapes equip shadow|phantom`, `/pixycapes unequip`.
- You do not need to own a cape. Button "Elytra look" cycles: Cape only (default, wings never drawn, thin vanilla cape),
  Cape + wings while gliding, Wings only (vanilla: elytra hides the cape).

## Flashback
The cape is applied in the vanilla avatar renderer, matched by your account UUID. Flashback draws the recorded
player through that same renderer, so playback and export get the cape with no Flashback dependency. Physics
runs on game time, so pausing a replay freezes the cape and seeking resets it.

## Physics
A damped-spring model drives the vanilla cape's flap/lean/sideways-lean from walk, sprint, jump, fall, sneak and
turn motion, with sub-stepping and a clip guard. The vanilla cape is a single cuboid, so it swings and streams
like cloth but does not bend along its length.

## Textures
`assets/pixycapes/textures/cape/{shadow,phantom}.png` (64x32, nearest-neighbour as vanilla).

## WaveyCapes
Pixy supplies its cape through the player's skin (the same hook cape-provider mods use), so WaveyCapes renders it with
its own bent-cape physics. When WaveyCapes is installed Pixy's spring physics is switched off to avoid double handling.

## Elytra textures
The elytra wings use the vanilla elytra UV layout (wing box at 22,0). Outer face = (36,2), inner face = (24,2, mirrored);
the wing shape comes from transparent pixels, and the thin side faces are transparent so the wings read as flat sheets.
