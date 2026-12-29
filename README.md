# Goety Finesse（诡厄巧思）

A quality-of-life addon mod for **Goety** (Minecraft 1.20.1 / Forge).

Goety Finesse restores the pre-2.5.61 wand/focus behaviour and adds several convenience features. Every change is implemented with Mixins and Forge events; the Goety jar itself is not modified.

## Features

- **Classic wand/focus behaviour** — focus is stored in the wand's own internal slot; focus reservation from the inventory/bag is disabled. Controlled by `[focusRevert] restoreVanilla` (default `false`); set it to `true` to restore Goety's 2.5.61+ focus-reservation behaviour.
- **Focus Bag Storage UI** — press `Z` to open the old wand screen renamed "Focus Bag Storage" (储存聚晶包). The held wand stores a Focus Bag / Focus Pack, and that bag becomes the preferred bag for all wands.
- **Hunt & Wight HUD alerts** — players wearing the Alarming Charm get a configurable countdown above the hotbar before an Illager hunt, and a position hint when a Wight spawns near them. Disable either option in `[alerts]` (`enableHuntWarning` / `enableWightHint`) to restore Goety's original Alarming Charm behaviour.
- **Tesseract enchantments** — four Esoteric Tesseract enchantments (`tesseract_capacity`, `tesseract_lightness`, `tesseract_restoration`, `tesseract_purge`); the Tesseract can be enchanted at an enchanting table.
- **Pendant of Hunger rework** — stores soul energy from player kills, feeds the wearer, and can revive the wearer before totems/the Soul Arca when charged above 80%. Wearing it also lets the wearer eat at full hunger. Liches gain an extra heal by spending pendant soul.
- **Arca Compass** — right-click a block to set a personal revive point; on death the compass teleports you there when a safe standing spot exists, otherwise falls back to the Soul Arca. Sneak-right-click clears the point. Holding the compass and right-clicking your own Soul Arca returns you to the position from which the Arca last pulled you. Config: `[arca] enableCompassRevive`, `enableReturnToLastPull` (default `true`), `compassReviveCooldownTicks`, `returnCooldownTicks` (default `0`); disabling the toggles restores Goety's original compass behaviour.
- **Taglock Kit (voodoo doll)** — shows the bound target's position above the hotbar while held; a bound owned servant carried in the inventory, held in a hand, or worn in a Curios slot swaps positions with the player on lethal damage. With no doll carried (inventory, hands and Curios), no swap triggers. Config: `[voodoo] showHud` (true), `swapCooldownTicks` (1200), `swapInvulnerabilityTicks` (20), `swapHealAmount` (1.0 health point; 2 points = 1 heart).
- **Modded container compatibility** — raiders can bind and loot any modded block entity exposing a Forge item handler (e.g. Sophisticated Storage), including Excavator and MudGolem goals, with safe splitting for stacks above 64. Taking from stack-upgraded chests is capped at one normal stack per interaction so a single servant no longer empties a huge stacked slot. When Goety Ominous is installed, its piglin servants receive the same compatibility.
- **Workstation upgrades** — a Sophisticated Storage / Sophisticated Backpacks container or a placed Traveler's Backpack block with a smelting/furnace, smoking/smoker, blasting/blast-furnace, crafting, anvil or stonecutter upgrade works as the matching workstation for Goety's furnace/crafting goals (Vindicator Chef, Crusher and, when installed, Piglin Forger).
- **Soul Candle growth** — enabled by default (`[soulCandle] enableGrowth = true`); set it to `false` to restore Goety's original constant 1 soul/tick candle behaviour. Growth: a soul candlestick continuously supplying a Necro Brazier or Brew Cauldron grows its supply by one step per 5 seconds of continuous supply (1 → 2 → 3 → 4 → 6 → 8 → 12 → 16, capped). A gap of more than 5 seconds resets growth; supply never exceeds the soul actually available in its Cursed Cage.
- **Hopper upgrade container support** — Goety hopper-accessible workstation containers (Cursed Infuser, Grim Infuser, Soul Absorber, Soul Mender, Training Dummy) expose a Forge item handler so Sophisticated Storage/Backpacks hopper upgrades can interact with them.
- **Servant explosion friendly-fire guard** — explosions caused by an owned servant (for example the Warlock Servant's Snap Fungus) no longer damage or knock back the caster, its owner, other servants of the same owner, or allies; enemy entities are unaffected.
- **Ritual site rules** — the End Ritual, Adept Nether Ritual and Expert Nether Ritual can be performed without blocks inside their matching dimension or biome (the Expert Nether Ritual in a Nether Fortress); elsewhere the usual Goety block requirements apply. The Expert Nether Ritual also requires the Adept Nether Ritual requirement to be satisfied first. Each rule has its own toggle under `[rituals]` (`endRitualInEndNoStructure`, `endRitualOutsideEnd`, `adeptNetherInNetherNoStructure`, `adeptNetherOutsideNether`, `expertNetherRequiresAdept`, `expertNetherInFortress`, `expertNetherOutsideNether`; all default `true`).
- **Whisperer / Wavewhisperer enhancement** — enabled by default (`[whisperer]`): when summoned while the owner wears Wild Robes, the Whisperer is marked upgraded for life (like the Black Beast) and adds a random second spell from the other two spells (never the same as the primary). It inherits Potency and Duration from the Whispering Focus using the same judgement as Overgrowth: Duration adds seconds to Quick Growing Vines (`1s × level`), scales Poison Quill Vines with `7 × (duration + 1)` seconds, and extends Entangle Vines by `1s × level` without increasing damage; Potency applies only to Poison Quill Vines via Goety BUFF. The empty cast is removed and the three spells renormalized to about 62.7% / 14.5% / 22.7%. Each part can be toggled with `wildRobeExtraSpell`, `focusEnchantments`, `removeEmptyCast` (all default `true`).
- **Grimoire management screen** (`[grimoire] enableScreen`, default `false`; keybind `open_grimoire`, default `X`, opens it while holding a grimoire) — the Goodwill, Grudges and Grounding grimoires open a custom two-page book screen with `X` (right-clicking air can still open it only when `enableScreen=true`; right-clicking a living entity always performs Goety's original add/remove interaction and never opens the screen): remove recorded individuals/species, add species by searching name or ID, or add individual living entities from a list within 8 blocks. The species list only shows regular creatures with localised names (technical MISC entities and untranslated raw-key entries are hidden; missing names fall back to a readable registry id). The screen has an X button at the top-left and also closes on ESC or right-clicking outside the book; titles, empty-state text and paging are centred on their own pages, the two tabs split the left page into halves, and page text is drawn without shadows for clearer reading. The screen uses background art cropped from Goety's own MIT-licensed book texture, and all records are stored through Goety's `SEHelper`.
- **Necromancer, Black Beast, Drowned Necromancer & Warlock** — every feature is enabled by default: the 12-block Necromancer summon range gate is removed by default (set `[necromancer] restoreVanillaSummonRange = true` to restore Goety's original distance limit), and Black Beast uses this mod's `firstStrengthDay` / `secondStrengthDay` thresholds (default 15/30 days) without clear-sunlight suppression (set `[blackBeast] restoreVanilla = true` to restore Goety's original 50/100-day thresholds and sunlight restriction). The Drowned Necromancer timing tweaks (Trident Storm 50-tick lock matching the STORM animation, summon releasing on the cast tick, Steam Rapid Fire volley interval `steamRoundIntervalTicks` default 12 vs Goety's 18) and the Warlock redundant-buff skip can each be reverted with `restoreVanilla = true` under `[drownedNecromancer]` / `[warlock]`.
- **AAACat Eden Staff soft compatibility** — focus/focus-bag operations prepare and commit the staff's projected ItemStack.
- **Goety Ominous soft compatibility** — optional piglin servant container/loot compatibility, loaded only when Goety Ominous is present.

## Requirements

- Minecraft 1.20.1
- Forge 47.4.28 (loader `[47,)`)
- Goety 2.5.61+ (tested with Goety 2.5.62.2)
- Curios (required by Goety)

## Build

The project does not use Gradle. It is built with JDK 22 and the local Forge SRG jars via `build.ps1`:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\build.ps1
```

`build.ps1` contains local absolute paths (`C:\Program Files\Java\jdk-22`, `D:\MC\.minecraft\...`); adjust the `$JDK`, `$L` and `$mods` variables if your environment differs. The output jar is written to `dist\goety_finesse-<version>.jar`.

## Installation

Drop the built jar into your `mods` folder alongside the required mods.

## Configuration

Configuration is generated at `config\goety_finesse-common.toml`. Existing keys are kept; options are grouped by feature:

- `[focusRevert] restoreVanilla` (false) — true restores Goety's original spell-focus reservation system.
- `[alerts] enableHuntWarning` / `enableWightHint` (true); `huntWarningTicks` (1200), `wightHintTicks` (200).
- `[tesseract] tesseractEnchantability` (15).
- `[pendant] enabled` (true); `reviveEnabled` (true); `reviveSoulConsumePercent` (100); `lichExtraHealEnabled` (true); `soulCapacity` (10000); `feedSoulCost` (100); `feedHungerPoints` (2); `feedSaturationPoints` (3.0); `reviveThresholdPercent` (80); `reviveHealPercent` (30); `reviveCooldownTicks` (3600); `reviveInvulnerabilityTicks` (100); `lichExtraHealSoulCost` (50).
- `[voodoo] showHud` (true); `swapCooldownTicks` (1200); `swapInvulnerabilityTicks` (20); `swapHealAmount` (1.0).
- `[arca] enableCompassRevive` / `enableReturnToLastPull` (true); `compassReviveCooldownTicks` / `returnCooldownTicks` (0).
- `[soulCandle] enableGrowth` (true — set false for original Goety constant candle supply).
- `[rituals] endRitualInEndNoStructure`, `endRitualOutsideEnd`, `adeptNetherInNetherNoStructure`, `adeptNetherOutsideNether`, `expertNetherRequiresAdept`, `expertNetherInFortress`, `expertNetherOutsideNether` (all true).
- `[grimoire] enableScreen` (false — right-click opening disabled by default; use the `X` grimoire key).
- `[necromancer] restoreVanillaSummonRange` (false — set true to restore Goety's 12-block summon range gate).
- `[blackBeast] restoreVanilla` (false); `firstStrengthDay` (15), `secondStrengthDay` (30, only used when restoreVanilla=false; set restoreVanilla=true for Goety's 50/100-day thresholds and sunlight rule).
- `[drownedNecromancer] restoreVanilla` (false); `steamRoundIntervalTicks` (12).
- `[warlock] restoreVanilla` (false).
- `[whisperer] wildRobeExtraSpell` (true); `focusEnchantments` (true); `removeEmptyCast` (true).

## License

MIT — see [LICENSE](LICENSE) and `src\main\resources\META-INF\mods.toml`. Goety Finesse is an unofficial addon and is not affiliated with the Goety author.
