# Goety Finesse（诡厄巧思）

A quality-of-life addon mod for **Goety** (Minecraft 1.20.1 / Forge).

Goety Finesse restores the pre-2.5.61 wand/focus behaviour and adds several convenience features. Every change is implemented with Mixins and Forge events; the Goety jar itself is not modified.

## Features

- **Classic wand/focus behaviour** — focus is stored in the wand's own internal slot; focus reservation from the inventory/bag is disabled.
- **Focus Bag Storage UI** — press `Z` to open the old wand screen renamed "Focus Bag Storage" (储存聚晶包). The held wand stores a Focus Bag / Focus Pack, and that bag becomes the preferred bag for all wands.
- **Hunt & Wight HUD alerts** — players wearing the Alarming Charm get a configurable countdown above the hotbar before an Illager hunt, and a position hint when a Wight spawns near them.
- **Tesseract enchantments** — four Esoteric Tesseract enchantments (`tesseract_capacity`, `tesseract_lightness`, `tesseract_restoration`, `tesseract_purge`); the Tesseract can be enchanted at an enchanting table.
- **Pendant of Hunger rework** — stores soul energy from player kills, feeds the wearer, and can revive the wearer before totems/the Soul Arca when charged above 80%. Wearing it also lets the wearer eat at full hunger. Liches gain an extra heal by spending pendant soul.
- **Arca Compass** — right-click a block to set a personal revive point; on death the compass teleports you there when a safe standing spot exists, otherwise falls back to the Soul Arca. Sneak-right-click clears the point. Holding the compass and right-clicking your own Soul Arca returns you to the position from which the Arca last pulled you.
- **Taglock Kit (voodoo doll)** — shows the bound target's position above the hotbar while held; a bound owned servant carried in the inventory, held in a hand, or worn in a Curios slot swaps positions with the player on lethal damage. With no doll carried (inventory, hands and Curios), no swap triggers.
- **Modded container compatibility** — raiders can bind and loot any modded block entity exposing a Forge item handler (e.g. Sophisticated Storage), including Excavator and MudGolem goals, with safe splitting for stacks above 64. Taking from stack-upgraded chests is capped at one normal stack per interaction so a single servant no longer empties a huge stacked slot. When Goety Ominous is installed, its piglin servants receive the same compatibility.
- **Workstation upgrades** — a Sophisticated Storage / Sophisticated Backpacks container or a placed Traveler's Backpack block with a smelting/furnace, smoking/smoker, blasting/blast-furnace, crafting, anvil or stonecutter upgrade works as the matching workstation for Goety's furnace/crafting goals (Vindicator Chef, Crusher and, when installed, Piglin Forger).
- **Soul Candle growth** — a soul candlestick continuously supplying a Necro Brazier or Brew Cauldron grows its supply by one step per 5 seconds of continuous supply (1 → 2 → 3 → 4 → 6 → 8 → 12 → 16, capped). A gap of more than 5 seconds resets growth; supply never exceeds the soul actually available in its Cursed Cage.
- **Hopper upgrade container support** — Goety hopper-accessible workstation containers (Cursed Infuser, Grim Infuser, Soul Absorber, Soul Mender, Training Dummy) expose a Forge item handler so Sophisticated Storage/Backpacks hopper upgrades can interact with them.
- **Servant explosion friendly-fire guard** — explosions caused by an owned servant (for example the Warlock Servant's Snap Fungus) no longer damage or knock back the caster, its owner, other servants of the same owner, or allies; enemy entities are unaffected.
- **Ritual site rules** — the End Ritual, Adept Nether Ritual and Expert Nether Ritual can be performed without blocks inside their matching dimension or biome (the Expert Nether Ritual in a Nether Fortress); elsewhere the usual Goety block requirements apply. The Expert Nether Ritual also requires the Adept Nether Ritual requirement to be satisfied first.
- **Grimoire management screen** — the Goodwill, Grudges and Grounding grimoires open a custom two-page book screen when right-clicked in air (right-clicking a living entity still performs Goety's original add/remove interaction and does not open the screen): remove recorded individuals/species, add species by searching name or ID, or add individual living entities from a list within 8 blocks. The species list only shows regular creatures with localised names (technical MISC entities and untranslated raw-key entries are hidden; missing names fall back to a readable registry id). The screen has an X button at the top-left and also closes on ESC or right-clicking outside the book; titles, empty-state text and paging are centred on their own pages, the two tabs split the left page into halves, and page text is drawn without shadows for clearer reading. The screen uses background art cropped from Goety's own MIT-licensed book texture, and all records are stored through Goety's `SEHelper`.
- **Necromancer & Black Beast tweaks** — the `MoveToSummonGoal` walk-closer behaviour is disabled and the summoning spell is not limited to 12 blocks (this affects the variants using the default `summonSpells()`; `DrownedNecromancer` overrides it and does not register the walk-closer goal, but its `SummonServantSpell` still inherits the removed 12-block range gate). Black Beast strength tiers are configurable via `[blackBeast] firstStrengthDay` (default 15 days) and `secondStrengthDay` (default 30 days), and the clear-daylight sunlight restriction no longer prevents its strength effects. Drowned Necromancer tweaks: Trident Storm lock is 50 ticks (2.5 s, matching the STORM animation), summoning releases the mob on the cast tick instead of after the remaining animation, and the Steam Rapid Fire volley interval is configurable via `[drownedNecromancer] steamRoundIntervalTicks` (default 12 vs Goety's 18).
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

Configuration is generated at `config\goety_finesse-common.toml`. Available options include hunt warning lead time, wight hint duration, pendant values, voodoo doll swap cooldown/invulnerability, tesseract enchanting, Black Beast strength thresholds (`[blackBeast] firstStrengthDay` / `secondStrengthDay`), and the Drowned Necromancer Steam Rapid Fire volley interval (`[drownedNecromancer] steamRoundIntervalTicks`).

## License

MIT — see [LICENSE](LICENSE) and `src\main\resources\META-INF\mods.toml`. Goety Finesse is an unofficial addon and is not affiliated with the Goety author.
