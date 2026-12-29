# Equipment base classes

[简体中文](EQUIPMENT.md) | **English**

[← Back to README](../README/README_en.md)

---

## 1. Overview

This mod provides a set of item base classes. Other mods use them directly or extend them to register weapons, shields, magic implements, armor and curios. Numbers are given as constructor parameters; the shared parts (attribute modifiers, damage resolution, tags, animations) are handled by the base classes.

| What you want to make | Class to use | See |
| --- | --- | --- |
| A melee weapon (sword, dagger, cutlass, claymore, axe, spear...) | one of the kind classes in `ibx.lib.item`, such as `IbxSwordItem`, `IbxAxeItem` | [2](#2-melee-weapons) |
| A bow | `ibx.lib.item.IbxBowItem` | [3](#3-ranged-weapons) |
| A crossbow | `ibx.lib.item.IbxCrossbowItem` | [3](#3-ranged-weapons) |
| A tome | `ibx.lib.item.IbxTomeItem` | [5](#5-magic-implements) |
| A staff | `ibx.lib.item.IbxStaffItem` | [5](#5-magic-implements) |
| Another kind of magic implement | extend `ibx.lib.item.general.IbxMagicWeaponItem` | [5](#5-magic-implements) |
| A plain shield (one-handed, blocks only) | `ibx.lib.item.IbxShieldItem` | [6](#6-shields) |
| A two-handed shield (normal attacks and shield bash) | `ibx.lib.item.IbxHeavyShieldItem` | [6](#6-shields) |
| 3D armor (worn look drawn by GeckoLib) | `ibx.lib.item.IbxGeoArmorItem` | [7](#7-3d-armor) |
| Give vanilla or other mods' armor a 3D model | `ibx.lib.client.GeoArmorSwaps` | [7](#giving-existing-armor-a-3d-model) |
| Armor material with spell resistance | `ibx.lib.item.general.IbxArmorMaterial` | [7](#armor-material) |
| Attributes beyond the material on an armor piece | `ibx.lib.item.general.IbxArmorProperties` | [7](#armor-item-properties) |
| A curio (wear only one, permanent effects, enderman mask, kept on death...) | `ibx.lib.item.IbxCurioItem` | [8](#8-curios) |
| A curio that triggers on attacks, hits, kills or casts | extend `IbxCurioItem` and override `ibx.lib.item.general.CurioTriggers` methods | [8](#trigger-hooks) |
| Elytra that also glide from a curio slot | add slots to the Curios slot `elytra` (0 by default) | [8](#elytra-slot) |
| Set bonuses (armor, held items and curios counted as pieces) | `ibx.lib.gearset.GearSet`, `GearSets` | [11](#11-gear-sets) |
| The legendary and mythic rarity tiers | `ibx.lib.item.general.IbxRarities` | [10](#rarity) |
| Keep counts on an item (how many it swallowed, which hit of a combo...) | `ibx.lib.item.component.ItemCounters` | [10](#item-counters) |
| Stages on an item (upgrade level, current form, awakened or not) | `ibx.lib.item.component.ItemStages` | [10](#item-stages) |
| Attributes that follow stages | `ibx.lib.item.component.ItemStateAttributes` | [10](#attributes-that-follow-stages) |
| Right-clicking an item while it is on cooldown | override `canUseOnCooldown` of `Item` (`ibx.lib.item.general.CooldownUsable`) | [12](#12-right-clicking-while-on-cooldown) |
| A damage type for ranged attacks that are not arrows (bullets, throwing knives...) | `ibx.lib.registry.RangedDamageTypeRegistry` | [3](#ranged-damage-types) |
| Telling whether a hit is melee | the damage type tag `TagRegistry.IS_MELEE` | [2](#melee-damage-types) |

- **Registration is the same for all**: `Item.Properties` must carry the item id before an item can be constructed, so register with `DeferredRegister.Items#registerItem` and use the `Properties` passed into the factory; rarity, fire resistance and so on are set on it too.
- **Numbers go on the main hand**: the base classes bake their numbers into main-hand attribute modifiers with a "base id", so the tooltip shows them as the dark green merged line vanilla swords use (e.g. "8 Ranged Damage").
- **Extra passive attributes are written the usual way**: attribute modifiers you give with `attributes(...)` on the `Properties` at registration are merged with the base class's own, after them, and neither replaces the other (armor is the exception: use `add` on `IbxArmorProperties`, see [7](#armor-item-properties)). Writing the same attribute, modifier id and slot twice is an error at load time. When writing your own item base class that adds modifiers, call `ibx.lib.item.general.IbxAttributeModifiers.add(properties, modifiers)` before passing `properties` to the parent; to wrap a vanilla setup that replaces all attributes, such as `sword()`, use `IbxAttributeModifiers.keeping(properties, p -> p.sword(...))`.
- **Left-click moves come with the class**: with Better Combat installed, melee weapons, staves and two-handed shields bring their attack moves by kind; no `weapon_attributes` file to write (see [2](#hand-models-and-left-click-moves)).
- **Tags are added automatically**: items join common tags according to their base class; nothing to write in data (see [9](#9-automatic-item-tags)). 3D armor is the exception.
- **Usable as they are**: for plain equipment just `new` the base class; extend it and override the relevant methods only when the item has its own mechanics.

Not covered here:

- The full attribute list and the order of damage resolution: see [Attributes](ATTRIBUTE_en.md).
- Spells, the casting flow and mana: see [Spell system](SPELL_en.md).
- Targeting (factions and the fan shape used by the shield bash): see [Targeting](TARGETING_en.md).
- Config option details: see [Configuration](CONFIG_en.md).

---

## 2. Melee weapons

Melee weapons are split into one class per kind, all in the `ibx.lib.item` package and all extending `ibx.lib.item.general.IbxMeleeWeaponItem` (abstract, not usable directly). Plain weapons use the kind class directly; weapons with their own mechanics (bonus damage on hit, special actions) extend the kind class and put them in the subclass.

| Class | Kind | Vanilla rules | Left-click moves (Better Combat preset) | Kind tag |
| --- | --- | --- | --- | --- |
| `IbxSwordItem` | Sword | Sword | `bettercombat:sword`: one-handed, left and right slashes, a stab | `#c:tools/sword`, `#ibx_lib:enchantable/sword` |
| `IbxDaggerItem` | Dagger | Sword | `bettercombat:dagger`: one-handed, range -0.5; an extra two-handed stab when dual-wielding two | `#c:tools/dagger`, `#ibx_lib:enchantable/dagger` |
| `IbxCutlassItem` | Cutlass | Sword | `bettercombat:cutlass`: one-handed, left and right slashes, range -0.25 | `#c:tools/cutlass`, `#ibx_lib:enchantable/cutlass` |
| `IbxClaymoreItem` | Claymore | Sword | `bettercombat:claymore`: two-handed, slash, stab, slam | `#c:tools/claymore`, `#ibx_lib:enchantable/claymore` |
| `IbxScytheItem` | Scythe | Sword | `bettercombat:scythe`: two-handed, left and right sweeps, range +0.5 | `#c:tools/scythe`, `#ibx_lib:enchantable/scythe` |
| `IbxFistItem` | Fist weapon | Sword | `bettercombat:fist`: one-handed, punch, range -0.75 | `#c:tools/fist`, `#ibx_lib:enchantable/fist` |
| `IbxHammerItem` | Hammer | Sword, and disables shields | `bettercombat:hammer`: two-handed, slam | `#c:tools/hammer`, `#ibx_lib:enchantable/hammer` |
| `IbxAxeItem` | Axe | Axe | `bettercombat:axe`: one-handed, left and right slashes | `#c:tools/axe`, `#ibx_lib:enchantable/axe` |
| `IbxDoubleAxeItem` | Double axe (a subclass of the axe) | Axe | `bettercombat:double_axe`: two-handed, slash, spin | `#c:tools/axe`, `#c:tools/double_axe`, `#ibx_lib:enchantable/axe`, `#ibx_lib:enchantable/double_axe` |
| `IbxSpearItem` | Spear | Spear | `bettercombat:spear`: two-handed, stab, range +1 | `#c:tools/spear`, `#ibx_lib:enchantable/spear` |
| `IbxTridentItem` | Trident | Trident | `bettercombat:trident`: one-handed, stab | `#c:tools/trident`, `#c:tools/ranged_weapon`, `#ibx_lib:enchantable/trident` |

The four sets of vanilla rules:

- **Sword** (`Properties#sword`): cuts cobwebs and bamboo fast; loses 1 durability per attack; cannot disable shields.
- **Axe** (`Properties#axe`): mines axe blocks at the material's speed, and blocks above its tier drop nothing; loses 2 durability per attack and 1 per block mined; a hit on someone raising a shield disables it for 5 seconds. Right-clicking a block works like the vanilla axe: it tries stripping, scraping and waxing off in that order and loses 1 durability on success; it does nothing while the off hand holds something that can block and you are not sneaking, so the right-click raises the shield instead.
- **Spear** (`Properties#spear`): left-click stabs and can hit several targets in a line, with a longer reach than a sword, and only once the attack bar is full; holding right-click charges, with damage from the relative speed of the wielder and the target, and when fast enough it also knocks back and dismounts riders. Attack damage is only the material's bonus with no damage base, and attack speed comes from how long one stab takes.
- **Trident** (vanilla has no `Properties#trident`, so `IbxTridentItem` sets the components itself after the vanilla trident): loses 1 durability per attack; cannot disable shields; does not break blocks in creative mode. Besides attack damage and attack speed, the main hand also gets a ranged damage modifier; hold right-click and release to throw it, or dash with Riptide. See [Trident](#trident).

The hammer changes one thing on top of the sword rules: a hit on someone raising a shield disables it for `IbxHammerItem.DISABLE_BLOCKING_SECONDS` (5) seconds, like the vanilla axe.

Every kind: the material gives durability, repair items and enchantability; attack damage and attack speed go on the main hand with vanilla's base ids, shown as the dark green merged line in the tooltip; automatically in `#c:tools`, `#c:tools/melee_weapon` and the kind tag above.

> Items are not added to vanilla's `#minecraft:swords`, `#minecraft:axes` or `#minecraft:spears` automatically.
>
> All eleven melee kinds also join this mod's enchantable tags automatically, so they can take the enchantments of a vanilla sword, axe, spear or trident (hammers and fist weapons without Sweeping Edge). This mod's data adds each of these tags to the matching vanilla `#minecraft:enchantable/*` tags:
>
> | Tag | Class added automatically | Vanilla tags it is added to | Enchantments |
> | --- | --- | --- | --- |
> | `#ibx_lib:enchantable/sword` | `IbxSwordItem` (the data also lists `#minecraft:swords`) | `sweeping`, `melee_weapon`, `durability` | Sweeping Edge, Sharpness, Smite, Bane of Arthropods, Knockback, Looting, Fire Aspect, Unbreaking, Mending, Curse of Vanishing |
> | `#ibx_lib:enchantable/dagger` | `IbxDaggerItem` | `sweeping`, `melee_weapon`, `durability` | Same as the sword |
> | `#ibx_lib:enchantable/cutlass` | `IbxCutlassItem` | `sweeping`, `melee_weapon`, `durability` | Same as the sword |
> | `#ibx_lib:enchantable/claymore` | `IbxClaymoreItem` | `sweeping`, `melee_weapon`, `durability` | Same as the sword |
> | `#ibx_lib:enchantable/scythe` | `IbxScytheItem` | `sweeping`, `melee_weapon`, `durability` | Same as the sword |
> | `#ibx_lib:enchantable/hammer` | `IbxHammerItem` | `melee_weapon`, `durability` | Same as the sword, without Sweeping Edge |
> | `#ibx_lib:enchantable/fist` | `IbxFistItem` | `melee_weapon`, `durability` | Same as the sword, without Sweeping Edge |
> | `#ibx_lib:enchantable/axe` | `IbxAxeItem`, double axes included (the data also lists `#minecraft:axes`) | `sharp_weapon`, `mining`, `mining_loot`, `durability` | Sharpness, Smite, Bane of Arthropods, Efficiency, Fortune, Silk Touch, Unbreaking, Mending, Curse of Vanishing |
> | `#ibx_lib:enchantable/double_axe` | `IbxDoubleAxeItem` | `sharp_weapon`, `mining`, `mining_loot`, `durability` | Same as the axe |
> | `#ibx_lib:enchantable/spear` | `IbxSpearItem` (the data also lists `#minecraft:spears`) | `lunge`, `melee_weapon`, `durability` | Lunge, Sharpness, Smite, Bane of Arthropods, Knockback, Looting, Fire Aspect, Unbreaking, Mending, Curse of Vanishing |
> | `#ibx_lib:enchantable/trident` | `IbxTridentItem` (the data also lists the vanilla trident) | `trident`, `durability` | Loyalty, Riptide, Channeling, Impaling, Unbreaking, Mending, Curse of Vanishing |
>
> To give another item these enchantments, add it to the matching tag in your own data.

### Constructor parameters

Every kind except the spear and the trident takes `(properties, material, attackDamage, attackSpeed)`:

| Parameter | Type | Description |
| --- | --- | --- |
| `properties` | `Item.Properties` | The one passed into the registration factory. Durability comes from the material; no need to set it. |
| `material` | `ToolMaterial` | Durability, repair items, enchantability; its bonus is added to attack damage. The axe also uses its mining speed and tier. |
| `attackDamage` | `float` | Damage base. Displayed attack damage = this + material bonus + 1 for the bare hand. |
| `attackSpeed` | `float` | Attack speed base. Displayed attack speed = this + the player's 4. |

The spear's parameters match vanilla's `Properties#spear`; all times are in seconds:

| Constructor | Description |
| --- | --- |
| `IbxSpearItem(properties, material)` | The other nine numbers are the vanilla iron spear's (the `BASELINE_*` constants). |
| `IbxSpearItem(properties, material, attackDuration, damageMultiplier, delay, dismountTime, dismountThreshold, knockbackTime, knockbackThreshold, damageTime, damageThreshold)` | All parameters. |

| Parameter | Description |
| --- | --- |
| `attackDuration` | How long one left-click stab takes. Attack speed = 1 ÷ this, and the stab animation plays for this long. |
| `damageMultiplier` | Damage multiplier of the charge: damage = the wielder's base attack damage (1 for a player) + relative speed × this (rounded down). |
| `delay` | How long right-click must be held before the charge takes effect. |
| `dismountTime` / `dismountThreshold` | For this long after it takes effect, the charge dismounts riders while the wielder's speed is at least the threshold. |
| `knockbackTime` / `knockbackThreshold` | For this long after it takes effect, the charge knocks back while the wielder's speed is at least the threshold. |
| `damageTime` / `damageThreshold` | For this long after it takes effect, the charge deals damage while the relative speed is at least the threshold; after that this charge is over. |

The trident takes two more after those four, `IbxTridentItem(properties, material, attackDamage, attackSpeed, rangedDamage, thrownType)`; see [Trident](#trident).

The kind classes have no hooks of their own (apart from the axe's right-click); to add mechanics, override `Item` methods.

```java
public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("examplemod");

// shows 4 attack damage (1 + iron's 2 + bare hand 1), 2 attack speed
public static final DeferredItem<IbxDaggerItem> IRON_DIRK = ITEMS.registerItem("iron_dirk",
        p -> new IbxDaggerItem(p, ToolMaterial.IRON, 1.0F, -2.0F));

// the vanilla iron spear's numbers
public static final DeferredItem<IbxSpearItem> IRON_PIKE = ITEMS.registerItem("iron_pike",
        p -> new IbxSpearItem(p, ToolMaterial.IRON));
```

### Hand models and left-click moves

The in-hand display depends on the kind of weapon and is given in resources, not in the item class. This mod ships some generic hand models. All but the two trident ones have `minecraft:item/handheld` as parent and change the first- and third-person display for both hands; the texture goes in `layer0`:

| Model | For |
| --- | --- |
| `ibx_lib:item/dagger_in_hand` | Daggers |
| `ibx_lib:item/cutlass_in_hand` | Cutlasses |
| `ibx_lib:item/claymore_in_hand` | Claymores. Scaled up to 1.7x in hand at a two-handed angle; the dropped-item display is changed too (slightly smaller, raised). |
| `ibx_lib:item/hammer_in_hand` | Hammers. Same angle as the vanilla handheld, scaled up to 1.275x (1.02x in first person). |
| `ibx_lib:item/double_axe_in_hand` | Double axes. Tilted up in third person and scaled up to 1.25x (thickness unchanged), scaled down to 0.85x in first person; the dropped-item display is changed too (raised, 0.94x). |
| `ibx_lib:item/scythe_in_hand` | Scythes and other long-hafted weapons. Held upright by the haft, scaled up to 2.125x in third person; the dropped-item display is changed too. Made for a long 32×32 texture; for the inventory icon see below. |
| `ibx_lib:item/trident_in_hand` | Tridents, while just held. Its parent is `minecraft:item/generated`, made for a diagonal flat texture (tip in the top-right corner): held level with the tip pointing forward, scaled up to 1.7x in third person with half the thickness. Paired with the next one; see [Trident](#trident). |
| `ibx_lib:item/trident_throwing` | Tridents, while raised to throw. Same parent and texture layout as above; in third person the trident is flipped over and held up. |

`assets/examplemod/models/item/iron_dirk.json`:

```json
{
  "parent": "ibx_lib:item/dagger_in_hand",
  "textures": {
    "layer0": "examplemod:item/iron_dirk"
  }
}
```

A long-hafted weapon usually has two textures: a long one in hand and a small 16×16 icon in the inventory. Make two models and pick one by display context in the item model definition (the same way as the vanilla spear). The icon model `examplemod:item/iron_scythe` uses `minecraft:item/generated` as parent, the hand model `examplemod:item/iron_scythe_in_hand` uses `ibx_lib:item/scythe_in_hand`; `assets/examplemod/items/iron_scythe.json`:

```json
{
  "model": {
    "type": "minecraft:select",
    "property": "minecraft:display_context",
    "cases": [
      {
        "when": ["gui", "ground", "fixed", "on_shelf"],
        "model": {
          "type": "minecraft:model",
          "model": "examplemod:item/iron_scythe"
        }
      }
    ],
    "fallback": {
      "type": "minecraft:model",
      "model": "examplemod:item/iron_scythe_in_hand"
    }
  }
}
```

**Left-click moves** are left to Better Combat (this mod does not depend on it or reference its classes; without it you get the vanilla swing). With it installed, the kind classes write the preset from the table above into the item's default component `bettercombat:preset_id`, so no weapon needs its own `weapon_attributes` file; a `data/<namespace>/weapon_attributes/<item>.json` keyed by the item id no longer applies either.

To change the moves, call `ibx.lib.compat.BetterCombatCompat.preset(properties, preset id)` once on the `Properties` passed in at registration; the kind then no longer sets its default:

```java
// sword rules, katana moves
public static final DeferredItem<IbxSwordItem> IRON_KATANA = ITEMS.registerItem("iron_katana",
        p -> new IbxSwordItem(BetterCombatCompat.preset(p, BetterCombatCompat.builtin("katana")), ToolMaterial.IRON, 3.0F, -2.4F));
```

`BetterCombatCompat.builtin(name)` gives the id of a preset Better Combat ships; a preset file you write yourself, `data/examplemod/weapon_attributes/my_blade.json`, has the id `examplemod:my_blade`.

### Trident

`IbxTridentItem` can be used in melee and thrown with right-click, and handles like the vanilla trident. Vanilla has no `Properties#trident`, so it sets the rules itself: the material gives durability, repair items, enchantability and a damage bonus; it loses 1 durability per attack, cannot disable shields and does not break blocks in creative mode; attack damage and attack speed go on the main hand, plus a ranged damage modifier (id `ibx_lib:base_ranged_damage`), all shown as dark green merged lines in the tooltip.

| Parameter | Type | Description |
| --- | --- | --- |
| `properties` | `Item.Properties` | The one passed into the registration factory. |
| `material` | `ToolMaterial` | Durability, repair items, enchantability; its bonus is added to attack damage. |
| `attackDamage` | `float` | Damage base. Displayed attack damage = this + material bonus + 1 for the bare hand. |
| `attackSpeed` | `float` | Attack speed base. Displayed attack speed = this + the player's 4. |
| `rangedDamage` | `float` | Ranged damage: the damage of a thrown hit. |
| `thrownType` | `Supplier<? extends EntityType<? extends IbxThrownTrident>>` | The entity type that gets thrown. Required. |

The vanilla trident's numbers are damage base 8, attack speed base -2.9 and ranged damage 8 (showing 9 attack damage and 1.1 attack speed). The damage base 8 is for a material with no bonus; subtract the material's bonus if it has one, for example 6 with iron.

**Throwing with right-click**:

- Hold right-click for at least `IbxTridentItem.THROW_THRESHOLD_TIME` (10) ticks, then release to throw, at an initial speed of `THROW_POWER` (2.5), as in vanilla. The raised pose follows the vanilla trident's use animation.
- Main hand only: ranged damage is only on the main hand, and right-clicking in the off hand simply fails.
- Each throw costs 1 durability; with only 1 durability left it cannot be thrown.
- With Riptide it is not thrown but dashes instead: only in water or rain, and not while riding, as in vanilla.
- In creative mode the trident in hand is not used up, and the thrown one can only be picked up by a creative-mode player.

**Damage of a throw**:

- The damage is the thrower's ranged damage at the moment of the throw (`RangedWeaponApi.getRangedDamage`), so gear that adds ranged damage also works on throws; the crit is rolled once on release from the thrower's crit chance.
- On hit the trident's enchantments (Impaling) apply first, then the same hit resolution as this mod's arrows (crit multiplier, difficulty scaling; see [Attributes](ATTRIBUTE_en.md)). The damage type is vanilla's `minecraft:trident`.
- It hits a single target and drops after the hit; it does not slow down in water; only its owner can pick it up, and what comes back is the very trident that was thrown (enchantments and durability included).

**Enchantments**: it joins `#ibx_lib:enchantable/trident` automatically and can take every vanilla trident enchantment: Loyalty, Riptide, Channeling and Impaling, plus Unbreaking, Mending and Curse of Vanishing. The vanilla Channeling data only recognises the `minecraft:trident` entity type, so `IbxThrownTrident` adds Channeling in code under the vanilla conditions: during a thunderstorm, hitting a mob under open sky, or landing in a lightning rod under open sky, calls down a lightning bolt.

**Left-click moves**: Better Combat's `bettercombat:trident` (one-handed stab).

**Entity type**: every trident needs an entity type of its own, registered by your mod; that is what gets thrown. Plain `ibx.lib.entity.IbxThrownTrident` is enough; `IbxThrownTrident.type(factory)` gives an entity type builder with the vanilla trident's size, tracking range and update interval.

```java
public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, "examplemod");
public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("examplemod");

// the thrown entity: the base class directly, or your own subclass
public static final DeferredHolder<EntityType<?>, EntityType<IbxThrownTrident>> IRON_TRIDENT_ENTITY = ENTITIES.register("iron_trident",
        key -> IbxThrownTrident.type(IbxThrownTrident::new).build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

// shows 9 attack damage (6 + iron's 2 + bare hand 1), 1.1 attack speed, 8 ranged damage, like the vanilla trident
public static final DeferredItem<IbxTridentItem> IRON_TRIDENT = ITEMS.registerItem("iron_trident",
        p -> new IbxTridentItem(p, ToolMaterial.IRON, 6.0F, -2.9F, 8.0F, IRON_TRIDENT_ENTITY));
```

On the client, register the renderer `ibx.lib.client.renderer.IbxThrownTridentRenderer` for the entity type in `EntityRenderersEvent.RegisterRenderers`:

```java
event.registerEntityRenderer(ExampleEntities.IRON_TRIDENT_ENTITY.get(), IbxThrownTridentRenderer::new);
```

The renderer draws the thrown trident's own item model with the tip along the flight direction, and the enchantment glint follows the item. The model is resolved with `ItemDisplayContext.NONE`, which goes to the `fallback` of the item model definition below and so gets the hand model. By default it is posed as a diagonal flat texture, at the third-person in-hand size (`IbxThrownTridentRenderer.DEFAULT_SCALE`, 1.7x with half the thickness); for another size use `new IbxThrownTridentRenderer<>(ctx, scale)`.

**Resource files**: the hand models share one diagonal long texture (tip in the top-right corner, butt in the bottom-left), and the inventory has its own small icon:

| Model | Parent |
| --- | --- |
| `examplemod:item/iron_trident` | `minecraft:item/generated` (the small inventory icon) |
| `examplemod:item/iron_trident_in_hand` | `ibx_lib:item/trident_in_hand` |
| `examplemod:item/iron_trident_throwing` | `ibx_lib:item/trident_throwing` |

`assets/examplemod/models/item/iron_trident_in_hand.json` (`iron_trident_throwing.json` only changes the parent):

```json
{
  "parent": "ibx_lib:item/trident_in_hand",
  "textures": {
    "layer0": "examplemod:item/iron_trident_in_hand"
  }
}
```

The item model definition picks the icon or the hand model by display context, and the hand model is then picked by whether the item is being used (`minecraft:using_item`): held level or raised to throw, like the vanilla trident. `assets/examplemod/items/iron_trident.json`:

```json
{
  "model": {
    "type": "minecraft:select",
    "property": "minecraft:display_context",
    "cases": [
      {
        "when": ["gui", "ground", "fixed", "on_shelf"],
        "model": {
          "type": "minecraft:model",
          "model": "examplemod:item/iron_trident"
        }
      }
    ],
    "fallback": {
      "type": "minecraft:condition",
      "property": "minecraft:using_item",
      "on_true": {
        "type": "minecraft:model",
        "model": "examplemod:item/iron_trident_throwing"
      },
      "on_false": {
        "type": "minecraft:model",
        "model": "examplemod:item/iron_trident_in_hand"
      }
    }
  }
}
```

**Hooks for subclasses**:

| Method | Description |
| --- | --- |
| `IbxTridentItem#onThrow(level, thrower, thrown, trident)` | Called before the throw (server side, `protected`). `trident` already has its position, owner, ranged damage and crit set but is not in the world yet; you can change its damage (`IbxThrownTrident#setRangedDamage`) or attach data to it. `thrown` is the one split off from the hand, with the durability already taken. |
| `IbxTridentItem#onThrownHit(level, trident, target, source)` | Called after a thrown trident hits a living entity and deals damage (server side), once the enchantments' on-hit effects have run. |

- To change the flight or the hit itself, extend `IbxThrownTrident`. The subclass keeps the `(EntityType, Level)` constructor (the item creates it from the entity type, then calls `initThrown`), and is registered with `IbxThrownTrident.type(MyThrownTrident::new)`.
- If the hand model is not a diagonal flat texture (a 3D model, or a tip pointing another way), extend `IbxThrownTridentRenderer` and override `applyModelPose(poseStack)`: when it is called, +X is the flight direction and the origin is the entity's position; pose the model with its tip along +X.

### Making a new kind

Extend `IbxMeleeWeaponItem` and hand it two things in the constructor: the rules this kind of weapon is set up with (`setup`) and its default left-click moves (`preset`).

```java
public class RapierItem extends IbxMeleeWeaponItem {
    public RapierItem(Item.Properties properties, ToolMaterial material, float attackDamage, float attackSpeed) {
        super(properties, p -> p.sword(material, attackDamage, attackSpeed), BetterCombatCompat.builtin("rapier"));
    }
}
```

- `setup` uses vanilla's `sword` / `axe` / `spear` and can change more components after that (the hammer replaces the `weapon` component after `sword` with one that disables shields). Passive attributes given at registration are merged with what `setup` writes by the base class.
- With a `null` `preset` no preset is set, and Better Combat picks the moves from the item id by itself (it recognises ids containing words such as `sword`, `axe` and `spear`).

### Melee damage types

The damage type tag `#ibx_lib:is_melee` (key `TagRegistry.IS_MELEE`) marks melee damage. Its data holds vanilla `minecraft:player_attack` (player attacks), `mob_attack` and `mob_attack_no_aggro` (mob attacks), `sting` (bee stings), `mace_smash` (mace smash attacks) and `spear` (spears). To check "is this melee", use `source.is(TagRegistry.IS_MELEE)`. Vanilla `#minecraft:panic_causes` includes it, so animals hit in melee panic and flee (including `mob_attack_no_aggro` from vanilla goat rams, which didn't cause panic before). The thorns trigger tag `#ibx_lib:triggers_thorns` includes it too, so all melee triggers thorns by default (see [Attributes](ATTRIBUTE_en.md)).

- Vanilla mobs' area attacks also use `mob_attack` (the ravager's roar, the ender dragon's wings and so on), so they count as melee too.
- To add your own melee damage type (including one a weapon switches to with the `minecraft:damage_type` component), add it to `data/ibx_lib/tags/damage_type/is_melee.json` (`"replace": false`).

---

## 3. Ranged weapons

Bows and crossbows extend the vanilla `BowItem` / `CrossbowItem`; what they share goes through the interface `ibx.lib.item.general.IbxRangedWeaponItem` and `ibx.lib.api.RangedWeaponApi`.

**Both have**:

- **Damage separate from arrow speed**: at the moment of firing the damage is computed and written onto the arrow (the damage snapshot); on hit it replaces the vanilla damage. Bow = the shooter's ranged damage × charge percent; crossbow = the shooter's ranged damage. Arrow speed only affects the trajectory, not the damage.
- **Draw time follows attributes**: ticks to full draw / to load = draw time (`ibx_lib:draw_time`) ÷ draw speed (`ibx_lib:draw_speed`) × 20, at least 1 tick.
- **Critical hits**: rolled once on the server when firing, by the shooter's critical chance. The result is stored in the arrow's vanilla crit flag (so the vanilla crit particles appear); the damage multiplier is applied on hit.
- **Ranged damage and draw time on the main hand**: modifier ids `ibx_lib:base_ranged_damage` and `ibx_lib:base_draw_time`, shown as dark green merged lines.
- **Main hand only**: the modifiers are main-hand only, and right-clicking with the off hand simply fails.
- **Auto fire**: a stack with the `ibx_lib:auto_fire` component releases by itself at full draw (see [Auto fire](#auto-fire) below).
- **Simultaneous arrows all count**: arrow and trident damage is not blocked by hurt invulnerability (see [Ranged damage types](#ranged-damage-types) below).
- **Tags**: automatically in `#c:tools` and `#c:tools/ranged_weapon`; bows also in `#c:tools/bow` and `#ibx_lib:enchantable/bow` (so they can take Power, Punch, Flame and Infinity), crossbows also in `#c:tools/crossbow` and `#ibx_lib:enchantable/crossbow` (so they can take Multishot, Piercing and Quick Charge). Their data lists the vanilla bow and crossbow respectively, and this mod's data adds these two tags to the vanilla `#minecraft:enchantable/bow` and `#minecraft:enchantable/crossbow` respectively, and both to `enchantable/durability`; to give another item these enchantments, add it to the matching tag in your own data.

For the attribute definitions and the resolution steps on hit, see [Attributes](ATTRIBUTE_en.md).

### Bow: IbxBowItem

| Constructor | Description |
| --- | --- |
| `IbxBowItem(properties, rangedDamage, drawTime)` | Baseline arrow speed; ammo is any arrow (`#minecraft:arrows`). |
| `IbxBowItem(properties, rangedDamage, drawTime, arrowVelocity)` | Ammo is any arrow. |
| `IbxBowItem(properties, rangedDamage, drawTime, arrowVelocity, ammo)` | All parameters. |

| Parameter | Type | Description |
| --- | --- | --- |
| `properties` | `Item.Properties` | The one passed into the registration factory. **Set durability yourself** (vanilla bow: 384); without it the item never takes damage. |
| `rangedDamage` | `float` | Ranged damage (at full draw). |
| `drawTime` | `float` | Seconds to full draw; values not above 0 use `BASELINE_DRAW_TIME` (1.0). |
| `arrowVelocity` | `float` | Initial speed at full draw; values not above 0 use `BASELINE_ARROW_VELOCITY` (3.0). |
| `ammo` | `Predicate<ItemStack>` | Ammo predicate, `ARROW_ONLY` by default. Custom ammo items must extend `ArrowItem`, otherwise they are shot as plain arrows. |

Behaviour:

- Charge percent is linear: ticks drawn ÷ full-draw ticks, capped at 1.
- Actual arrow speed = `getArrowVelocity` × charge percent.
- Below `getMinCharge` (default `MIN_CHARGE` = 0.1) nothing is fired and nothing is consumed.
- NeoForge's `ArrowLooseEvent` fires before the shot as usual.

Overridable methods:

| Method | Default | Description |
| --- | --- | --- |
| `protected float getArrowVelocity(ItemStack stack)` | The speed given to the constructor | Arrow speed at full draw. Override to change it per stack. |
| `protected float getMinCharge(ItemStack stack)` | `0.1` | Firing threshold (charge percent). |
| `protected @Nullable Consumer<Projectile> prepareShot(ServerLevel level, Player player, ItemStack stack, float chargePercent)` | `null` | Called once before firing (server side, past the threshold, about to shoot): settle any extra cost of this shot here. The returned handler is called for each projectile after its damage snapshot is written and before it is spawned (once per arrow with Multishot); it can change the snapshot or attach data to the projectile. Return `null` for no extra handling. |
| `public float getChargePercent(int chargeTicks, LivingEntity shooter, ItemStack stack)` | Linear | Charge percent. Read by player shots and by the AI of bow-wielding mobs. |
| `protected void shootWithDamage(...)` | — | The firing routine itself: spread, Multishot and durability as in vanilla, plus a damage snapshot on every arrow. Usually left alone. |

```java
public static final DeferredItem<IbxBowItem> LONGBOW = ITEMS.registerItem("longbow",
        p -> new IbxBowItem(p.durability(500), 8.0F, 1.2F));
```

A bow with a mechanic: +20% damage at full draw.

```java
public class HunterBowItem extends IbxBowItem {
    public HunterBowItem(Item.Properties properties) {
        super(properties, 8.0F, 1.2F);
    }

    @Override
    protected @Nullable Consumer<Projectile> prepareShot(ServerLevel level, Player player, ItemStack stack,
                                                         float chargePercent) {
        if (chargePercent < 1.0F) {
            return null;
        }
        return projectile -> RangedWeaponApi.getAmmoRangedDamage(projectile)
                .ifPresent(damage -> RangedWeaponApi.setAmmoRangedDamage(projectile, damage * 1.2F));
    }
}
```

### Crossbow: IbxCrossbowItem

| Constructor | Description |
| --- | --- |
| `IbxCrossbowItem(properties, rangedDamage, drawTime)` | Baseline arrow speed; ammo is any arrow, and a held firework rocket can be loaded too. |
| `IbxCrossbowItem(properties, rangedDamage, drawTime, arrowVelocity)` | Same ammo. |
| `IbxCrossbowItem(properties, rangedDamage, drawTime, arrowVelocity, ammo, allowFireworks)` | All parameters. |

| Parameter | Type | Description |
| --- | --- | --- |
| `properties` | `Item.Properties` | The one passed into the registration factory. **Set durability yourself** (vanilla crossbow: 465); without it the item never takes damage. |
| `rangedDamage` | `float` | Ranged damage. |
| `drawTime` | `float` | Seconds to load; values not above 0 use `BASELINE_DRAW_TIME` (1.25). |
| `arrowVelocity` | `float` | Initial speed; values not above 0 use `BASELINE_ARROW_VELOCITY` (3.15). |
| `ammo` | `Predicate<ItemStack>` | Ammo that can be taken from the inventory, `ARROW_ONLY` by default. Custom ammo items must extend `ArrowItem`. |
| `allowFireworks` | `boolean` | Whether a held firework rocket counts as ammo (as with the vanilla crossbow); `true` by default. |

Behaviour:

- It loads on the server the moment it is fully drawn; no need to release.
- Loading sounds play at 20%, at 50% and when loaded.
- A loaded firework rocket keeps its vanilla speed and gets no damage snapshot (snapshots are for arrows only).
- The firing routine (Multishot etc.) is vanilla's and has no equivalent of the bow's `prepareShot`; to change each arrow, override `createProjectile`.

Overridable methods:

| Method | Default | Description |
| --- | --- | --- |
| `protected float getArrowVelocity(ItemStack stack)` | The speed given to the constructor | Initial speed. Used for arrows shot by players and by mobs alike. |
| `protected ChargingSounds getChargingSoundsFor(ItemStack stack)` | The loading sounds given by enchantments, or the vanilla crossbow's three | Loading sounds. |
| `protected Projectile createProjectile(Level level, LivingEntity shooter, ItemStack weapon, ItemStack ammo, boolean isCrit)` | Rolls the crit and writes the damage snapshot onto the arrow | Creates one projectile. Call `super` first when overriding. |

```java
public static final DeferredItem<IbxCrossbowItem> ARBALEST = ITEMS.registerItem("arbalest",
        p -> new IbxCrossbowItem(p.durability(600), 10.0F, 1.5F));
```

### IbxRangedWeaponItem and IbxRangedWeaponStats

- `IbxRangedWeaponItem`: the interface bows and crossbows both implement. `stats()` returns the static numbers given to the constructor; `IbxRangedWeaponItem.appendAutoFireTooltip(stack, tooltip)` adds an "Auto Fire" line in the accent color (`UiPalette.ACCENT`, amber) (lang key `tooltip.ibx_lib.auto_fire`) to stacks with auto fire on, and is already called by the bow's and crossbow's `appendHoverText`.
- `IbxRangedWeaponStats`: `rangedDamage()`, `drawTime()`, `arrowVelocity()`, `modifiers()` (the baked main-hand attribute modifiers).

> At runtime, do not read ranged damage and draw time from `stats()`. Always read the shooter's attributes through `RangedWeaponApi`, so that armor, curios, potion effects and per-stack component overrides all take effect. Arrow speed has no attribute; read `arrowVelocity()` directly.

### RangedWeaponApi

`ibx.lib.api.RangedWeaponApi`: where the ranged system's numbers are read. The item classes, hit resolution and the pull animation all take their values from here.

| Method | Description |
| --- | --- |
| `isManagedBow(weapon)` | Whether this bow uses this mod's ranged system: an `IbxBowItem` (including subclasses), or the vanilla bow when the takeover is on (see [4](#4-changes-to-vanilla-items)). Other mods' bows that extend the vanilla class do not count. |
| `isManagedCrossbow(weapon)` | The same for crossbows. |
| `getFullDrawTicks(shooter, weapon)` | Ticks to full draw (bow) / to load (crossbow) = draw time ÷ draw speed × 20, at least `MIN_FULL_DRAW_TICKS` (1). Callable on both sides. |
| `getChargePercent(chargeTicks, shooter, weapon)` | A bow's linear charge percent: ticks drawn ÷ full-draw ticks, capped at 1. |
| `getRangedDamage(shooter, weapon)` | The shooter's current ranged damage (attribute total). |
| `setAmmoRangedDamage(projectile, damage)` | Writes the damage snapshot onto a projectile. When an arrow hits, it replaces the vanilla damage. |
| `getAmmoRangedDamage(projectile)` | The damage snapshot on a projectile, an `Optional<Float>`; empty when there is none (arrows that did not go through this system). |
| `isAutoFire(weapon)` | Whether the stack's `ibx_lib:auto_fire` component is `true`; no component counts as `false`. |
| `tickAutoFire(shooter, weapon, remainingTicks)` | The per-tick auto-fire check, called from the item's `onUseTick`; returns whether it released. Players only. |

Ranged weapons that extend neither class can use the same resolution: write a damage snapshot onto the arrow (`AbstractArrow`) when firing, and the hit is resolved with it. If an arrow with a snapshot has the vanilla crit flag, the shooter's crit multiplier is applied on hit, so roll that flag yourself with `CriticalStrikeApi.roll`.

### Auto fire

A stack with `ibx_lib:auto_fire=true` releases by itself the moment it is fully drawn: a bow shoots, a crossbow finishes loading; holding right-click gives continuous fire.

- Players only; mobs' drawing and shooting are driven by their AI.
- The component is in no item's default components; only stacks that explicitly turn it on have it, e.g. `/give @s minecraft:bow[ibx_lib:auto_fire=true]`, or in code `stack.set(DataComponentRegistry.AUTO_FIRE.get(), true)`.
- Such items get an amber "Auto Fire" line right under the item name.

### Ranged damage types

In vanilla a mob that takes a hit gets 10 ticks (half a second) of hurt invulnerability: during it, an attack that does no more damage than the last one is dropped entirely (arrows bounce off), and a stronger one only deals the difference. This mod lifts that limit for ranged damage:

- The damage type tag `#ibx_lib:is_ranged` (key `TagRegistry.IS_RANGED`) holds vanilla `minecraft:arrow`, `minecraft:trident` and this mod's `ibx_lib:generic_ranged`. This mod's data adds it to vanilla `#minecraft:bypasses_cooldown`, so this damage is **not blocked by hurt invulnerability**: every arrow of a multishot volley counts, several players or skeletons shooting one target all land, and each hit has its own knockback and hurt animation.
- It only keeps itself from being blocked: after a ranged hit the target still gets invulnerability as in vanilla, with this hit recorded as the last damage, so a melee hit right after is blocked if it is no stronger, or only deals the difference (vanilla arrows already work like this).
- Arrows and tridents keep their vanilla damage types, so this applies to every arrow and trident: shot by players, mobs or dispensers, and other mods' arrows as long as they use the vanilla `arrow` damage type. The ranged takeover switch does not matter.
- Vanilla `#minecraft:panic_causes` also includes this tag, so animals hit by ranged damage panic and flee (vanilla arrows and tridents already did).

`ibx_lib:generic_ranged` (generic ranged damage, key `RangedDamageTypeRegistry.GENERIC_RANGED`) is for ranged attacks that are not arrows, such as bullets or throwing knives: `level.damageSources().source(RangedDamageTypeRegistry.GENERIC_RANGED, projectile, owner)`. It borrows the vanilla arrow death message ("was shot by"), has the same exhaustion and difficulty scaling as arrows, and like arrows is in `#minecraft:is_projectile` (reduced by Projectile Protection), `always_kills_armor_stands` and `panic_causes`.

To give your own ranged damage type the same rule, add it to `data/ibx_lib/tags/damage_type/is_ranged.json` (`"replace": false`).

To stop ranged damage from passing through hurt invulnerability, remove the tag from the vanilla one in a datapack (NeoForge tag files support `remove`), in the datapack's `data/minecraft/tags/damage_type/bypasses_cooldown.json`:

```json
{
  "remove": [
    "#ibx_lib:is_ranged"
  ]
}
```

### Item models: the pull animation

Item model definitions live in `assets/<namespace>/items/<item>.json`. The vanilla bow's pull stages use `minecraft:use_duration` with `scale: 0.05`, which hard-codes a 20-tick full draw, so this mod registers a numeric property:

- **`ibx_lib:pull`** (`ibx.lib.client.RangedWeaponModelProperties.PULL`): ticks drawn ÷ full-draw ticks, 1 at full draw. It is 0 for a bow that is not being drawn and for a loaded Ibx crossbow.

**Bow**: copy the vanilla `items/bow.json` and replace `"property": "minecraft:use_duration"` and `"scale": 0.05` with `"property": "ibx_lib:pull"`; the thresholds stay.

```json
{
  "model": {
    "type": "minecraft:condition",
    "property": "minecraft:using_item",
    "on_false": {
      "type": "minecraft:model",
      "model": "examplemod:item/longbow"
    },
    "on_true": {
      "type": "minecraft:range_dispatch",
      "property": "ibx_lib:pull",
      "entries": [
        {
          "threshold": 0.65,
          "model": {
            "type": "minecraft:model",
            "model": "examplemod:item/longbow_pulling_1"
          }
        },
        {
          "threshold": 0.9,
          "model": {
            "type": "minecraft:model",
            "model": "examplemod:item/longbow_pulling_2"
          }
        }
      ],
      "fallback": {
        "type": "minecraft:model",
        "model": "examplemod:item/longbow_pulling_0"
      }
    }
  }
}
```

**Crossbow**: copy the vanilla `items/crossbow.json` as is and only change the model ids. For Ibx crossbows the vanilla `minecraft:crossbow/pull` already uses the attribute-based loading time; you may switch to `ibx_lib:pull` for consistency, with the same result.

```json
{
  "model": {
    "type": "minecraft:select",
    "property": "minecraft:charge_type",
    "cases": [
      {
        "when": "arrow",
        "model": {
          "type": "minecraft:model",
          "model": "examplemod:item/arbalest_arrow"
        }
      },
      {
        "when": "rocket",
        "model": {
          "type": "minecraft:model",
          "model": "examplemod:item/arbalest_firework"
        }
      }
    ],
    "fallback": {
      "type": "minecraft:condition",
      "property": "minecraft:using_item",
      "on_false": {
        "type": "minecraft:model",
        "model": "examplemod:item/arbalest"
      },
      "on_true": {
        "type": "minecraft:range_dispatch",
        "property": "minecraft:crossbow/pull",
        "entries": [
          {
            "threshold": 0.58,
            "model": {
              "type": "minecraft:model",
              "model": "examplemod:item/arbalest_pulling_1"
            }
          },
          {
            "threshold": 1.0,
            "model": {
              "type": "minecraft:model",
              "model": "examplemod:item/arbalest_pulling_2"
            }
          }
        ],
        "fallback": {
          "type": "minecraft:model",
          "model": "examplemod:item/arbalest_pulling_0"
        }
      }
    }
  }
}
```

**Crossbow hold pose** (`ibx.lib.client.CrossbowArmPose`): in third person, vanilla only gives `minecraft:crossbow` the "holding a loaded crossbow" pose. This mod adds it for every `IbxCrossbowItem` automatically; you don't have to do anything.

- Exception: if you register a client extension (`IClientItemExtensions`, e.g. for custom rendering) for your crossbow, this mod no longer registers one for it (an item can only have one). In that case call `CrossbowArmPose.crossbowHold(entity, stack)` from your own `getArmPose`: it returns the hold pose when the crossbow is loaded and the arm is not swinging, otherwise `null`.

### Mobs using bows and crossbows

- **Mobs accept mod bows and crossbows**: the skeleton family (`AbstractSkeleton`) accepts any `BowItem` subclass, and pillagers and piglins accept any `CrossbowItem` subclass; no need to add them to NeoForge's `skeleton_usable_bows` and similar tags.
- **Bow-wielding mobs** (those using `RangedBowAttackGoal`, such as the skeleton family and the illusioner) holding an Ibx bow release only after the weapon's own draw time, and use the linear charge percent (`IbxBowItem#getChargePercent`); the arrow carries a damage snapshot = the mob's ranged damage × charge percent. Mobs do not go through the item's firing routine, so `prepareShot`, `getArrowVelocity` and `getMinCharge` only apply to players.
- **Crossbow-wielding mobs** holding an Ibx crossbow load for the attribute-based time and fire through the item's own routine, so the arrow flies at the weapon's speed (vanilla mobs use a fixed 1.6), carries a damage snapshot = the mob's ranged damage, and rolls its crit by the mob's critical chance.
- When a mob hits a player, the damage is scaled by difficulty as in vanilla.
- This mod's attributes are attached to every living entity, so a weapon in a mob's main hand applies its modifiers to the mob as well.

### Changed vanilla enchantments

This mod overrides three vanilla enchantment definitions under `data/minecraft/enchantment/`. These three files always apply; the startup config switches do not control them.

| Enchantment | File | What changed |
| --- | --- | --- |
| Power | `power.json` | One attribute effect added: main-hand `ibx_lib:ranged_damage` +3, and +1.5 per further level (I–V: 3 / 4.5 / 6 / 7.5 / 9). The vanilla arrow damage bonus is kept, so bows outside this mod's ranged system behave as before; arrows inside the system have their damage replaced by the snapshot on hit and only benefit from the attribute. |
| Quick Charge | `quick_charge.json` | One attribute effect added: main-hand `ibx_lib:draw_time` -0.25 seconds per level. The vanilla charge-time effect and loading sounds are kept, so crossbows outside this mod's system behave as before. Active slots changed from main hand + off hand to main hand only. |
| Thorns | `thorns.json` | The vanilla effect (a chance to deal 1–5 damage back, plus 2 extra durability loss) is replaced by an attribute effect: `ibx_lib:thorns` +1 per level. Active slots changed from `any` to `armor`. For how thorns is resolved, see [Attributes](ATTRIBUTE_en.md). |

> Whether an enchantment can be applied to your item still depends on the vanilla `#minecraft:enchantable/*` tags. `#ibx_lib:enchantable/bow` and `#ibx_lib:enchantable/crossbow`, which `IbxBowItem` and `IbxCrossbowItem` join automatically, are already added to the vanilla `#minecraft:enchantable/bow` and `#minecraft:enchantable/crossbow` by this mod's data; see **Tags** above.

---

## 4. Changes to vanilla items

Three classes in the `ibx.lib.item.vanilla` package change vanilla items. The first two are controlled by the startup config `config/ibx_lib-startup.toml`; the startup config is not synced, so server and client must be set the same, and changes need a restart (see [Configuration](CONFIG_en.md)).

| Class | What it changes | Switch |
| --- | --- | --- |
| `VanillaRangedWeapons` | The vanilla bow, crossbow and trident use this mod's ranged system | `takeOverVanillaRangedWeapons`, default `true` |
| `VanillaStackSizes` | Items that stack to 16 are raised to 64 | `raiseVanillaStackSizes`, default `true` |
| `VanillaSpawnEggs` | Wither and Ender Dragon spawn eggs are added to the creative tab | none |

### Vanilla bow and crossbow

Only the items `minecraft:bow` and `minecraft:crossbow` themselves are affected; other mods' bows and crossbows that extend the vanilla classes are left alone.

| | Ranged damage | Draw time | Arrow speed |
| --- | --- | --- | --- |
| Bow (`VanillaRangedWeapons.BOW`) | 6 | 1.0 s | 3.0 |
| Crossbow (`VanillaRangedWeapons.CROSSBOW`) | 7 | 1.25 s | 3.15 |

- **Numbers**: the ranged damage and draw time modifiers are baked into the two items' default components (`attribute_modifiers`), so the tooltip shows them; components overridden per stack (by commands or data packs) still win.
- **Behaviour** is the same as Ibx bows and crossbows (see [3](#3-ranged-weapons)): linear charge, damage snapshot, crits rolled by critical chance (vanilla: a bow only crits at full draw, a player's crossbow arrow always crits), no off-hand use, auto fire supported; mobs holding them are resolved by attributes too, and crossbow mobs shoot at speed 3.15.
- **Pull animation**: this mod's `assets/minecraft/items/bow.json` switches the vanilla bow's definition to `ibx_lib:pull`. With the switch off, the property uses 20 ticks for the vanilla bow, same as vanilla.
- To test a stack, use `RangedWeaponApi.isManagedBow` / `isManagedCrossbow`; to ask only about the switch, use `VanillaRangedWeapons.isEnabled()`.

### Vanilla trident

Uses the same switch as the vanilla bow and crossbow, and only affects `minecraft:trident` itself; other mods' tridents that extend the vanilla class are left alone.

- **Numbers**: besides the vanilla attack damage and attack speed, the main hand also gets ranged damage 8 (`VanillaRangedWeapons.TRIDENT_RANGED_DAMAGE`, modifier id `ibx_lib:base_ranged_damage`), shown as a dark green merged line like `IbxTridentItem`. 8 is the vanilla thrown damage. The full modifier list is `VanillaRangedWeapons.tridentModifiers()`.
- **Behaviour** is the same as `IbxTridentItem` (see [Trident](#trident)): the thrower's ranged damage is recorded the moment it leaves the hand and a crit is rolled by critical chance; on hit the recorded damage replaces the vanilla hard-coded 8, goes through Impaling, then through this mod's arrow hit handling (crit multiplier, difficulty scaling). It can't be used from the off hand (a throw from the off hand can't read the main-hand ranged damage). What flies is still the vanilla `minecraft:trident` entity; Loyalty, Riptide and Channeling work as in vanilla.
- **Drowned** throwing a vanilla trident record their ranged damage the same way (8 from the one in the main hand plus their effects); they don't roll crits, same as skeletons shooting arrows.
- Tridents fired from dispensers or summoned by commands have no recorded damage and deal the vanilla 8.
- To test a stack, use `VanillaRangedWeapons.isManagedTrident`. While held in the main hand these 8 points count toward the holder's ranged damage attribute, so anything that reads that attribute (such as spells scaling with ranged damage) sees them, same as `IbxTridentItem`.

### Stack sizes

Vanilla items that only stack to 16 are raised to 64 (`VanillaStackSizes.STACK_SIZE`). Only these vanilla items themselves are affected; other mods' items are left alone:

| Category | Items |
| --- | --- |
| Signs | Signs of the 12 woods (oak, spruce, birch, jungle, acacia, cherry, dark oak, pale oak, mangrove, bamboo, crimson, warped) |
| Hanging signs | The same 12 |
| Banners | All 16 colors |
| Throwables | Snowball, egg, blue egg, brown egg, ender pearl |
| Others | Bucket (empty), armor stand, honey bottle |

- **Written books are not changed** and stay at 16.
- Done the same way as the bow and crossbow: the item's default component (`max_stack_size`) is changed, and components overridden per item stack still take priority.
- Filled buckets (water, lava and so on) already stack to 1 and are not affected.

### Spawn eggs

The Wither Spawn Egg and the Ender Dragon Spawn Egg are registered in vanilla but not in the creative inventory. This mod inserts them, in that order, after the Shulker Spawn Egg in the Spawn Eggs tab; eggs another mod has already added are not added again.

---

## 5. Magic implements

`ibx.lib.item.general.IbxMagicWeaponItem` is the base class of all casting items, with a subclass per kind: `ibx.lib.item.IbxTomeItem` (tomes) and `ibx.lib.item.IbxStaffItem` (staves). This section only covers the item side; for the casting flow see [Spell system](SPELL_en.md).

**What you get**:

- **Durability**: casting wears the item by the mana actually spent, 1 durability per 4 mana (`SpellCasting.MANA_PER_DURABILITY`); it breaks when used up. A negative durability makes it unbreakable: no durability bar, no wear from casting, and the tooltip shows vanilla's "Unbreakable". Not stackable.
- **Spell power**: `ibx_lib:spell_power` on the main hand, modifier id `ibx_lib:base_spell_power`, shown as the dark green merged line.
- **Movement speed while casting**: written into the vanilla `use_effects` component.
- **Built-in spells**: given by spell id; none if omitted.
- **Right-click casting**: automatically in `#ibx_lib:can_cast_spell`, so right-clicking with it in hand casts the selected spell.
- **Cast animations**: a player animation per cast type (needs Player Animation Library; without it the arms simply don't move).
- **Tags**: automatically in `#c:tools` and `#c:tools/magic_weapon`; tomes also in `#c:tools/tome` and `#ibx_lib:enchantable/tome`, staves also in `#c:tools/staff` and `#ibx_lib:enchantable/staff`. This mod's data adds these two `#ibx_lib:enchantable/*` tags to the vanilla `#minecraft:enchantable/durability`, so they can take Unbreaking, Mending and Curse of Vanishing.

### Constructor parameters

`IbxMagicWeaponItem` and `IbxTomeItem` have the same constructors:

| Constructor | Description |
| --- | --- |
| `(properties, durability, spellPower)` | Baseline cast move speed, no spells. |
| `(properties, durability, spellPower, castMoveSpeed)` | No spells. |
| `(properties, durability, spellPower, spells)` | Baseline cast move speed. |
| `(properties, durability, spellPower, castMoveSpeed, spells)` | All parameters. |

`IbxStaffItem` has the same four (with the default attack speed) plus one with attack speed: `(properties, durability, spellPower, castMoveSpeed, attackSpeed, spells)`. To change only the attack speed, pass `BASELINE_CAST_MOVE_SPEED` for `castMoveSpeed`.

| Parameter | Type | Description |
| --- | --- | --- |
| `properties` | `Item.Properties` | The one passed into the registration factory. Durability is set by the next parameter; don't set it yourself. |
| `durability` | `int` | Durability; negative means unbreakable. |
| `spellPower` | `float` | Spell power (main hand). |
| `castMoveSpeed` | `float` | Movement speed multiplier while casting, clamped to 0–1; 0 means standing still while casting; negative values use `BASELINE_CAST_MOVE_SPEED` (0.5). |
| `spells` | `List<Identifier>` | Ids of the built-in spells, in spell-wheel order. Ids that can't be found are skipped, so you can name another mod's spell without depending on it. |
| `attackSpeed` (staff only) | `float` | Main-hand attack speed base; displayed attack speed = this + 4 (the player's). Default `DEFAULT_ATTACK_SPEED` (-2.8, shown as 1.2). |

When extending `IbxMagicWeaponItem` for a new kind of implement that adds its own attribute modifiers, call `IbxAttributeModifiers.add(properties, modifiers)` before passing `properties` to the parent (this is how the staff adds attack speed). In the tooltip spell power comes first, then yours, then the ones given at registration.

```java
public static final DeferredItem<IbxTomeItem> EMBER_TOME = ITEMS.registerItem("ember_tome",
        p -> new IbxTomeItem(p, 1000, 6.0F, List.of(Identifier.fromNamespaceAndPath("examplemod", "fireball"))));

public static final DeferredItem<IbxStaffItem> OAK_STAFF = ITEMS.registerItem("oak_staff",
        p -> new IbxStaffItem(p, 800, 4.0F, 0.7F));
```

### Built-in spells

- The spells given to the constructor are the item's default. When a stack has the `ibx_lib:spells` component, the component wins, so commands and loot can override it; an empty list means no spells.
- `getSpells(stack)` returns the spells the item provides right now; `innateSpells(stack)` always returns the ones given to the constructor.
- Implements implement `ibx.lib.spell.SpellContainer`. For any other item to provide spells, put the `ibx_lib:spells` component on the stack; it does not need to extend an implement class.
- **Tooltip**: whenever an item provides spells, a "Spells:" line and each spell's name appear under the item name; nothing is shown when the item hides the `ibx_lib:spells` component with `tooltip_display`.

### Overridable methods

| Method | Default | Description |
| --- | --- | --- |
| `public Identifier castAnimation(CastType type)` | The tome's three: `ibx_lib:tome.cast_instant` / `tome.cast_hold` / `tome.cast_channel`; the staff uses `ibx_lib:staff.cast_*` | The player animation this implement plays when casting, by cast type (instant, cast, and one shared by channel and charge). A spell that names its own animation takes precedence. |
| `public List<Holder<Spell>> getSpells(ItemStack stack)` | The component if present, otherwise the constructor's spells | Override to vary by item state (charges, sockets, etc.). |

`IbxMagicWeaponItem.defaultCastAnimation(type)` is the tome's three; casting items that are not Ibx implements use it too. `spellPower()` returns the spell power given to the constructor.

### Tome hand models

This mod ships a pair of 3D hand models for tomes: the closed `ibx_lib:item/tome_in_hand` and the open `ibx_lib:item/tome_in_hand_open`. The pages use a texture bundled with this mod; you only supply the cover texture `cover`:

| Region of the `cover` texture (as 16×16) | Used for |
| --- | --- |
| (0, 0)–(8, 6) | Front cover |
| (8, 0)–(16, 6) | Back cover |
| The pixel at (0, 6) | Edges of the front and back cover |
| The pixel at (0, 9) | Spine |

`assets/examplemod/models/item/ember_tome_in_hand.json` (the open one is the same with `tome_in_hand_open` as parent):

```json
{
  "parent": "ibx_lib:item/tome_in_hand",
  "textures": {
    "cover": "examplemod:item/ember_tome_cover"
  }
}
```

In the item model definition, switch between closed and open with the condition **`ibx_lib:casting`**: true while this item is in hand and casting. Unlike vanilla's `minecraft:using_item`, instant spells count too (an instant spell does not start "using item", but the condition stays true while the cast animation plays; without Player Animation Library instant spells do not count).

`assets/examplemod/items/ember_tome.json`: the 3D model in hand, the flat icon everywhere else (inventory, dropped item, etc.).

```json
{
  "model": {
    "type": "minecraft:select",
    "property": "minecraft:display_context",
    "cases": [
      {
        "when": [
          "firstperson_righthand",
          "firstperson_lefthand",
          "thirdperson_righthand",
          "thirdperson_lefthand"
        ],
        "model": {
          "type": "minecraft:condition",
          "property": "ibx_lib:casting",
          "on_true": {
            "type": "minecraft:model",
            "model": "examplemod:item/ember_tome_in_hand_open"
          },
          "on_false": {
            "type": "minecraft:model",
            "model": "examplemod:item/ember_tome_in_hand"
          }
        }
      }
    ],
    "fallback": {
      "type": "minecraft:model",
      "model": "examplemod:item/ember_tome"
    }
  }
}
```

### Staff hand models

This mod ships no staff model. The staff cast animations (right hand raised, staff tilted forward) assume this grip: the hand model runs along +Y, the grip point is at the model's center, and the third-person display has no rotation, i.e. the staff is perpendicular to the arm. Set up a new staff's hand model with this grip and the bundled animations work as they are.

A staff carries a main-hand attack speed modifier; when it is used in melee, that is what sets the swing speed. With Better Combat installed a staff uses `bettercombat:wand` by default (one-handed stab, constant `IbxStaffItem.PRESET`), written into the item's default components, so no `weapon_attributes` file is needed; change it as for melee weapons (see [2](#hand-models-and-left-click-moves)).

---

## 6. Shields

The base class `ibx.lib.item.general.IbxAbstractShieldItem` (abstract) handles blocking; subclasses are split by one- or two-handed:

| Class | Description |
| --- | --- |
| `ibx.lib.item.IbxShieldItem` | Plain (one-handed) shield: blocks only, works like a vanilla shield in either hand, and can be held together with a one-handed weapon. |
| `ibx.lib.item.IbxHeavyShieldItem` | Two-handed shield: in the main hand it can also attack normally and shield bash. |

### Blocking

Blocking goes entirely through the vanilla `blocks_attacks` component, baked from the constructor parameters:

| Parameter | Type | Description |
| --- | --- | --- |
| `properties` | `Item.Properties` | Only set durability and repair items when registering; `blocks_attacks`, the off-hand equipment slot and the break sound are added by the base class. |
| `blockDelay` | `float` | Seconds after raising before it blocks; 0 blocks the moment it is raised; negative values use `BASELINE_BLOCK_DELAY` (0.25). |
| `blockFactor` | `float` | Fraction blocked, 0–1; values not above 0 use `BASELINE_BLOCK_FACTOR` (1.0, blocks everything). |
| `blockAngle` | `float` | Horizontal blocking angle: degrees to each side of straight ahead; values not above 0 use `BASELINE_BLOCK_ANGLE` (90). |

- Everything else matches the vanilla shield: damage in `#minecraft:bypasses_shield` is not blocked, and the durability loss on block, block sound and break sound are the same.
- It extends the vanilla `ShieldItem`, so the first-person raised display matches the vanilla shield.
- Tags: automatically in `#c:tools`, `#c:tools/shield` and `#ibx_lib:enchantable/shield`, plus `#c:tools/one_handed_shield` or `#c:tools/heavy_shield` by subclass. The data of `#ibx_lib:enchantable/shield` lists the vanilla shield, and this mod's data adds the tag to the vanilla `#minecraft:enchantable/durability`, so shields can take Unbreaking, Mending and Curse of Vanishing (the vanilla shield has no enchantments of its own).

### One-handed shield

| Constructor | Description |
| --- | --- |
| `IbxShieldItem(properties)` | All blocking numbers are the vanilla shield's. |
| `IbxShieldItem(properties, blockDelay, blockFactor, blockAngle)` | Custom blocking numbers. |

```java
// quick to raise, but blocks only 60%, within 60° to each side
public static final DeferredItem<IbxShieldItem> BUCKLER = ITEMS.registerItem("buckler",
        p -> new IbxShieldItem(p.durability(250).repairable(ItemTags.IRON_TOOL_MATERIALS), 0.1F, 0.6F, 60.0F));
```

### Two-handed shield

| Constructor | Description |
| --- | --- |
| `(properties, attackDamage, attackSpeed)` | Vanilla blocking numbers. |
| `(properties, blockDelay, blockFactor, blockAngle, attackDamage, attackSpeed)` | All parameters. |

| Parameter | Type | Description |
| --- | --- | --- |
| `attackDamage` | `float` | Damage base of the main-hand normal attack (the display adds 1 for the bare hand). Shield bash damage uses it too. |
| `attackSpeed` | `float` | Main-hand attack speed base (the display adds the player's 4). |

- **Main-hand normal attack**: left-click is the vanilla normal attack, with damage and speed from the two parameters above.
- **Passive attributes** (e.g. spell resistance): give them with `attributes(...)` on the `Properties` at registration; they are merged with attack damage and attack speed, after them.
- **Two-handedness and attack moves** are left to Better Combat (see [Resource files](#resource-files-for-two-handed-shields) below): with it in the main hand, the off hand is treated as empty. Without Better Combat it is not two-handed, the off hand holds items as usual, and normal attacks are the vanilla swing.
- **Shield bash**: left-click while the shield is raised in the main hand. While it is raised, left-click can only be a shield bash; normal attacks during that time are cancelled.
- The shield bash is main hand only. In the off hand there is no bash: with Better Combat it is treated as an empty hand, without it it is a vanilla shield.
- With JEI installed, items in `#c:tools/heavy_shield` (two-handed shields join it automatically) get an extra JEI info page explaining the shield bash (lang keys `jei.ibx_lib.info.heavy_shield.*`).

### Shield bash flow

1. **Client input** (`ibx.lib.client.ShieldInput`): while a two-handed shield is in the main hand and right-click is held, left-click is no longer passed to vanilla or Better Combat. Pressing left-click while the shield is raised and the bash is off cooldown sends a `ShieldBashPayload` (`ibx_lib:shield_bash`, no data).
2. **Server check** `ShieldApi.tryBash(player)`: only if the main hand holds a two-handed shield, the main hand is raising it and the cooldown is over does it call `shield.bash(player, stack)`.
3. **`IbxHeavyShieldItem#bash`**, in order:
   - `ShieldApi.markBash` records the bash; the state is synced to the player and those nearby;
   - swings the arm and plays a sound;
   - calls `onBash` while the shield is still raised, then passes the mobs hit to the curio trigger hooks (see [8](#trigger-hooks));
   - puts the shield on a vanilla item cooldown of `bashCooldownTicks()` and stops using it (like being disabled by an axe, without the break sound). If right-click is still held, the shield is raised again by itself once the cooldown ends.
4. **`onBash` by default**: rolls one crit, hits every target from `bashTargets` with `bashHit`, and calls `onBashHit` for those actually hit.
5. **The client** fires `ShieldBashEvent` when the synced bash state arrives; the bash animation is driven by it.

The bash cooldown is the shield's vanilla item cooldown: it shows on the hotbar, and while it lasts the shield can't be raised, block or bash.

### Overridable shield bash methods

Numbers (override per shield to tune):

| Method | Default | Description |
| --- | --- | --- |
| `protected int bashCooldownTicks()` | `BASH_COOLDOWN_TICKS` = 20 | Item cooldown in ticks after a bash; the shield can't be raised meanwhile. |
| `protected double bashRange()` | `BASH_RANGE` = 2.5 | Reach: blocks in front. |
| `protected float bashHalfAngle()` | `BASH_HALF_ANGLE` = 45 | Reach: degrees to each side of straight ahead. |
| `protected float bashKnockback()` | `BASH_KNOCKBACK` = 0.6 | Knockback on top of the hurt knockback; the knockback attribute and Knockback enchantment add more. |

Resolution:

| Method | Default | Description |
| --- | --- | --- |
| `protected void onBashHit(ServerPlayer player, ItemStack stack, LivingEntity target, boolean critical)` | Does nothing | Extra effects after one target is hit (damage and knockback already applied), e.g. root, ignite, slow. This is the one most often overridden. |
| `protected List<LivingEntity> bashTargets(ServerPlayer player)` | Visible enemies in the fan, nearest first; invulnerable entities and ones projectiles can't hit are excluded | Who the bash hits. |
| `protected boolean bashHit(ServerPlayer player, ItemStack stack, LivingEntity target, boolean critical)` | Damage = the player's attack damage, × (1 + critical damage) on a crit; enchantments, durability and stats as for a normal attack, no sweep. It only counts as a hit if the target actually took damage (not when blocked by a shield or during invulnerability frames); knockback is applied on a hit | Hits one target; returns whether it hit. |
| `protected List<LivingEntity> onBash(ServerPlayer player, ItemStack stack)` | All of the above, returning the mobs hit | Override to replace the bash effect entirely; the return value goes to curios' `onShieldBash`. |
| `public void bash(ServerPlayer player, ItemStack stack)` | Cooldown, swing, resolution, disabling the shield | The bash framework; usually not overridden. |
| `public Identifier bashAnimation()` | `ibx_lib:shield.bash` | The player animation played once for a bash. |
| `public Identifier guardAnimation()` | `ibx_lib:shield.guard` | The player animation looped while the shield is raised in the main hand. |

```java
public class TowerShieldItem extends IbxHeavyShieldItem {
    public TowerShieldItem(Item.Properties properties) {
        super(properties, 5.0F, -3.0F);
    }

    @Override
    protected int bashCooldownTicks() {
        return 100;
    }

    /** Targets hit by the bash are slowed for 2 seconds. */
    @Override
    protected void onBashHit(ServerPlayer player, ItemStack stack, LivingEntity target, boolean critical) {
        target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 1));
    }
}

private static final Identifier TOWER_SHIELD_RESISTANCE = Identifier.fromNamespaceAndPath("examplemod", "tower_shield_resistance");

public static final DeferredItem<TowerShieldItem> TOWER_SHIELD = ITEMS.registerItem("tower_shield",
        p -> new TowerShieldItem(p.durability(600).repairable(ItemTags.IRON_TOOL_MATERIALS)
                .attributes(ItemAttributeModifiers.builder()
                        .add(AttributeRegistry.SPELL_RESISTANCE, new AttributeModifier(TOWER_SHIELD_RESISTANCE, 4.0, AttributeModifier.Operation.ADD_VALUE),
                                EquipmentSlotGroup.MAINHAND)
                        .build())));
```

### ShieldApi, ShieldBash and ShieldBashEvent

`ibx.lib.api.ShieldApi`:

| Method | Description |
| --- | --- |
| `isRaisingHeavyShield(entity)` | Whether the main hand is raising a two-handed shield (the precondition for a bash). Readable on both sides. |
| `isBashReady(entity)` | Whether the bash cooldown is over (the shield in the main hand isn't on item cooldown). Readable on both sides. |
| `getState(entity)` | The bash state `ShieldBash`; `null` if the entity has never bashed. |
| `tryBash(player)` | Checks, then bashes. Server only. |
| `markBash(entity)` | Records the time of this bash and syncs it. Server only; `bash` already calls it. |

- `ibx.lib.api.ShieldBash`: a record of `lastBashTick` (game time of the last bash, -1 if none); the cooldown isn't stored here, it's the item cooldown. Not saved; synced to the player and those nearby. Read and write it through `ShieldApi`.
- `ibx.lib.api.event.ShieldBashEvent`: an entity performed a shield bash. Posted on `NeoForge.EVENT_BUS`, **client side only**, for the local player and nearby ones alike. `getEntity()`, `getState()`.

### Guard and bash animations

`ibx.lib.client.ShieldAnimations` plays the animations with Player Animation Library, visible to the player and those nearby. Player Animation Library is optional; without it no animation plays and everything else works.

- **Guard**: while a two-handed shield is raised in the main hand, `guardAnimation()` loops; on lowering it fades back to the previous pose. Third person only; first person draws the vanilla raised shield.
- **Bash**: on `ShieldBashEvent`, `bashAnimation()` plays once, starting from the guard pose, and shows in first person too.
- Animations are authored for the right hand and mirrored when the main hand is the left. If the animation file doesn't exist, nothing plays.
- To change them: override `guardAnimation()` / `bashAnimation()` and return your own animation id. Put the animation file under your mod's `assets/<namespace>/player_animations/`; the id is "namespace:animation name under `animations` in the file", independent of the file name.

This mod's `assets/ibx_lib/player_animations/shield_attack.json` has five: `shield.guard`, `shield.bash`, and `shield.pose`, `shield.attack_swipe`, `shield.attack_slam` for Better Combat.

### Resource files for two-handed shields

**Better Combat**: this mod ships a preset, `data/ibx_lib/weapon_attributes/heavy_shield.json` (id `ibx_lib:heavy_shield`, constant `IbxHeavyShieldItem.PRESET`): two-handed, idle pose `ibx_lib:shield.pose`, attack range -0.5, and a two-move normal attack: a swipe (120°) and a slam (90°, damage ×1.2). Two-handed shields use it by default, written into the item's default components, so no shield needs its own `weapon_attributes` file. To change it, call `BetterCombatCompat.preset` at registration, as for melee weapons (see [2](#hand-models-and-left-click-moves)).

**In-hand display**: this mod ships two parent models that only contain display transforms (`display`); geometry and textures come from your own models:

| Model | For |
| --- | --- |
| `ibx_lib:item/heavy_shield_in_hand` | Not raised |
| `ibx_lib:item/heavy_shield_in_hand_blocking` | Raised. Differs from the other only in the first-person display (moved to the vanilla raised-shield position). |

The item model definition branches on `minecraft:using_item`, with each branch's model using one of these as parent:

```json
{
  "model": {
    "type": "minecraft:condition",
    "property": "minecraft:using_item",
    "on_false": {
      "type": "minecraft:model",
      "model": "examplemod:item/tower_shield"
    },
    "on_true": {
      "type": "minecraft:model",
      "model": "examplemod:item/tower_shield_blocking"
    }
  }
}
```

Apart from first person, the two branches must display the same:

- If third person differs, the bash stops the use and switches back to the not-raised display, and the shield turns in the hand for a moment.
- The shield in the inventory also takes the raised branch while it is raised; without a `gui` display there, its icon would change.

---

## 7. 3D armor

`ibx.lib.item.IbxGeoArmorItem`: an armor piece whose worn look is drawn by GeckoLib. It only covers "what it looks like when worn"; armor, durability, slot and repair material come from the item properties at registration as usual, see [Armor material](#armor-material) and [Armor item properties](#armor-item-properties) below.

> GeckoLib is required to use it: GeckoLib is an optional dependency of this mod, so your mod must require it itself.

| Constructor | Description |
| --- | --- |
| `IbxGeoArmorItem(properties, model)` | No glow texture. |
| `IbxGeoArmorItem(properties, model, glow)` | When `glow` is `true`, a glow texture is layered on top. |

| Parameter | Type | Description |
| --- | --- | --- |
| `properties` | `Item.Properties` | Set the material and slot at registration: use `IbxArmorProperties`, or vanilla `humanoidArmor`. |
| `model` | `Identifier` | Model id. Pieces of one set pass the same id and share one model and one texture. |
| `glow` | `boolean` | Whether there is a glow texture; `false` when omitted. Passing `true` without that file draws the missing texture. |

```java
private static final Identifier PLATE_MODEL = Identifier.fromNamespaceAndPath("examplemod", "bone_plate");

public static final DeferredItem<IbxGeoArmorItem> BONE_HELMET = ITEMS.registerItem("bone_helmet",
        p -> new IbxGeoArmorItem(IbxArmorProperties.of(p, BONE_MATERIAL, ArmorType.HELMET).build(), PLATE_MODEL, true));
public static final DeferredItem<IbxGeoArmorItem> BONE_CHESTPLATE = ITEMS.registerItem("bone_chestplate",
        p -> new IbxGeoArmorItem(IbxArmorProperties.of(p, BONE_MATERIAL, ArmorType.CHESTPLATE).build(), PLATE_MODEL, true));
```

### Armor material

`ibx.lib.item.general.IbxArmorMaterial`: the material shared by one armor set. It has everything the vanilla `ArmorMaterial` has, plus per-slot spell resistance right after armor. The vanilla material is a record and cannot be extended, so this is a class of its own, with the parameters in vanilla's order.

```java
public static final IbxArmorMaterial BONE_MATERIAL = new IbxArmorMaterial(
        37,                                       // durability
        IbxArmorMaterial.pieces(3, 8, 6, 3),      // defense
        IbxArmorMaterial.pieces(3, 8, 6, 3),      // spellResistance
        15,                                       // enchantmentValue
        SoundEvents.ARMOR_EQUIP_NETHERITE,        // equipSound
        3.0F,                                     // toughness
        0.1F,                                     // knockbackResistance
        ItemTags.REPAIRS_NETHERITE_ARMOR,         // repairIngredient
        ResourceKey.create(EquipmentAssets.ROOT_ID,
                Identifier.fromNamespaceAndPath("examplemod", "bone_plate")));  // assetId
```

| Parameter | Type | Description |
| --- | --- | --- |
| `durability` | `int` | Durability multiplier: each piece's durability = slot base (head 11, chest 16, legs 15, feet 13) x this value. |
| `defense` | `Map<ArmorType, Integer>` | Armor value per slot. |
| `spellResistance` | `Map<ArmorType, Integer>` | Spell resistance per slot. A slot that is missing or 0 does not get this attribute. |
| `enchantmentValue` | `int` | Enchantability. |
| `equipSound` | `Holder<SoundEvent>` | Equip sound. |
| `toughness` | `float` | Armor toughness, the same on every piece. |
| `knockbackResistance` | `float` | Knockback resistance, the same on every piece. 0 leaves this attribute out. |
| `repairIngredient` | `TagKey<Item>` | Repair material. |
| `assetId` | `ResourceKey<EquipmentAsset>` | Equipment asset id. |

| Method | Description |
| --- | --- |
| `IbxArmorMaterial.pieces(helmet, chestplate, leggings, boots)` | One value for each of the four slots; use it for both `defense` and `spellResistance`. |
| `IbxArmorMaterial.of(material, spellResistance)` | Copies a vanilla `ArmorMaterial` and adds per-slot spell resistance. |
| `toVanilla()` | The vanilla `ArmorMaterial` without spell resistance, for places that need a vanilla material. |
| `createAttributes(type)` | The attribute modifiers of this slot. |

- **Tooltip order**: armor, spell resistance, toughness, knockback resistance.
- It is only for registering humanoid armor. Wolf armor, horse armor and the like go through the vanilla `Item.Properties` methods with `toVanilla()`, which carries no spell resistance.

### Armor item properties

`ibx.lib.item.general.IbxArmorProperties`: builds the item properties of one humanoid armor piece. The material brings armor, spell resistance, toughness and knockback resistance; on top of that you add the piece's own attributes one by one. It is unrelated to 3D armor, so ordinary armor (drawn by the vanilla armor layer) can use it too.

```java
public static final DeferredItem<IbxGeoArmorItem> BONE_HELMET = ITEMS.registerItem("bone_helmet",
        p -> new IbxGeoArmorItem(IbxArmorProperties.of(p, BONE_MATERIAL, ArmorType.HELMET)
                .add(Attributes.MAX_HEALTH, 2)
                .fireResistant()
                .build(), PLATE_MODEL, true));
```

| Method | Description |
| --- | --- |
| `IbxArmorProperties.of(properties, material, type)` | Start: equivalent to `properties.humanoidArmor(material, type)`, with the attributes starting from what the material brings. `material` is an `IbxArmorMaterial`, or a vanilla `ArmorMaterial` (no spell resistance). |
| `add(attribute, amount)` | Adds one attribute as a flat value. |
| `add(attribute, amount, operation)` | Adds one attribute with your own operation (use `ADD_MULTIPLIED_BASE` for percentages). |
| `fireResistant()` | Fire resistant: does not burn in lava or fire. |
| `build()` | Returns the `Item.Properties`; you can keep setting rarity and so on afterwards. Do not call `Properties#attributes` after it, or everything added above is overwritten. |

- The added modifiers all use the vanilla armor id `minecraft:armor.<slot>` (a slot holds only one piece, so they never clash). That means **a piece can have only one modifier per attribute**: armor, spell resistance, toughness and knockback resistance already come from the material and cannot be `add`ed again; a duplicate throws at registration. To change them, change the material.
- When you only need the attribute modifiers and not an `Item.Properties` (changing an existing item in `ModifyDefaultComponentsEvent`, for example), use `IbxArmorProperties.modifiers(material, type)` (`material` takes the same two kinds): the same `add`, plus `remove(attribute)` to drop one of the material's attributes, and `build()` returns an `ItemAttributeModifiers`.

### Resource files

The model id `examplemod:bone_plate` maps to:

| File | Description |
| --- | --- |
| `assets/examplemod/geckolib/models/armor/bone_plate.geo.json` | The model; all pieces live in this one file. |
| `assets/examplemod/textures/armor/bone_plate.png` | The texture. |
| `assets/examplemod/textures/armor/bone_plate_glowmask.png` | The glow texture, used only when `glow` is `true`. Glowing pixels copy the colors of the texture; the rest is transparent. |

Bone names follow GeckoLib's armor template; each piece draws only the bones of its own slot (with their child bones):

| Item slot | Bones drawn |
| --- | --- |
| Helmet | `armorHead` |
| Chestplate | `armorBody`, `armorRightArm`, `armorLeftArm` |
| Leggings | `armorRightLeg`, `armorLeftLeg`, `armorWaist` |
| Boots | `armorRightBoot`, `armorLeftBoot` |

- **The leggings waist** `armorWaist` (`IbxGeoArmorRenderer.WAIST_BONE`) is optional. GeckoLib's armor template gives leggings only the two legs; this bone is added by this mod: it is drawn with the leggings and follows the body (like the band around the waist of vanilla leggings). Put it under `bipedBody` with the same pivot as `armorBody`. Make its fitted layer a little smaller than the chestplate's so the two don't z-fight when both are worn.

- **The inventory icon** is an ordinary item model, unrelated to the 3D model; write `items/<item name>.json` and the item texture as usual.
- **Equipment asset id**: the `assetId` in the material still has to be filled in, but the vanilla armor layer does not draw this armor, so no `equipment/*.json` is needed. Armor trims go through the vanilla armor layer, so trims are not shown.
- **Tags**: armor is not among the automatic tags in [9](#9-automatic-item-tags). To make it enchantable, add the items to `#minecraft:head_armor`, `#minecraft:chest_armor`, `#minecraft:leg_armor` and `#minecraft:foot_armor` in your own data.
- **The vanilla first-person arm** does not show armor, same as vanilla and GeckoLib's default.

### First-person animations

When Player Animation Library plays a first-person animation (Better Combat's attacks, for example), it temporarily draws the player's own body. It only hides armor drawn by the vanilla armor layer; GeckoLib armor does not go through that path, so left alone the helmet ends up plastered over the camera.

The renderer `ibx.lib.client.renderer.IbxGeoArmorRenderer` treats that pass the way the library treats vanilla armor:

- Helmet, leggings and boots are not drawn.
- The chestplate does not draw the body; an arm is drawn only when the animation turns on "show armor in first person" and shows that arm.
- Third person, other players, the inventory player preview and sleeping are drawn as usual. Without Player Animation Library there is no such pass, and everything is drawn as usual.

To test for that pass yourself (for anything else that does not go through the vanilla armor layer), use `ibx.lib.compat.playeranim.PlayerAnimFirstPerson`, client side only:

| Method | Description |
| --- | --- |
| `isFirstPersonPass(state)` | Whether this entity render state is being drawn as the first-person pass. |
| `showsArmArmor(state, arm)` | Whether armor on this arm is drawn in that pass; returns `false` outside of it. |

Without Player Animation Library both methods return `false` and never touch its classes, so there is no need to check whether it is installed first. To just ask whether it is installed, use `ibx.lib.compat.PlayerAnimCompat.isLoaded()`.

### Swaying capes

Bones whose names start with `sway_` (`IbxGeoArmorRenderer.SWAY_PREFIX`) are treated as hanging cloth: when worn by a player they turn with the vanilla cape's sway values - lifting backward while running, leaning to one side while strafing, and fluttering slightly with each step. No code is needed, only the bone names.

- **How to build it**: make a multi-segment cape as a chain of nested bones under a part bone, for example `armorBody > sway_cape_0 > sway_cape_1 > sway_cape_2`. Put each bone's pivot on the top edge of its segment; how far the cape trails backward at rest goes into the bone's own rotation (relative to the segment above). The sway is added on top of that rotation.
- **How it is split**: the whole chain lifts as much as a vanilla cape does. The top segment takes 60% and each segment below adds another 20%, so the lower segments swing wider; the sideways lean is applied to the top segment only.
- **Players only**: the sway values come from the player's vanilla cape state, using the vanilla formula. On armor stands, zombies and other mobs the cape stays as modeled.
- **Any part**: the bones are drawn with whichever piece owns the part bone they hang under; usually that is `armorBody`, so the cape belongs to the chestplate.

### Back pieces

A player's back may also carry an elytra (from the curios [elytra slot](#elytra-slot)) and the cape that comes with their skin; drawn together with a cape or wings on the back of the armor, they clip through each other. So only one thing is drawn on the back at a time: put what the armor has on its back into a bone named `armorBack` (`IbxGeoArmorRenderer.BACK_BONE`) in the chestplate model, and everything under it is skipped when it has to give way. No code is needed, only the bone name.

- **How to build it**: `armorBack` is an empty bone without cubes, placed under `armorBody` with the same pivot as `armorBody`; the back pieces hang under it, for example `armorBody > armorBack > sway_cape_0 > sway_cape_1 > sway_cape_2`. Swaying (`sway_`) and floating (`float_`) bones keep moving as usual, and rigid pieces (a backpack, a quiver) can go in as well.
- **What goes in**: only things that should not show while an elytra is on the back. Coat tails and skirts at the back that do not get in the elytra's way stay under `armorBody` and are always drawn.
- **Who gives way**:

| On the back | What is drawn |
| --- | --- |
| An elytra in the elytra slot (with the slot shown) | The elytra; neither the armor's back pieces nor the skin cape |
| Armor back pieces + a skin cape | The armor's back pieces; the skin cape if the player turned on "Prefer Skin Cape" |
| Only one of them | That one |

- **Prefer Skin Cape**: every player decides their own look, under Options → Skin Customization (client config [`preferSkinCape`](CONFIG_en.md), off by default). A change is sent to the server, so other players see that player the way they chose. For players without a cape, or with the cape turned off in Skin Customization, the toggle does nothing and the armor's back pieces are drawn as usual.
- **Armor given a 3D model** ([Giving existing armor a 3D model](#giving-existing-armor-a-3d-model)) counts too: if the replacement model has `armorBack`, the same rules apply.
- Armor whose model has no `armorBack` is unaffected, and the skin cape is drawn the vanilla way.

To check this yourself (say, for something else drawn on the back), use `ibx.lib.compat.geckolib.ArmorBackRendering`, on the client and only with GeckoLib installed:

| Method | Description |
| --- | --- |
| `yields(entity)` | Whether this entity's back is given to an elytra or the skin cape this frame (the armor's back pieces should not be drawn). |
| `hasBack(stack)` | Whether the model drawn for this item in the chest slot has `armorBack`. |

### Floating pieces

Bones whose names start with `float_` (`IbxGeoArmorRenderer.FLOAT_PREFIX`) bob slowly up and down all the time, which suits things that hover beside the body without touching it (shards, runes, orbs). No code is needed, only the bone names.

- **How to build it**: put each piece that should bob on its own into its own bone under a part bone, for example `armorBody > float_shard_0` and `armorBody > float_shard_1`. The bone's position in the model is the midpoint of the motion.
- **How it moves**: one full cycle takes 3 seconds (60 ticks) and reaches 1 pixel from the midpoint. Each bone is offset by its name, so several pieces do not rise and fall together; as long as the names stay the same, the offsets stay the same.
- **Any wearer**: the pieces bob on players, armor stands and mobs alike; when no wearer is available they rest at the midpoint.
- **Changing the height or speed**: subclass the renderer and override `floatBone(snapshot, name, age)`.
- It combines with `sway_`: a `float_` bone under a `sway_` bone first follows the sway and then bobs on its own.

### Giving existing armor a 3D model

`ibx.lib.client.GeoArmorSwaps`: armor that is not an `IbxGeoArmorItem` (vanilla armor, armor from other mods) can also be drawn as a 3D model when worn. The item itself does not change - armor value, icon, name and durability stay the same; only the worn look is replaced, on players, zombies, armor stands and every other humanoid.

> GeckoLib is required. Without it, registrations are ignored (with one warning in the log).

| Method | Description |
| --- | --- |
| `register(model, items...)` | By item: every stack of these armor items draws this model when worn, with no glow texture. |
| `register(model, glow, items...)` | Same, with a glow texture on top when `glow` is `true`. |
| `registerResolver(resolver)` | By stack: register a check that decides whether the worn stack is swapped, and to what. |
| `get(item)` | The model registered for this item (`Swap(model, glow)`), or `null` if none. Ignores the per-stack checks. |
| `resolve(stack)` | The model this stack finally swaps to: checks first, then the per-item registrations; `null` if it is not swapped. |

Client only: register during client setup (for example in `FMLClientSetupEvent`). If an item is registered by item more than once, the last registration wins.

```java
private static final Identifier LEATHER_MODEL = Identifier.fromNamespaceAndPath("examplemod", "leather_armor");

private static void onClientSetup(FMLClientSetupEvent event) {
    GeoArmorSwaps.register(LEATHER_MODEL, Items.LEATHER_HELMET, Items.LEATHER_CHESTPLATE, Items.LEATHER_LEGGINGS, Items.LEATHER_BOOTS);
}
```

**Per-stack checks**: a check (`GeoArmorSwaps.Resolver`) receives the worn stack and returns one of three results:

| Return | Meaning |
| --- | --- |
| `new Swap(model, glow)` | Swap this stack to this model. |
| `GeoArmorSwaps.KEEP_ORIGINAL` | Definitely do not swap this stack; draw it as usual, ignoring per-item registrations. |
| `null` | No opinion; leave it to the next checks and the per-item registrations. |

```java
GeoArmorSwaps.registerResolver(stack -> {
    ArmorLook look = stack.get(ExampleComponents.ARMOR_LOOK);       // a look component carried by the item
    if (look == null) {
        return null;                                                  // no look: no opinion
    }
    return look.model() != null ? new GeoArmorSwaps.Swap(look.model(), look.glow()) : GeoArmorSwaps.KEEP_ORIGINAL;
});
```

- **Who decides**: the checks are asked in registration order and the first non-`null` answer wins; only if none answers are the per-item registrations used. So per-stack always beats per-item - for example, a look carried by the item beats a whole-set model swap.
- **Keep it fast**: the checks run every time armor is drawn (several times per slot per frame), so only do cheap things like reading a component on the stack; nothing slow like scanning big tables or reading resources.
- If the model a check returns is missing, the armor keeps its original look; the per-item registrations are not tried instead.

- **Model and resource files** work like `IbxGeoArmorItem` above: the geo, texture and glow texture for the model id go in the same places, and bones are drawn by slot the same way (including the leggings waist). Register every piece of a set with the same model. First-person animations and swaying capes behave the same too (it is the same renderer).
- **The original look is not drawn**: no dye, no armor trims, no enchantment glint. Dyed leather armor shows the model texture's colors.
- **Armor that is already GeckoLib armor** can be swapped too; the registration wins.
- **If the model file is missing** (wrong id, resources not shipped), the armor keeps its original look and the log warns once.
- **Placeholder item**: GeckoLib's armor renderer needs a GeoItem to hold its animation state, and vanilla armor is not one, so when GeckoLib is installed this mod registers one extra item, `ibx_lib:geo_armor_proxy`, to stand in. Players cannot get or use it. Server and client must either both have GeckoLib or both not, otherwise the item registries do not match and the client cannot join.
- How it works: swapped slots are taken over where the vanilla armor layer (`HumanoidArmorLayer`) draws each slot. The mixins are in `ibx_lib.geckolib.mixins.json` and load only with GeckoLib. If another mod wraps its own drawing at the same spot, this mod has the lower priority, so theirs runs first.

### What you can override

| What you want | How |
| --- | --- |
| Add animations | Extend `IbxGeoArmorItem` and override `registerControllers` to add animation controllers; the animation file is `geckolib/animations/armor/<name>.animation.json`. |
| Change how it is drawn (extra render layers, a different bone mapping, etc.) | Extend `IbxGeoArmorRenderer` (same constructor parameters as the item: model id, `glow`; `glow` can be omitted here too), then override `createGeoRenderer` in an item subclass to use it. |
| Change which parts the first-person pass draws | Override `IbxGeoArmorRenderer#firstPersonSegments(wearer, slot, segments)` and return the parts to draw; `segments` is what the slot normally draws. |
| Change how a cape sways (amount, share per segment) | Override `IbxGeoArmorRenderer#swayBone(snapshot, depth, sway)`: `snapshot` is this bone's pose for the frame (rotations in radians; negative X lifts the lower edge backward, positive Z leans it toward the wearer's right hand), `depth` is its position in the chain (0 for the top segment), and `sway` is a `CapeSway(lean, side, flap)` whose three values have the same meaning and range as the vanilla cape's, in degrees. |

---

## 8. Curios

Curios (mod id `curios`) is an optional dependency of this mod. A curio is a plain item; slots and attribute bonuses are set up the Curios way. This mod provides the following.

**`ibx.lib.item.IbxCurioItem`**: base class for curios. A plain curio is just `new`ed, with the common settings chained on; a curio with its own mechanics extends it and overrides methods from Curios' `ICurioItem` or the [trigger hooks](#trigger-hooks). Curios picks it up automatically; nothing else to attach.

Right-clicking with it in hand equips it (Curios doesn't by default; each item has to turn it on): it goes into the first empty slot that accepts it, or, if those are all full, swaps with the curio in the first slot that accepts it, playing the armor equip sound. Once equipped, the item's own `use` doesn't run; with no slot that accepts it, `use` runs as usual. Turn it off with `noEquipFromUse()`.

```java
// Plain curios
public static final DeferredItem<IbxCurioItem> SIGNET_RING = ITEMS.registerItem("signet_ring",
        p -> new IbxCurioItem(p).unique(), p -> p.stacksTo(1));

public static final DeferredItem<IbxCurioItem> GOGGLES = ITEMS.registerItem("goggles",
        p -> new IbxCurioItem(p).unique().effect(MobEffects.NIGHT_VISION).enderMask().keepOnDeath(),
        p -> p.stacksTo(1));

// With its own mechanics: set things up in the constructor, and call super when overriding
public class WhoopieCushionItem extends IbxCurioItem {
    public WhoopieCushionItem(Properties properties) {
        super(properties);
        keepOnDeath();
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        super.curioTick(slotContext, stack);
        // per-tick logic
    }
}
```

| Method | Description |
| --- | --- |
| `unique()` | Only one of the same curio can be worn. If another curio slot already holds the same item, it can't be equipped; putting it back into its own slot doesn't count. Without it, several can be worn and each one counts. |
| `effect(effect)` / `effect(effect, amplifier)` | The wearer always has this status effect: infinite, no flicker, no particles, no HUD icon; removed when taken off. Call it several times for several effects. `amplifier` is as in `MobEffectInstance`; 0 is level I. |
| `enderMask()` | Looking at endermen doesn't anger them, like wearing a carved pumpkin. |
| `keepOnDeath()` | Not dropped on death; stays in the curio slot. |
| `piglinNeutral()` | Piglins don't attack the wearer, like wearing gold armor. |
| `noEquipFromUse()` | Right-clicking with it in hand doesn't equip it; right-click only runs the item's own `use`. For curios whose right-click does something of its own. |

- **Finish the settings while constructing the item**: in the `registerItem` factory, or in the subclass constructor. Slots and attribute bonuses are still set up the Curios way (item tags, the `curios:attribute_modifiers` component).
- **Permanent effects and potions**: while a stronger potion of the same effect is active it is left alone, and the curio's effect comes back when the potion runs out; a potion that is not stronger is covered up. Taking the curio off only removes the effect it gave (infinite, no particles, same level); the same effect from elsewhere stays. If it is covered by a stronger potion or beacon at that moment, the copy underneath is removed too, so it does not come back when the stronger one runs out. The shared helpers are in `ibx.lib.effect.GrantedEffects` (`grant` / `revoke`); set effects use them too.
- **Call `super` when overriding**: override `canEquip`, `curioTick` or `onUnequip` without calling `super` and `unique()` / the permanent effects stop working. Overriding `isEnderMask`, `makesPiglinsNeutral`, `canEquipFromUse` or `getDropRule` replaces the setting.
- **Mods using it must require Curios**: `IbxCurioItem` implements a Curios interface, so loading it without Curios installed throws `NoClassDefFoundError`.

**`ibx.lib.compat.CuriosCompat`**:

| Method | Description |
| --- | --- |
| `isLoaded()` | Whether Curios is installed. |
| `forEachCurio(entity, action)` | Passes each item in the curio slots (skipping empty ones), in Curios' slot order. Usable on both sides. |
| `anyCurio(entity, condition)` | Whether any item in the curio slots matches. Usable on both sides. |
| `onCurioChange(listener)` | Notifies when a curio changes; `listener` receives the wearer. Server side only. |

> Every `CuriosCompat` method except `isLoaded()` touches Curios classes. If Curios is optional for your mod too, check `CuriosCompat.isLoaded()` before calling them, or you get a `NoClassDefFoundError` when Curios isn't installed.

Curios can provide spells too: items in curio slots that carry the `ibx_lib:spells` component count towards the spells a player can cast (see [Spell system](SPELL_en.md)).

### Trigger hooks

**`ibx.lib.item.general.CurioTriggers`**: combat trigger points for curios. `IbxCurioItem` already implements it, so extend that and override the methods you need; the rest do nothing by default. A curio item class that doesn't extend `IbxCurioItem` can implement the interface itself.

```java
public class VampireFangItem extends IbxCurioItem {
    public VampireFangItem(Properties properties) {
        super(properties);
    }

    @Override
    public void onDamageDealt(SlotContext slot, ItemStack stack, LivingEntity target, DamageSource source, float amount) {
        // heal 10% of the damage dealt
        slot.entity().heal(amount * 0.1F);
    }
}
```

| Method | When | What it can do |
| --- | --- | --- |
| `onDealDamage(slot, stack, target, source, amount)` | The wearer hits something: this mod's base damage (ranged damage, ranged crits) is settled, armor and spell resistance are not applied yet | Return the new damage amount |
| `onTakeDamage(slot, stack, source, amount)` | The wearer is hit, at the same point, after the attacker's curios | Return the new damage amount |
| `onDamageDealt(slot, stack, target, source, amount)` | After a hit, once damage is resolved and health is taken; `amount` is the final damage, called only when above 0 | Notification only |
| `onDamageTaken(slot, stack, source, amount)` | After being hit, as above | Notification only |
| `onKill(slot, stack, victim, source)` | The wearer kills a mob; kills by summons count for the owner | Notification only |
| `onSpellCastStart(slot, stack, event)` | Before a cast starts, once all conditions passed (`SpellCastEvent.Pre`) | `setManaCost`, `setCooldownTicks`, `setCanceled(true)` |
| `onSpellCast(slot, stack, event)` | After each time a spell takes effect, every pulse for channeled spells (`SpellCastEvent.Post`) | Notification only |
| `onSummon(slot, stack, summon)` | After a summon is summoned | Notification only; can give the summon effects |
| `onBlock(slot, stack, source, blocked)` | A raised shield blocks an attack, vanilla shields and this mod's shields alike; `blocked` is the amount blocked | Notification only |
| `onShieldBash(slot, stack, shield, hits)` | After a shield bash; `hits` are the mobs hit, possibly empty | Notification only |

- **Server side only**, and only for curios worn in curio slots (cosmetic slots don't count). `slot` is the slot the curio is in, `slot.entity()` is the wearer; `stack` is the curio itself.
- **Called piece by piece in slot order**: wear several of the same and it is called that many times, and damage changes stack one after another. Set `unique()` above for curios that should not stack.
- **Cooldowns and trigger chances are up to the curio** (for example `Player#getCooldowns`, `slot.entity().getRandom()`); the framework does not handle them.
- **Damage**: melee, projectiles (the wearer being the shooter) and spells all go through `onDealDamage` / `onDamageDealt`; tell them apart by `source`. Changed damage is still reduced by armor and spell resistance, like vanilla enchantment damage bonuses. On a killing blow, `onKill` is called before `onDamageDealt`.
- **Anything canceled by another mod does not trigger**: canceled damage, deaths and blocks are never passed on.
- **Shield bash**: called from the server flow of `IbxHeavyShieldItem`. For shields that override `onBash`, its return value is the `hits` passed here.
- Dispatch lives in `ibx.lib.compat.curios.CurioTriggerHandler`.

> `CurioTriggers` references Curios classes (`SlotContext`): the mod containing a curio that implements it must require Curios.

### Elytra slot

This mod registers the Curios slot `elytra`: an elytra in it glides and loses durability just like one worn in the chest slot.

**0 slots by default**: this mod only provides the slot and the behavior, so players don't see it. A mod that wants it adds the slots itself, either way:

- Write `data/<your mod id>/curios/slots/elytra.json` in your data. When several mods set `size`, the largest wins, so 1 means one slot:

  ```json
  {
    "size": 1
  }
  ```

- Use a Curios slot modifier per player, e.g. `ICuriosItemHandler#addPermanentSlotModifier("elytra", id, 1, AttributeModifier.Operation.ADD_VALUE)`.

Rules:

- **What fits is decided by tags, like other Curios slots**: items in `#curios:elytra` fit, and so do items in `#curios:curio` (which fit every slot). This mod puts the vanilla elytra in `#curios:elytra` (`data/curios/tags/item/elytra.json`); other mods add their own elytra to that tag, and can take the vanilla one out with `"remove"`.
- **Only gliders fly**: an item in the slot glides only if it has the `minecraft:glider` component, which the vanilla elytra and modded elytra built the vanilla way have; anything else just sits in the slot.
- **Gliding as in vanilla**: you can't take off on the ground, while riding, while levitating or while flying in creative; an elytra one point from breaking doesn't count (as in vanilla, an elytra never actually breaks).
- **Durability**: with usable elytra in both the chest slot and the elytra slot, each durability tick picks one of them at random, the same way vanilla handles several glider items. Mending still repairs it (Curios handles that).
- **Looks**: an elytra in the elytra slot is drawn on the player's back the vanilla way (enchantment glint, skin elytra textures and cape patterns included), and the cape is hidden while it is drawn, as are the [back pieces](#back-pieces) of 3D armor. If the slot's cosmetic slot holds something, that is drawn instead; otherwise the slot's render toggle decides. With an elytra in the chest slot too, only the chest one is drawn; when invisible it is hidden along with other equipment per the hide-equipment-when-invisible config. The empty slot icon is `ibx_lib:slot/empty_elytra_slot` (`assets/ibx_lib/textures/slot/empty_elytra_slot.png`).
- The slot is only opened for players. The slot file is `data/ibx_lib/curios/slots/elytra.json`; the code is `ibx.lib.compat.curios.ElytraCurioSlot` (slot id `SLOT`, `isGlider`, `usableElytras`, `canGlide`), `ibx.lib.mixin.curios.LivingEntityElytraSlotMixin` hooks it into vanilla gliding, and `ibx.lib.compat.curios.client.ElytraCurioRendering` draws it on the back (`CapeLayerMixin` hides the cape); all of it is only loaded when Curios is installed.

---

## 9. Automatic item tags

Items registered with this mod's base classes and interfaces (subclasses included, other mods' items included) automatically join the tags below; no mod has to write them in its data. The rules are in `ibx.lib.registry.AutoItemTags`, and a subclass also satisfies its parent's rules.

| Base class / interface | Tags added automatically |
| --- | --- |
| `IbxMeleeWeaponItem` | `#c:tools`, `#c:tools/melee_weapon` |
| Melee kind classes | Those of `IbxMeleeWeaponItem`, plus their own kind tag (see [2](#2-melee-weapons)); `IbxDoubleAxeItem` also has the axe's, and `IbxTridentItem` also joins `#c:tools/ranged_weapon` |
| `IbxRangedWeaponItem` (interface) | `#c:tools`, `#c:tools/ranged_weapon` |
| `IbxBowItem` | Those of `IbxRangedWeaponItem`, plus `#c:tools/bow` and `#ibx_lib:enchantable/bow` |
| `IbxCrossbowItem` | Those of `IbxRangedWeaponItem`, plus `#c:tools/crossbow` and `#ibx_lib:enchantable/crossbow` |
| `IbxAbstractShieldItem` | `#c:tools`, `#c:tools/shield`, `#ibx_lib:enchantable/shield` |
| `IbxShieldItem` | Those of `IbxAbstractShieldItem`, plus `#c:tools/one_handed_shield` |
| `IbxHeavyShieldItem` | Those of `IbxAbstractShieldItem`, plus `#c:tools/heavy_shield` |
| `IbxMagicWeaponItem` | `#ibx_lib:can_cast_spell`, `#c:tools`, `#c:tools/magic_weapon` |
| `IbxTomeItem` | Those of `IbxMagicWeaponItem`, plus `#c:tools/tome`, `#ibx_lib:enchantable/tome` |
| `IbxStaffItem` | Those of `IbxMagicWeaponItem`, plus `#c:tools/staff`, `#ibx_lib:enchantable/staff` |

- They are real tag members: synced to the client and recognised by commands, JEI and other mods.
- The items are inserted at the front of each tag, so a data pack can take one out with `"remove"`; `"replace": true` does not remove them.
- The ten melee kind tags, plus `#c:tools/magic_weapon`, `#c:tools/tome`, `#c:tools/staff`, `#c:tools/one_handed_shield` and `#c:tools/heavy_shield`, are common tags created by this mod and filled automatically. `#c:tools/sword`, `#c:tools/axe` and `#c:tools/spear` have data files listing the vanilla `#minecraft:swords`, `#minecraft:axes` and `#minecraft:spears`, so vanilla swords, axes and spears are in them too; the rest have no data files. The trident's kind tag is NeoForge's own `#c:tools/trident`, which already contains the vanilla trident; it also joins `#c:tools/ranged_weapon`, like the vanilla trident (NeoForge lists the vanilla trident in both the melee and the ranged tag). The sixteen `#ibx_lib:enchantable/*` tags have data files (the bow, crossbow, sword, axe, spear, trident and shield ones list the matching vanilla items, the rest are empty), each referenced by the vanilla enchantable tags; see [2](#2-melee-weapons), [3](#3-ranged-weapons), [6](#6-shields) and [5](#5-magic-implements).
- Enchantable tags follow the kind only: an item that extends a base class such as `IbxMeleeWeaponItem` or `IbxMagicWeaponItem` directly and belongs to no kind does not join any `#ibx_lib:enchantable/*` tag. To make it enchantable, add it to the matching tag in your own data (or straight to the vanilla `#minecraft:enchantable/durability` and so on).
- The tag keys are in `ibx.lib.registry.TagRegistry`: `CAN_CAST_SPELL`, `TOOLS_MAGIC_WEAPON`, `TOOLS_TOME`, `TOOLS_STAFF`, `TOOLS_ONE_HANDED_SHIELD`, `TOOLS_HEAVY_SHIELD`, and for melee `TOOLS_SWORD`, `TOOLS_DAGGER`, `TOOLS_CUTLASS`, `TOOLS_CLAYMORE`, `TOOLS_SCYTHE`, `TOOLS_FIST`, `TOOLS_HAMMER`, `TOOLS_AXE`, `TOOLS_DOUBLE_AXE`, `TOOLS_SPEAR`, `ENCHANTABLE_BOW`, `ENCHANTABLE_CROSSBOW`, `ENCHANTABLE_SHIELD`, `ENCHANTABLE_SWORD`, `ENCHANTABLE_DAGGER`, `ENCHANTABLE_CUTLASS`, `ENCHANTABLE_CLAYMORE`, `ENCHANTABLE_SCYTHE`, `ENCHANTABLE_HAMMER`, `ENCHANTABLE_FIST`, `ENCHANTABLE_TOME`, `ENCHANTABLE_STAFF`, `ENCHANTABLE_AXE`, `ENCHANTABLE_DOUBLE_AXE`, `ENCHANTABLE_SPEAR`, `ENCHANTABLE_TRIDENT`; `#c:tools/trident` is NeoForge's `Tags.Items.TOOLS_TRIDENT`.

**`#ibx_lib:can_cast_spell`** (items that can cast): right-clicking with one in hand casts the selected spell, and its use duration is fixed at 72000 ticks (like a bow, so it can be held). For an item that is not an Ibx implement to cast, the mod that owns it adds it in `data/ibx_lib/tags/item/can_cast_spell.json`. Don't put items that already have a use duration, such as food and potions, in this tag, or they can never be finished.

---

## 10. Data components

`ibx.lib.registry.DataComponentRegistry` registers five item data components:

| id | Field | Type | Description |
| --- | --- | --- | --- |
| `ibx_lib:auto_fire` | `AUTO_FIRE` | Boolean | Auto fire (see [3](#3-ranged-weapons)). Works on Ibx bows and crossbows and on the vanilla ones when taken over. Missing counts as `false`; it is in no item's default components. Read it with `RangedWeaponApi.isAutoFire`. |
| `ibx_lib:spells` | `SPELLS` | List of spell ids | The spells an item provides, in spell-wheel order. An item with it is a spell container; on an implement it replaces the built-in spells given to the constructor (see [5](#5-magic-implements)). |
| `ibx_lib:counters` | `COUNTERS` | Map of name → `{count, tick}` | General-purpose counts on an item; one item can keep several. Read and write it through `ItemCounters` (see [Item counters](#item-counters)). |
| `ibx_lib:stages` | `STAGES` | Map of name → integer, or `{stage, until, back}` when timed | General-purpose stages on an item, from 1; 0 if never set. Read and write it through `ItemStages` (see [Item stages](#item-stages)). |
| `ibx_lib:state_attributes` | `STATE_ATTRIBUTES` | `{stages}` | Attributes that follow stages, written to the default components by `ItemStateAttributes` at registration (see [Attributes that follow stages](#attributes-that-follow-stages)). |

```
/give @s minecraft:bow[ibx_lib:auto_fire=true]
/give @s minecraft:book[ibx_lib:spells=["examplemod:fireball"]]
/give @s minecraft:stick[ibx_lib:counters={"examplemod:kills":{count:3}}]
/give @s minecraft:stick[ibx_lib:stages={"examplemod:temper":2}]
```

Vanilla components the base classes use:

| Component | Set by |
| --- | --- |
| `attribute_modifiers` | Every base class (the main-hand numbers); for the taken-over vanilla bow and crossbow and the vanilla trident, the default components are changed. |
| `tool`, `weapon` | The melee kind classes (as the vanilla sword, axe and spear; the hammer replaces `weapon`; `IbxTridentItem` sets them itself after the vanilla trident). |
| `kinetic_weapon`, `piercing_weapon`, `attack_range`, `swing_animation`, `minimum_attack_charge`, `damage_type` | `IbxSpearItem` (as the vanilla spear). |
| `use_effects`, `unbreakable` | `IbxMagicWeaponItem` (movement speed while casting; unbreakable when durability is negative). |
| `blocks_attacks`, `break_sound`, off-hand equipment slot | `IbxAbstractShieldItem`. |
| `bettercombat:preset_id` (Better Combat's, only with it installed) | The melee kind classes, `IbxStaffItem`, `IbxHeavyShieldItem` (left-click moves). |

### Item counters

`ibx.lib.item.component.ItemCounters` keeps counts on an item stack, stored in the `ibx_lib:counters` component. One item can keep several counts at once, each under its own name (`Identifier`) and independent of the others; each stores the count and the game time it was last counted.

```java
public class ComboSwordItem extends IbxSwordItem {
    private static final Identifier KILLS = Identifier.fromNamespaceAndPath("examplemod", "kills");
    private static final Identifier COMBO = Identifier.fromNamespaceAndPath("examplemod", "combo");

    // constructor omitted

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        super.hurtEnemy(stack, target, attacker);
        if (!(target.level() instanceof ServerLevel level)) {
            return;
        }
        long now = level.getGameTime();
        // rounds of 3, restarting after 40 ticks without a hit; several targets swept in one tick count once
        if (ItemCounters.cycle(stack, COMBO, now, 3, 40) == 3) {
            target.igniteForSeconds(3.0F);
        }
        if (target.isDeadOrDying()) {
            ItemCounters.set(stack, KILLS, ItemCounters.count(stack, KILLS) + 1, now);
        }
    }
}
```

| Method | Description |
| --- | --- |
| `count(stack, name)` | The current count; 0 if never counted. |
| `set(stack, name, count, tick)` | Sets the count to `count` and its time to `tick`; `count` ≤ 0 removes this counter. |
| `clear(stack, name)` | Removes this counter and leaves the others alone. |
| `countedAt(stack, name, now)` | Whether this counter was already counted at `now`. |
| `cycle(stack, name, now, every, resetTicks)` | Counts once in rounds of `every` and returns which one this is (1 to `every`). Repeated calls in the same tick count once; after more than `resetTicks` without counting it restarts at 1. |
| `peekCycle(stack, name, now, every, resetTicks)` | What `cycle` would return right now, without counting. |

- Use your own mod's namespace for names and define them as constants: a wrong name is no error, it just reads 0.
- Write on the server; the component is saved and synced to the client, so tooltips can call `count` directly.
- A changing count doesn't trigger the re-equip animation; once every counter is cleared the item no longer has the component.
- Items with different counts don't stack.

### Item stages

`ibx.lib.item.component.ItemStages` keeps which stage an item is at, 0 if never set. Stages are kept by name like counters, so one item can have several. Use it for upgrade levels and switchable forms; for something that is only on or off (awakened or not), use 0 and 1, and `cycle(stack, name, 2)` flips it. For numbers that keep changing and need a time, use `ItemCounters`.

| Method | Description |
| --- | --- |
| `ItemStages.get(stack, name)` | The current stage. |
| `ItemStages.set(stack, name, stage)` | Sets the stage with no time limit; ≤ 0 removes it. |
| `ItemStages.setFor(stack, name, stage, ticks, now)` | Sets the stage; `ticks` ticks after `now` it goes back to the previous stage (`stage` - 1). |
| `ItemStages.setFor(stack, name, stage, ticks, now, back)` | Same, but goes to stage `back`, which may be higher; below 0 counts as 0. |
| `ItemStages.ticksLeft(stack, name, now)` | Ticks left on a timed stage; 0 if it isn't timed. |
| `ItemStages.expire(stack, now)` | Moves stages whose time is up. The lib calls it every tick for carried items, so you don't need to. |
| `ItemStages.advance(stack, name, max)` | Goes up one stage, stopping at `max`; returns `true` if it went up, `false` if already at the top. |
| `ItemStages.cycle(stack, name, count)` | Moves to the next of `count` stages (0 to `count` - 1), going back to 0 after the last; returns the new stage. |

- Naming, writing on the server, syncing, no re-equip animation, and different values not stacking all work as for [item counters](#item-counters).
- The top stage isn't stored on the item; the caller passes it.

**A time limit** is optional, set with `setFor`. Pass `level.getGameTime()` as `now`:

```java
long now = level.getGameTime();
ItemStages.setFor(stack, AWAKENED, 1, 200, now);     // awakened for 10 seconds, then back to 0
ItemStages.setFor(stack, TEMPER, 3, 200, now);       // stage 3 for 10 seconds, then back to 2
ItemStages.setFor(stack, TEMPER, 3, 200, now, 1);    // stage 3 for 10 seconds, then back to 1
ItemStages.setFor(stack, TEMPER, 0, 200, now, 3);    // sealed for 10 seconds, then back to 3
```

- The stage it goes back to has no time limit; it doesn't keep dropping one by one.
- Calling `setFor` again while timed restarts the time; `set`, `advance` and `cycle` remove the time limit.
- The server checks players' inventory, equipment and curio slots, and other mobs' equipment. In a chest or on the ground time still runs, but the stage only changes once the item is carried again.

### Attributes that follow stages

`ibx.lib.item.component.ItemStateAttributes` declares, when an item is registered, which attributes a stage adds once reached. When a stage changes, the holder's attributes and the tooltip follow by themselves; the item does nothing.

This sword goes up a stage every 10 kills, hits harder at each stage, and also gains critical chance at stage 3:

```java
public class SoulEaterItem extends IbxSwordItem {
    public static final Identifier SOULS = Identifier.fromNamespaceAndPath("examplemod", "souls");
    public static final Identifier TEMPER = Identifier.fromNamespaceAndPath("examplemod", "temper");

    // constructor omitted

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        super.hurtEnemy(stack, target, attacker);
        if (!(target.level() instanceof ServerLevel level) || !target.isDeadOrDying() || ItemStages.get(stack, TEMPER) >= 3) {
            return;
        }
        int souls = ItemCounters.count(stack, SOULS) + 1;
        if (souls < 10) {
            ItemCounters.set(stack, SOULS, souls, level.getGameTime());
            return;
        }
        ItemCounters.clear(stack, SOULS);
        ItemStages.advance(stack, TEMPER, 3);
    }
}
```

```java
ITEMS.registerItem("soul_eater", p -> new SoulEaterItem(p, ToolMaterial.NETHERITE, 3.0F, -2.4F),
        p -> ItemStateAttributes.on(p)
                .stage(SoulEaterItem.TEMPER, 1, mods -> mods.add(Attributes.ATTACK_DAMAGE, bonus(1.0), EquipmentSlotGroup.MAINHAND))
                .stage(SoulEaterItem.TEMPER, 2, mods -> mods.add(Attributes.ATTACK_DAMAGE, bonus(3.0), EquipmentSlotGroup.MAINHAND))
                .stage(SoulEaterItem.TEMPER, 3, mods -> mods
                        .add(Attributes.ATTACK_DAMAGE, bonus(6.0), EquipmentSlotGroup.MAINHAND)
                        .add(AttributeRegistry.CRITICAL_CHANCE, bonus(0.2), EquipmentSlotGroup.MAINHAND))
                .build());

private static AttributeModifier bonus(double amount) {
    return new AttributeModifier(Identifier.fromNamespaceAndPath("examplemod", "soul_eater_temper"), amount, AttributeModifier.Operation.ADD_VALUE);
}
```

- **For stages of the same name only the highest one reached applies; they don't add up**, so each entry is a total: stage 3 above is +6, not 1 + 3 + 6. A stage without an entry keeps the one below it. Stages of different names are independent and add up.
- Stage 0 adds nothing; the second argument of `stage` starts at 1.
- They are added on top of the item's own attributes; `attribute_modifiers` isn't rewritten.
- Two entries that can be active together can't use the same modifier id for the same attribute, and one stage of a name can't be declared twice; loading fails if they do. Different stages of the same name may share an id.
- Don't reuse the id of one of the item's own modifiers either: the duplicate is ignored, with a warning in the log.
- Works for held items and armor (the slot is part of the modifier); not in curio slots, where Curios uses its own component.

### Rarity

Vanilla item rarity (the `minecraft:rarity` component, which sets the name color) has four tiers. This mod adds two more after them through NeoForge's enum extension; get them from `ibx.lib.item.general.IbxRarities`:

| Tier | id | Name color | Value |
| --- | --- | --- | --- |
| Common | `common` | white `#FFFFFF` | `Rarity.COMMON` |
| Uncommon | `uncommon` | yellow `#FFFF55` | `Rarity.UNCOMMON` |
| Rare | `rare` | aqua `#55FFFF` | `Rarity.RARE` |
| Epic | `epic` | light purple `#FF55FF` | `Rarity.EPIC` |
| Legendary | `ibx_lib:legendary` | gold `#FFAA00` | `IbxRarities.legendary()` |
| Mythic | `ibx_lib:mythic` | red `#FF5555` | `IbxRarities.mythic()` |

Use them like the vanilla rarities, set on the `Properties` when registering:

```java
ITEMS.registerItem("dragon_heart", Item::new, p -> p.rarity(IbxRarities.legendary()));
```

- In commands and data, write the id: `/give @s minecraft:stick[rarity="ibx_lib:legendary"]`.
- Vanilla enchanting raises common and uncommon to rare, and rare to epic; legendary and mythic stay as they are when enchanted.
- The two tiers are added to the vanilla `Rarity` enum, so both server and client need this mod.

---

## 11. Gear sets

Extra attributes and status effects for wearing several items together. Armor, held items (weapons, shields, magic weapons) and curios can all count as pieces; a set is made of any items and does not need armor. The code is in `ibx.lib.gearset`.

```java
public static final GearSet HUNTER = GearSets.register(GearSet.builder(Identifier.fromNamespaceAndPath("examplemod", "hunter"))
        .piece(HUNTER_HELMET)
        .piece(HUNTER_CHESTPLATE)
        .anyOf(HUNTER_BOW, HUNTER_CROSSBOW)   // bow or crossbow, 1 piece in total
        .piece(HUNTER_RING)
        .bonus(2, b -> b.attribute(Attributes.MAX_HEALTH, 4, AttributeModifier.Operation.ADD_VALUE))
        .bonus(4, b -> b
                .attribute(AttributeRegistry.RANGED_DAMAGE, 2, AttributeModifier.Operation.ADD_VALUE)
                .effect(MobEffects.NIGHT_VISION))
        .build());
```

A set is a list of **pieces** plus a few bonus tiers. Each piece counts as 1 at most, and the size of the set is the number of pieces (the one above is a 4-piece set). A tier is active once the number of pieces in place reaches its count; lower tiers stay active.

**`GearSet.builder(id)`**:

| Method | Description |
| --- | --- |
| `piece(item)` | Adds a piece: counts as 1 while this item is in place. |
| `anyOf(items...)` | Adds a piece: counts as 1 while any of the listed items is in place, and still 1 with several of them. |
| `bonus(pieces, config)` | Adds a tier: active once `pieces` pieces are in place. One tier per count; add all pieces before calling it. |
| `build()` | Builds the set; pass it to `GearSets.register`. |

Inside `bonus`:

| Method | Description |
| --- | --- |
| `attribute(attribute, amount, operation)` | Puts an attribute modifier on the wearer while the tier is active and takes it off when the tier drops. The modifier id is `<set namespace>:gearset/<set path>/<pieces>/<index within the tier>`. Flag attributes (such as "spells can crit") take +1 like anything else. |
| `effect(effect)` / `effect(effect, amplifier)` | Keeps a status effect on the wearer while the tier is active: infinite duration, not ambient, no particles, icon shown; removed when the tier drops. `amplifier` is as in `MobEffectInstance`, 0 is level I. |
| `triggers(triggers)` | Trigger hooks for this tier (hits, damage taken, kills, casts...), see [Set trigger hooks](#set-trigger-hooks). Can be called several times. |

**Where an item counts as in place** (decided by the item itself, nothing to configure on the set):

| Place | Rule |
| --- | --- |
| Armor slots (head, chest, legs, feet) | Everything in them counts. |
| Curios slots | Everything in them counts; cosmetic slots do not. Without Curios this row does not exist. |
| Main hand, off hand | Held gear only: items that can be worn in an armor slot, and curios carrying an item tag in the `curios` namespace, do not count while held. |

Rules:

- **A held piece is kept for 1 second after it leaves the hand**: a piece counted through a held item stays for `GearSetHandler.HAND_GRACE_TICKS` (20 ticks) before it drops; taking it back, or holding another item of the same piece, cancels that. Armor and curios drop at once.
- **An item may belong to several sets**, each counted on its own. Within one set an item may appear in only one piece, otherwise an exception is thrown on first use.
- **Several sets can be active at once.** Players and mobs both count.
- **Attributes are transient modifiers**: not saved, re-applied from the worn gear after the entity enters the world. A tier that adds max health does not heal when it comes back (as vanilla armor).
- **Permanent effects and potions**: a potion of the same effect at a higher level is left alone and the set's effect is restored when it runs out; one at the same or a lower level is overridden. When the tier drops, only the effect the set gave is removed (infinite, no particles, same level); effects from elsewhere stay. If it is covered by a stronger potion or beacon at that moment, the copy underneath is removed too, so it does not come back when the stronger one runs out.
- **Items can be passed as `DeferredItem`**: the item is resolved on first use, so a set can be a static field next to the item registration.
- **Register sets during mod loading**: when a set is a static field, make sure its class is loaded from your mod constructor (for example by calling a `register` method on it), otherwise the set does not exist.
- **Set name**: `GearSet#name()`, translation key `gearset.<namespace>.<path>` (`gearset.examplemod.hunter` above).

**`ibx.lib.gearset.GearSets`**:

| Method | Description |
| --- | --- |
| `register(set)` | Registers a set and returns it. Throws on a duplicate id. |
| `all()` / `get(id)` | All sets (in registration order) / by id. |
| `piecesOf(item)` / `setsOf(item)` | The pieces that accept this item / the sets it belongs to; empty when it is in no set. |
| `count(entity, set)` | How many pieces this set counts right now. On the server this is the active count (including the hand grace); on the client it is counted from the current gear. |
| `isActive(entity, set, pieces)` | Whether a tier is active: `count` reaches `pieces`. |
| `countWorn(entity, set)` | How many pieces are in place according to the current gear, without the hand grace. Works on both sides. |
| `isWorn(entity, piece)` | Whether this piece is in place right now, without the hand grace. Works on both sides. |

- Pieces are recounted when an item changes in an armor slot or a hand (`LivingEquipmentChangeEvent`) and when a curio changes, on the server only; the handler is `ibx.lib.gearset.GearSetHandler`. If you change what counts as in place some other way (item tags, for example), call `GearSetHandler.recount(entity)` yourself.
- The state lives in the entity attachment `ibx_lib:gear_sets` (`AttachmentRegistry.GEAR_SETS`), not saved and not synced.

### Set trigger hooks

**`ibx.lib.gearset.SetTriggers`**: the trigger points of a tier. Implement the interface and override what you need, the rest do nothing; attach it with `bonus(pieces, b -> b.triggers(...))`.

```java
public class HunterFourPiece implements SetTriggers {
    @Override
    public void onDamageDealt(LivingEntity wearer, LivingEntity target, DamageSource source, float amount) {
        // heal 10% of the damage after a projectile hit
        if (source.is(DamageTypeTags.IS_PROJECTILE)) {
            wearer.heal(amount * 0.1F);
        }
    }
}

// in the set
.bonus(4, b -> b.triggers(new HunterFourPiece()))
```

| Method | When | What it can do |
| --- | --- | --- |
| `onActivate(wearer)` | The tier has just become active. After an entity is loaded or respawns, its sets become active again and this is called again | Notification only |
| `onDeactivate(wearer)` | The tier has just dropped. Not called when the entity logs out or unloads; only good for cleaning up things that are not saved | Notification only |
| `tick(wearer)` | Every tick while the tier is active (while the wearer is alive) | Notification only |
| `onDealDamage(wearer, target, source, amount)` | The wearer hits something: this mod's base damage (ranged damage, ranged crit) is settled, armor and spell resistance are not applied yet | Return the new damage |
| `onTakeDamage(wearer, source, amount)` | The wearer is hit, same point in time, after the attacker's hooks | Return the new damage |
| `onDamageDealt(wearer, target, source, amount)` | After the hit, damage resolved and health removed; `amount` is the final damage, only called above 0 | Notification only |
| `onDamageTaken(wearer, source, amount)` | After being hit, as above | Notification only |
| `onKill(wearer, victim, source)` | The wearer kills a living entity; kills by summons are credited to the owner | Notification only |
| `onSpellCastStart(wearer, event)` | Before a cast starts, all conditions passed (`SpellCastEvent.Pre`) | `setManaCost`, `setCooldownTicks`, `setCanceled(true)` |
| `onSpellCast(wearer, event)` | After each time a cast takes effect, every pulse of a channel (`SpellCastEvent.Post`) | Notification only |
| `onSummon(wearer, summon)` | After a summon is created | Notification only; effects can be added to the summon |
| `onBlock(wearer, source, blocked)` | A hit is blocked with a raised shield, vanilla shields and this mod's shields alike; `blocked` is the amount blocked | Notification only |
| `onShieldBash(wearer, shield, hits)` | After a shield bash; `hits` are the entities hit, possibly none | Notification only |

- **Server side only**, and only while the tier it is attached to is active; the 1 second of hand grace counts as active.
- **Order**: at the same trigger point, curio hooks (`CurioTriggers`) run first, then set hooks; sets run in registration order, tiers within a set from low to high. Damage changes stack one after another.
- **One hook object is shared by all wearers**: keep per-wearer state on the wearer (an attachment, for example), not in fields of the hook.
- **Cooldowns and proc chances are up to the hook** (for example `Player#getCooldowns`, `wearer.getRandom()`); the framework does not handle them.
- How to tell damage kinds apart, cancelled events not triggering, and who calls the shield bash hook are the same as for [curio trigger hooks](#trigger-hooks).
- `SetTriggers` does not reference Curios classes and works without Curios. Dispatch is in `ibx.lib.gearset.SetTriggerHandler` (activation, deactivation and tick are called by `GearSetHandler`).

### Set tooltips

An item that belongs to a set gets an extra block at the end of its tooltip (after the vanilla attribute lines), nothing to register:

```
Hunter Set [2/4]
Hold [Alt] for set details
```

While Alt is held it expands:

```
Hunter Set [2/4]
 Hunter Helmet
 Hunter Chestplate
 Hunter Bow / Hunter Crossbow
 Hunter Ring
[2] +4 Max Health
[4] +2 Ranged Damage
[4] Night Vision I
```

- **Set name line**: set name plus pieces in place / total pieces, in the accent color. An item in several sets gets one line per set, with a blank line between sets when expanded.
- **Pieces**: item icon plus item name, positive color when in place, disabled color when not; the items of an any-of piece are joined with ` / `.
- **Tiers**: every line starts with `[pieces]`. Active tiers keep their normal colors (the count in the positive color); inactive tiers are entirely in the disabled color.
- **Attribute bonuses and permanent effects are written automatically** (attribute lines as vanilla writes them). For effects that cannot be derived, such as trigger hooks, register lines for the tier from your client entry point with `ibx.lib.client.tooltip.GearSetTooltips.describe(set, pieces, lines)`; they come after the automatic lines, are written like item tooltips (`TooltipLines`) and wrap automatically:

  ```java
  GearSetTooltips.describe(HUNTER, 4, tooltip ->
          tooltip.accept(TooltipLines.body("tooltip.examplemod.hunter.4", TooltipLines.percent(0.1F))));
  ```

- **Pieces are counted from the viewing player's current gear**, without the hand grace.
- **Lang keys**: set name `gearset.<namespace>.<path>`; the format of the set name line `tooltip.ibx_lib.gearset.name` (three arguments: set name, pieces in place, total pieces); the hint line `tooltip.ibx_lib.alt_hint` (`TooltipLines.altHint()`).
- With advanced tooltips (F3+H) the block goes before the durability and item id lines.
- Client side only. A tier with no registered lines, no attributes and no permanent effects is not shown.

---

## 12. Right-clicking while on cooldown

While an item is on the vanilla item cooldown (`player.getCooldowns()`), vanilla stops the right-click before `Item#use` and `Item#useOn` are called, so the item never gets a chance to handle it. This mod adds an overridable method `canUseOnCooldown` to `Item`: items that return `true` still respond to right-clicks while on cooldown. The default is `false`, as in vanilla.

```java
@Override
public boolean canUseOnCooldown(ItemStack stack, Player player, InteractionHand hand) {
    return true;
}
```

It can also depend on the situation, for example only while sneaking:

```java
return player.isShiftKeyDown();
```

- **Right-click only**: in the air and on blocks. Attacks and shield blocking are not covered; the cooldown timer, the overlay on the icon and the result of `isOnCooldown` stay the same.
- **Called on both sides**: the client and the server each decide once, and both must give the same answer.
- **Right-click abilities check the cooldown themselves**: once allowed, `use` and `useOn` also run during the cooldown, so the part of the right-click that needs the cooldown has to check `player.getCooldowns().isOnCooldown(stack)` itself.
- **Do not combine it with the `use_cooldown` component**: for items with this component (`Item.Properties#useCooldown`), vanilla adds the cooldown again after every successful use, including uses allowed during the cooldown, so the remaining time goes back to a full round. Items that allow right-clicks on cooldown should call `player.getCooldowns().addCooldown(stack, ticks)` in `use` instead.
- **The right-click event fires too**: once allowed, NeoForge's `PlayerInteractEvent.RightClickItem` also fires during the cooldown. Curios equips on right-click through it, so curios can be put on while on cooldown; anything else listening to this event runs as well.
- **Off hand**: when the main hand is allowed and its use succeeds, this right-click no longer moves on to the off hand.
- **Only for item classes you write**: it takes an override, so vanilla items and other mods' items are not affected.

**Overriding it in your own mod**: every class extending `Item` can override it directly thanks to interface injection, which makes `Item` implement `ibx.lib.item.general.CooldownUsable` at compile time. Mods depending on this mod need the configuration in their own `build.gradle`, as in [Mob effects](MOB_EFFECT_en.md#3-calling-it-from-your-own-mod), with this entry in `interfaces.json`:

```json
{
  "net/minecraft/world/item/Item": [
    "ibx/lib/item/general/CooldownUsable"
  ]
}
```

```groovy
neoForge {
    interfaceInjectionData {
        from(file('interfaces.json'))
    }
}
```

If you would rather not, let the item class declare `implements CooldownUsable`; it behaves the same in game:

```java
public class ExampleItem extends Item implements CooldownUsable {
    // override canUseOnCooldown as usual
}
```
