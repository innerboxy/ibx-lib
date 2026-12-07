# Configuration

[简体中文](CONFIG.md) | **English**

[← Back to README](../README/README_en.md)

---

## 1. Server config

Config type **SERVER**, saved with the world at `<world>/serverconfig/ibx_lib-server.toml` and synced to clients.

```toml
#是否保留原版跳劈暴击（下落攻击必定暴击）。
#false = 暴击完全由 critical_chance 属性决定。
#true  = 跳劈仍必定暴击，平地攻击另按 critical_chance 判定。
#两种情况下暴击倍率都取 critical_damage，而非原版写死的 1.5 倍。
enableVanillaCritical = false
#隐身时是否连装备一起隐藏。
#true  = 看不见的生物，身上的盔甲、鞘翅、头上戴的南瓜 / 头颅、手里的物品也都不显示；
#false = 原版：只藏身体，装备和手里的物品照常显示。
#旁观者、开了「看见隐身队友」的队友两种情况下都看得见；盔甲架不受影响。
hideEquipmentWhenInvisible = true
#是否修改原版中毒。
#true  = 每次扣血等于中毒等级（I 级 1 点，每级 +1，不封顶），每 10 tick 扣一次（不随等级变），并且不吃受伤无敌时间；
#false = 原版：每次固定 1 点，间隔随等级缩短，受无敌时间限制。
#两种情况下中毒都照原版不会把生物毒死。
modifyVanillaPoison = false
```

| Option | Type | Default | Description |
| --- | --- | --- | --- |
| `enableVanillaCritical` | boolean | `false` | Whether to keep vanilla's guaranteed jump crit. When on, jump attacks always crit and other attacks still roll critical chance (either one counts). Either way the crit multiplier is `critical_damage` (see [Attributes 3](ATTRIBUTE_en.md#3-damage-and-healing-order)). |
| `hideEquipmentWhenInvisible` | boolean | `true` | Whether invisible mobs and players also hide their armor, elytra, worn pumpkins / heads and held items; `false` is vanilla, which only hides the body. Viewers who can see invisible entities (spectators, teammates with "see friendly invisibles") still see them as in vanilla; armor stands are not affected; your own held item in first person still shows. The server's value is used, so players cannot change it on their side. |
| `modifyVanillaPoison` | boolean | `false` | Whether to modify vanilla poison: each tick deals damage equal to the poison level (1 at level I, +1 per level, no cap) every 10 ticks regardless of level, and ignores the hurt invulnerability window; as in vanilla it never kills. See [Mob effects 4](MOB_EFFECT_en.md#4-modifying-vanilla-poison). |

> SERVER configs are only available after a world is loaded. In code, read them through `Config.get(option)`: before the config is loaded (during registration, on the title screen) it returns the default; calling the option's own `get()` throws.

---

## 2. Startup config

Config type **STARTUP**, at `config/ibx_lib-startup.toml`. These options must be settled when items are registered (vanilla items' default attributes and stack sizes are baked in at that point), so they live in the startup config.

```toml
#是否接管原版弓、弩与三叉戟，让它们按本模组的远程属性结算。
takeOverVanillaRangedWeapons = true
#是否把原版里堆叠上限为 16 的物品改成 64。
raiseVanillaStackSizes = true
```

| Option | Type | Default | Description |
| --- | --- | --- | --- |
| `takeOverVanillaRangedWeapons` | boolean | `true` | Whether to take over the vanilla bow, crossbow and trident. When on, the bow and crossbow get ranged damage / draw time attributes, and damage, drawing, loading and crits work like this mod's bows and crossbows; they can't be used from the off hand. Mobs holding vanilla bows and crossbows (skeletons, pillagers…) resolve by attributes too. The vanilla trident gets 8 ranged damage in the main hand, and its thrown damage and crits work like this mod's trident; it can't be used from the off hand, and drowned throwing it resolve by attributes too. When off, vanilla behavior is kept (see [Equipment base classes](EQUIPMENT_en.md)). |
| `raiseVanillaStackSizes` | boolean | `true` | Whether to raise vanilla items that stack to 16 up to 64: signs, hanging signs, banners, snowballs, eggs, ender pearls, buckets, armor stands and honey bottles. Written books stay at 16 (see [Equipment base classes](EQUIPMENT_en.md)). |

- **Restart the game** for changes to take effect.
- **Not synced**: server and client each read their own file. Keep them identical, or the numbers shown on the client (tooltips, draw animation, stack sizes) won't match what the server actually resolves. In multiplayer, modpacks should ship the same file to the server and players.

---

## 3. Client config

Each player's own display and control settings, at `config/ibx_lib-client.toml`, not synced. You can also edit it via this mod's "Config" button in the mod list; the five casting options are also under **Options → Controls → Spell Controls** (a button in the row below "Mouse Settings... / Key Binds..." on the Controls screen). All are read live, so changes in game apply immediately. In code, read them through `ClientConfig.get(option)` (colors through `ClientConfig.color(option)`), which returns the default before the config is loaded.

### HUD and screen

| Option | Type | Default | Description |
| --- | --- | --- | --- |
| `vanillaHud` | boolean | `true` | Whether to use vanilla's health, hunger, armor, air and level display. When `false`, hearts / drumsticks become health and hunger bars (air is drawn on the health bar's frame), the vanilla armor row is hidden and the level number moves to the middle of the XP bar. The cast bar and mana bar don't depend on this option; they show either way, stacked above the health / hunger rows. |
| `alwaysShowManaBar` | boolean | `false` | Whether the mana bar is always shown. When `false` it shows only while mana isn't full and fades out 3 seconds after refilling. |
| `replaceFireOverlay` | boolean | `true` | When burning in first person: `true` shows a fire border at the screen corners (nothing in the middle); `false` shows vanilla's two large sheets of fire (see [Visual effects 4](EFFECT_en.md#4-colored-fire)). |
| `preferSkinCape` | boolean | `false` | What shows on the back while wearing 3D armor with its own cape or wings when the skin has a cape too: `false` shows the armor's, `true` shows the skin cape. Changed in game under Options → Skin Customization; it is the player's own look and is sent to the server, so other players see them the same way (see [Equipment 7](EQUIPMENT_en.md#back-pieces)). |
| `screenShake` | double (0.0–1.0) | `1.0` | Screen shake strength (how much the camera shakes on slams and explosions); `0` turns it off (see [Visual effects 5](EFFECT_en.md#5-screen-shake)). |
| `spellWheelScale` | double (1.0–4.0) | `2.3` | Spell wheel size, where 1 is "just fits 16×16 icons". It shrinks automatically if the screen is too small, but never below 1. |

### Casting controls (also in Options → Controls → Spell Controls)

| Option | Name on screen | Default | Description |
| --- | --- | --- | --- |
| `toggleCastSpell` | Cast Spells | `true` (Toggle) | Toggle: press right-click once to start; the spell fires when the cast completes, and pressing again while casting cancels. Hold: hold right-click to cast, release to cancel. |
| `toggleChannelSpell` | Channel Spells | `false` (Hold) | Toggle: press right-click once to start; stops when out of mana or when pressed again. Hold: hold right-click to channel, release to stop. |
| `spellWheelSelectOnRelease` | Spell Wheel | `true` (Click or Release) | Click or Release: releasing the wheel key selects the slot under the mouse (the empty center changes nothing); left-clicking a slot also works. Click Only: only left-clicking a slot selects it. |
| `targetUnitLockAtStart` | Unit Targeting | `false` (Pick on Effect) | When unit-targeted spells and items (locking one mob) pick their target. Pick on Effect: the target picked at the start is only a fallback; it's picked again under the crosshair when the cast completes or you release. Lock at Start: the target picked at the start is locked; the cast is cancelled if it dies or gets out of range. |
| `targetPointLockAtStart` | Point Targeting | `false` (Pick on Effect) | When point-targeted spells and items pick their point. Pick on Effect: picked again under the crosshair when the cast completes or you release. Lock at Start: fixed when the cast starts. |

The last two are sent to the server and apply immediately (see [Target selection](TARGETING_en.md)).

### Target indicators

Ground indicators while casting (under the locked target, the circle / fan of an area); see [Target selection](TARGETING_en.md).

| Option | Type | Default | Description |
| --- | --- | --- | --- |
| `showTargetSelf` | boolean | `true` | Whether to show your own. |
| `showTargetPlayerAlly` | boolean | `true` | Whether to show those of allied players (ally / enemy is relative to you, by the server's PvP rules and teams). |
| `showTargetPlayerEnemy` | boolean | `true` | Whether to show those of enemy players. |
| `showTargetMobAlly` | boolean | `true` | Whether to show those of allied mobs (your pets, summons…). |
| `showTargetMobEnemy` | boolean | `true` | Whether to show those of enemy mobs (monsters, bosses…). |
| `targetColorAlly` | `#RRGGBB` | `#55D16A` | Color for effects on allies (healing, shields…). |
| `targetColorEnemy` | `#RRGGBB` | `#E5484D` | Color for effects on enemies (damage, debuffs…). |
| `targetColorAll` | `#RRGGBB` | `#F2C230` | Color for effects on everyone, and for point-only markers. |

The three colors are also used by ground warnings (see [Visual effects 2](EFFECT_en.md#2-ground-warnings)); ground warnings ignore the show switches above. An invalid color falls back to the default.

### Attribute panel

The attribute panel left of the inventory (see [Attributes 7](ATTRIBUTE_en.md#7-attribute-panel)); usually changed from the panel's settings screen.

| Option | Type | Default | Description |
| --- | --- | --- | --- |
| `attributePanelOpen` | boolean | `false` | Whether the panel is open (toggled by the scroll button and remembered). |
| `attributePanelShowIcons` | boolean | `true` | Whether each row draws an icon. |
| `attributePanelShowNames` | boolean | `true` | Whether each row shows the attribute name. |
| `attributePanelGroupByMod` | boolean | `false` | Whether to group by mod (with group names); `false` lists everything in one column. |
| `attributePanelHideDefault` | boolean | `false` | Whether to hide attributes still at their default value (listing only those changed by gear, effects, etc.). |
| `attributePanelSort` | `DEFAULT` / `NAME` / `CUSTOM` | `DEFAULT` | Default order / by name / custom (the order set with ▲▼ in the settings screen). |
| `attributePanelOrder` | list of attribute ids | empty | The custom order, used when sorting is `CUSTOM`; unlisted attributes follow in default order. |
| `attributePanelHidden` | list of attribute ids | see description | Attributes not shown in the panel. Hidden by default: camera distance, waypoint transmit / receive range, name tag distance, creative flight; attributes another mod registered as hidden by default are added once when the panel opens (see the next option). |
| `attributePanelDefaultsApplied` | list of attribute ids | empty | Internal record, normally left alone: attributes another mod registered as hidden by default (see [Attributes 7](ATTRIBUTE_en.md#7-attribute-panel)) that have already been hidden for you once. After that, ticking one back on in the settings screen keeps it shown; remove an entry here and the panel hides it for you once more the next time it opens. |

### Other

| Option | Type | Default | Description |
| --- | --- | --- | --- |
| `jadeBossesHiddenOnce` | boolean | `false` | Internal record, normally left alone: whether Jade's "Show Bosses" has already been turned off for you (only matters with Jade installed). Jade shows a boss's health again when you aim at it, duplicating the boss bar, so it's turned off once the first time you join a world; if you turn it back on in Jade it won't be turned off again. Set back to `false` to have it turned off again next time you join. |
