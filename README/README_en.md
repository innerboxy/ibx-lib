# ibx_lib

[简体中文](../README.md) | **English**

---

## Overview

This mod is a library: it holds the frameworks and no content of its own. Spells, summons, target selection, equipment base classes, attributes, visual effects, mob effects, creative sub-tabs and item tooltips live here, and other mods register their own spells, weapons and mobs on top of it.

### Spells

A spell is a registry entry carried by casting items (staves, tomes). Players pick one on the spell wheel and cast with right-click; mobs and bosses go through the same entry points. There are four cast types (instant, chanted, channeled, charged). Damage is computed into a snapshot at cast time and resolved on hit, and mana, cooldowns, spell resistance and crits are all handled by the framework. Three entity base classes are included: spell projectiles, areas of effect and beams.

See [Spell system](../TUTORIAL/SPELL_en.md).

### Summons

Summons are counted in slots: the owner's "Max Summons" is the total, each summon takes as many slots as its spell says, and the oldest one is dismissed when slots run out or the limit drops. All summons leave when the owner dies or logs out; friendly-fire protection, marked targets and kill credit going to the owner are automatic, and a set of AI goals for following and fighting alongside the owner is included.

See [Summons](../TUTORIAL/SUMMON_en.md).

### Target selection

A general "who / where does this hit" module: point at a mob, pick a spot or aim in a direction, with indicators drawn under the target and on the ground while casting. Friend-or-foe is judged one way across the whole mod (teams, PvP, pets and summons following their owner), and both spells and items can use it.

See [Target selection](../TUTORIAL/TARGETING_en.md).

### Equipment base classes

Item base classes for melee weapons (sword, dagger, cutlass, claymore, scythe, fist weapon, hammer, axe, double axe, spear, trident), bows, crossbows, staves, tomes, plain and two-handed shields, 3D armor, and curios; extend one and write only your own numbers and hooks. With Better Combat installed, melee weapons, staves and two-handed shields bring their attack moves by kind. Bows and crossbows resolve by attributes (ranged damage, draw time), arrow and trident damage is not blocked by hurt invulnerability (simultaneous arrows all count), two-handed shields can bash, 3D armor is drawn by GeckoLib with one model shared by a set, vanilla or other mods' armor can be given a 3D model too, armor materials can carry per-slot spell resistance, and the vanilla bow, crossbow and trident can be taken over too, and vanilla items that only stack to 16 can be raised to 64. Item rarity gets two tiers after the vanilla four: legendary (gold) and mythic (red). With Curios installed there is also an elytra slot: an elytra in it glides like one worn in the chest slot; it has 0 slots by default and mods that want it add their own. There are also set bonuses: armor, held items and curios all count as pieces, and enough pieces grant attributes and mob effects. Item classes can also override `canUseOnCooldown` so the item still responds to right-clicks while on the vanilla item cooldown.

See [Equipment base classes](../TUTORIAL/EQUIPMENT_en.md).

### Attributes

ranged damage, draw, critical strikes, armor penetration, health regeneration, heal efficiency, thorns, mana, spell power, spell resistance and penetration, max summons, mount speed and jump strength, brush speed… Every living entity has them and all are synced to the client. An attribute panel left of the inventory lists every attribute the player has; other mods can register their attributes' default order and default hiding, and get icons just by putting images at the right path.

See [Attributes](../TUTORIAL/ATTRIBUTE_en.md).

### Visual effects

Three purely visual effects with no resolution of their own: ground warnings (a circle or strip marked on the ground), block waves (surface blocks popping up like a wave) and colored fire (a different fire texture on an entity and on the screen). One call on the server; the client draws the rest. Also, invisible mobs and players hide their armor and held items too (vanilla only hides the body; the server config can switch back to vanilla).

See [Visual effects](../TUTORIAL/EFFECT_en.md).

### Mob effects

Extended versions of vanilla `addEffect` with two extra parameters, "stack" and "cap": stacking adds on top of the target's current level and keeps the longer duration; the cap is an amplifier, and leaving it out means no cap. Added to `LivingEntity` with a mixin and written as `entity.addEffect(effect, source, true, 4)`; vanilla `addEffect` is unchanged. A server config option can also modify vanilla poison: it deals damage equal to its level every 10 ticks and ignores the hurt invulnerability window (off by default).

See [Mob effects](../TUTORIAL/MOB_EFFECT_en.md).

### Creative sub-tabs

Splits the items of one creative tab into groups: a column of icons appears left of the creative inventory, clicking a group shows only its items, and clicking it again goes back to the whole tab. Swap the tab's `displayItems` for `CreativeSubTabs` and `add` one group at a time; the search tab and JEI still get every item.

See [Creative sub-tabs](../TUTORIAL/CREATIVE_TAB_en.md).

### Item tooltips

Registers tooltip lines per item, inserted right under the item name; long lines wrap automatically and keep their colors, and a part can be split off as details shown only while Shift is held. `TooltipLines` gives one shared way to write and color them: title lines for passive, active and cooldown, and colored fragments for numbers, percentages, seconds, effect names, spell names, item names, block names, entity names, biome names, dimension names and keys, with small icons before attribute, effect, spell, item and block names. Call `ItemTooltips.register` from your client entry.

See [Item tooltips](../TUTORIAL/TOOLTIP_en.md).

---

## Documentation

| Document | Contents |
| --- | --- |
| [Spell system](../TUTORIAL/SPELL_en.md) | Registering spells, the cast flow, spell containers, spell damage, mana, spell entity base classes, events |
| [Summons](../TUTORIAL/SUMMON_en.md) | `SummonApi`, slots and lifetime, the `Summoned` interface, AI goals, events |
| [Target selection](../TUTORIAL/TARGETING_en.md) | `TargetApi`, factions, targeting declarations, pick timing, casting indicators, using it in spells and items |
| [Equipment base classes](../TUTORIAL/EQUIPMENT_en.md) | Base classes for melee, bows and crossbows, implements, shields, 3D armor and curios; `RangedWeaponApi`, `ShieldApi`; automatic item tags; item counters and stages (`ItemCounters`, `ItemStages`); set bonuses; right-clicking while on cooldown |
| [Attributes](../TUTORIAL/ATTRIBUTE_en.md) | Attribute list, damage and healing order, `CriticalStrikeApi`, attribute types, the attribute panel |
| [Visual effects](../TUTORIAL/EFFECT_en.md) | `GroundWarnings`, `BlockWave`, `CustomFire`, `ScreenShake`, `GroundFinder` |
| [Mob effects](../TUTORIAL/MOB_EFFECT_en.md) | Stackable, capped `addEffect`, `IbxEffectTarget`, interface injection setup, modifying vanilla poison |
| [Creative sub-tabs](../TUTORIAL/CREATIVE_TAB_en.md) | `CreativeSubTabs`, grouping rules |
| [Item tooltips](../TUTORIAL/TOOLTIP_en.md) | `ItemTooltips`, `TooltipLines`, Shift-folded details, colors |
| [Configuration](../TUTORIAL/CONFIG_en.md) | Server config, startup config, client config |
| [Commands](../TUTORIAL/COMMAND_en.md) | `/ibx mana`, `spell`, `summon` |

---

## Dependencies

| Mod | Type | Notes |
| --- | --- | --- |
| NeoForge `26.1.2.112+` | **Required** | — |
| Minecraft `26.1.2` | **Required** | — |
| [GeckoLib](https://modrinth.com/mod/geckolib) `5.5.2+` | Optional | Used only by 3D-model spell projectiles `GeoSpellProjectile`, the 3D armor class `IbxGeoArmorItem`, `GeoArmorSwaps` (giving existing armor a 3D model) and their renderers; mods that use these must require it themselves |
| [Player Animation Library](https://modrinth.com/mod/player-animation-library) `1.2.6+` | Optional (client) | Adds player animations for casting, guarding and shield bashing; without it the arms just don't move. While it plays a first-person animation, 3D armor is hidden the way it hides vanilla armor |
| [Curios API](https://modrinth.com/mod/curios) `15.0.0+` | Optional | Curio base class (right-click to equip, wear only one, permanent effects, etc.), curio trigger hooks, the elytra slot, casting items in curio slots, the attribute panel button on the curios screen; Curios' "Slot:" and "When worn as curio:" tooltip headers recolored to vanilla gray |
| [Jade](https://modrinth.com/mod/jade) | Optional | Shows spell resistance after armor in the tooltip; also shows mob effects that have no particles but show an icon (vanilla Jade only shows effects with particles; needs Jade on the server too); turns Jade's "Show Bosses" off once the first time you join a world so it doesn't duplicate boss bars |
| [MmmMmmMmmMmm](https://modrinth.com/mod/mmmmmmmmmmmm) (Target Dummy) | Optional | Ranged and spell crits show as crit numbers, and spell damage numbers get their own blue color; right-clicking a dummy with gear no longer puts it on, an empty hand opens an equipment screen instead |
| [JEI](https://modrinth.com/mod/jei) | Optional (client) | Keeps JEI's bookmark panel clear of the attribute panel, curio slots and creative sub-tabs; two-handed shields (`#c:tools/heavy_shield`) get an extra JEI info page about shield bash, and casting items and spell containers get one about casting (right-click casting, the spell wheel) |
| [InventoryHUD+](https://modrinth.com/mod/inventoryhudplus) | Optional (client) | The current-spell frame moves out of the way of its armor HUD drawn beside the hotbar |
| [Better Combat](https://modrinth.com/mod/better-combat) `3.2.2+` | Optional | Left-click attack moves for melee weapons, staves and two-handed shields; without it you get the vanilla swing |

---

## License

This mod is open-sourced under the [MIT License](../LICENSE). You are free to use, modify, and distribute the mod and its source code, or bundle it into modpacks (including commercial ones), as long as you retain the copyright and license notice.
