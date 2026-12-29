# 装备基类

**简体中文** | [English](EQUIPMENT_en.md)

[← 返回首页](../README.md)

---

## 1. 简介

本模组提供一组物品基类,别的模组直接用它们或继承它们来注册武器、盾牌、法器、盔甲和饰品。数值由构造参数给定,属性修饰符、伤害结算、标签、动作这些共用的部分由基类处理。

| 想做什么 | 用哪个类 | 见 |
| --- | --- | --- |
| 近战武器(剑、匕首、砍刀、大剑、斧、矛……) | `ibx.lib.item` 下按种类分的类,比如 `IbxSwordItem`、`IbxAxeItem` | [2](#2-近战武器) |
| 弓 | `ibx.lib.item.IbxBowItem` | [3](#3-远程武器) |
| 弩 | `ibx.lib.item.IbxCrossbowItem` | [3](#3-远程武器) |
| 法典 | `ibx.lib.item.IbxTomeItem` | [5](#5-法器) |
| 法杖 | `ibx.lib.item.IbxStaffItem` | [5](#5-法器) |
| 别的种类的法器 | 继承 `ibx.lib.item.general.IbxMagicWeaponItem` | [5](#5-法器) |
| 普通盾(单手,只挡) | `ibx.lib.item.IbxShieldItem` | [6](#6-盾牌) |
| 双手盾(能普通攻击和盾击) | `ibx.lib.item.IbxHeavyShieldItem` | [6](#6-盾牌) |
| 3D 盔甲(穿上的样子由 GeckoLib 画) | `ibx.lib.item.IbxGeoArmorItem` | [7](#7-3d-盔甲) |
| 给原版或别的模组的盔甲换 3D 模型 | `ibx.lib.client.GeoArmorSwaps` | [7](#给已有的盔甲换-3d-模型) |
| 带法术抗性的盔甲材质 | `ibx.lib.item.general.IbxArmorMaterial` | [7](#盔甲材质) |
| 给盔甲加材质以外的属性 | `ibx.lib.item.general.IbxArmorProperties` | [7](#盔甲的物品属性) |
| 饰品(只能戴一个、常驻效果、不惹末影人、死了不掉……) | `ibx.lib.item.IbxCurioItem` | [8](#8-饰品) |
| 攻击、挨打、击杀、施法时触发的饰品 | 继承 `IbxCurioItem`,重写 `ibx.lib.item.general.CurioTriggers` 的方法 | [8](#触发钩子) |
| 鞘翅放在饰品栏里也能滑翔 | 给 Curios 槽位 `elytra` 加格数(默认 0 格) | [8](#鞘翅槽) |
| 套装效果(盔甲、手持物、饰品凑件数) | `ibx.lib.gearset.GearSet`、`GearSets` | [11](#11-套装) |
| 传说、神话两档稀有度 | `ibx.lib.item.general.IbxRarities` | [10](#稀有度) |
| 在物品上记数(吞了几个、打到第几下……) | `ibx.lib.item.component.ItemCounters` | [10](#物品计数) |
| 物品上的阶段(强化到几、现在哪个形态、觉醒没有) | `ibx.lib.item.component.ItemStages` | [10](#物品阶段) |
| 阶段变了属性跟着变 | `ibx.lib.item.component.ItemStateAttributes` | [10](#跟着变的属性) |
| 物品冷却中也能右键 | 重写 `Item` 的 `canUseOnCooldown`(`ibx.lib.item.general.CooldownUsable`) | [12](#12-冷却中也能右键) |
| 不是箭的远程攻击(子弹、飞刀……)的伤害类型 | `ibx.lib.registry.RangedDamageTypeRegistry` | [3](#远程伤害类型) |
| 判断一下伤害是不是近战 | 伤害类型标签 `TagRegistry.IS_MELEE` | [2](#近战伤害类型) |

- **注册方式都一样**:`Item.Properties` 必须先带上物品 id 才能构造物品,所以用 `DeferredRegister.Items#registerItem` 注册,在工厂里使用传进来的 `Properties`;稀有度、防火等也设在它上面。
- **数值挂在主手**:基类把数值烤成主手的属性修饰符,用「基础 id」,tooltip 显示成原版剑那样的深绿合并行(比如「8 远程伤害」)。
- **额外的被动属性照常写**:注册时在 `Properties` 上调 `attributes(...)` 给的属性修饰符,会和基类自己的合并,排在基类的后面,不会互相顶掉(盔甲除外,用 `IbxArmorProperties` 的 `add`,见 [7](#盔甲的物品属性))。同一个属性、同一个修饰符 id、同一个槽位写了两次会在加载时报错。自己写物品基类要加修饰符时,在把 `properties` 交给父类之前调 `ibx.lib.item.general.IbxAttributeModifiers.add(properties, modifiers)`;要包住原版 `sword()` 这类整份改写属性的设置,用 `IbxAttributeModifiers.keeping(properties, p -> p.sword(...))`。
- **左键动作自带**:近战武器、法杖、双手盾在装了 Better Combat 时按种类自带攻击动作,不用写 `weapon_attributes` 文件(见 [2](#手持模型与左键动作))。
- **标签自动加**:物品按基类自动进通用标签,data 里不用写(见 [9](#9-自动物品标签))。3D 盔甲除外。
- **能直接用**:普通装备直接 `new` 基类;有自己机制的再继承,重写对应的方法。

不在本文里的:

- 属性的完整列表、伤害结算的先后顺序见 [属性](ATTRIBUTE.md)。
- 法术、施法流程、法力见 [法术系统](SPELL.md)。
- 选目标(盾击判定用到的阵营、扇形)见 [选目标](TARGETING.md)。
- 配置项的细节见 [配置](CONFIG.md)。

---

## 2. 近战武器

近战武器按种类分成几个类,都在 `ibx.lib.item` 包里,都继承 `ibx.lib.item.general.IbxMeleeWeaponItem`(抽象,不能直接用)。普通武器直接用种类类;有自己机制的(命中附加伤害、特殊操作)继承种类类,写在子类里。

| 类 | 种类 | 原版规则 | 左键动作(Better Combat 预设) | 种类标签 |
| --- | --- | --- | --- | --- |
| `IbxSwordItem` | 剑 | 剑 | `bettercombat:sword`:单手,左右横斩、直刺 | `#c:tools/sword`、`#ibx_lib:enchantable/sword` |
| `IbxDaggerItem` | 匕首 | 剑 | `bettercombat:dagger`:单手,距离 -0.5;双持两把时多一段双手刺 | `#c:tools/dagger`、`#ibx_lib:enchantable/dagger` |
| `IbxCutlassItem` | 砍刀 | 剑 | `bettercombat:cutlass`:单手,左右横斩,距离 -0.25 | `#c:tools/cutlass`、`#ibx_lib:enchantable/cutlass` |
| `IbxClaymoreItem` | 大剑 | 剑 | `bettercombat:claymore`:双手,横斩、直刺、下砸 | `#c:tools/claymore`、`#ibx_lib:enchantable/claymore` |
| `IbxScytheItem` | 镰刀 | 剑 | `bettercombat:scythe`:双手,左右横扫,距离 +0.5 | `#c:tools/scythe`、`#ibx_lib:enchantable/scythe` |
| `IbxFistItem` | 拳套 | 剑 | `bettercombat:fist`:单手,出拳,距离 -0.75 | `#c:tools/fist`、`#ibx_lib:enchantable/fist` |
| `IbxHammerItem` | 战锤 | 剑,另外能打掉盾 | `bettercombat:hammer`:双手,下砸 | `#c:tools/hammer`、`#ibx_lib:enchantable/hammer` |
| `IbxAxeItem` | 斧 | 斧 | `bettercombat:axe`:单手,左右横斩 | `#c:tools/axe`、`#ibx_lib:enchantable/axe` |
| `IbxDoubleAxeItem` | 双刃斧(斧的子类) | 斧 | `bettercombat:double_axe`:双手,横斩、转身斩 | `#c:tools/axe`、`#c:tools/double_axe`、`#ibx_lib:enchantable/axe`、`#ibx_lib:enchantable/double_axe` |
| `IbxSpearItem` | 矛 | 矛 | `bettercombat:spear`:双手,直刺,距离 +1 | `#c:tools/spear`、`#ibx_lib:enchantable/spear` |
| `IbxTridentItem` | 三叉戟 | 三叉戟 | `bettercombat:trident`:单手,直刺 | `#c:tools/trident`、`#c:tools/ranged_weapon`、`#ibx_lib:enchantable/trident` |

四套原版规则:

- **剑**(`Properties#sword`):砍蜘蛛网、竹子快;每次攻击掉 1 点耐久;打不掉盾。
- **斧**(`Properties#axe`):斧类方块按材料的速度挖,等级不够的方块不掉落;每次攻击掉 2 点耐久,挖一个方块掉 1 点;打中举盾的人把盾打掉 5 秒。右键方块同原版斧:依次试剥树皮、刮铜锈、刮蜡,成了掉 1 点耐久;副手拿着能格挡的东西又没蹲下时不触发,让右键去举盾。
- **矛**(`Properties#spear`):左键直刺,一条线上能扎到多个目标,攻击距离比剑长,攻击条转满才能打;右键按住冲刺突刺,伤害看持矛者和目标的相对速度,够快还能击退、把骑着东西的目标撞下来。攻击伤害只有材料加成、没有伤害基数,攻速由「刺一下多久」算出来。
- **三叉戟**(原版没有 `Properties#trident`,`IbxTridentItem` 照原版三叉戟自己设组件):每次攻击掉 1 点耐久;打不掉盾;创造模式拿着不挖方块。主手除了攻击伤害、攻速还挂一条远程伤害;右键按住再松手把戟掷出去,有激流时改成冲刺。见 [三叉戟](#三叉戟)。

战锤在剑的规则上只改一处:打中举盾的人把盾打掉 `IbxHammerItem.DISABLE_BLOCKING_SECONDS`(5)秒,同原版斧。

所有种类都:材料给耐久、修复材料、附魔能力;主手挂攻击伤害、攻速,用原版的基础 id,tooltip 是深绿合并行;自动进 `#c:tools`、`#c:tools/melee_weapon` 和上表的种类标签。

> 不会自动进原版的 `#minecraft:swords`、`#minecraft:axes`、`#minecraft:spears`。
>
> 近战的十一个种类另外自动进本模组的附魔标签,能附原版剑、斧、矛、三叉戟的附魔(战锤、拳套没有横扫之刃)。本模组的 data 把这些标签各自加进了原版对应的 `#minecraft:enchantable/*`:
>
> | 标签 | 自动进的类 | 加进的原版标签 | 能附的附魔 |
> | --- | --- | --- | --- |
> | `#ibx_lib:enchantable/sword` | `IbxSwordItem`(data 里还有 `#minecraft:swords`) | `sweeping`、`melee_weapon`、`durability` | 横扫之刃、锋利、亡灵杀手、节肢杀手、击退、抢夺、火焰附加、耐久、经验修补、消失诅咒 |
> | `#ibx_lib:enchantable/dagger` | `IbxDaggerItem` | `sweeping`、`melee_weapon`、`durability` | 同剑 |
> | `#ibx_lib:enchantable/cutlass` | `IbxCutlassItem` | `sweeping`、`melee_weapon`、`durability` | 同剑 |
> | `#ibx_lib:enchantable/claymore` | `IbxClaymoreItem` | `sweeping`、`melee_weapon`、`durability` | 同剑 |
> | `#ibx_lib:enchantable/scythe` | `IbxScytheItem` | `sweeping`、`melee_weapon`、`durability` | 同剑 |
> | `#ibx_lib:enchantable/hammer` | `IbxHammerItem` | `melee_weapon`、`durability` | 同剑,但没有横扫之刃 |
> | `#ibx_lib:enchantable/fist` | `IbxFistItem` | `melee_weapon`、`durability` | 同剑,但没有横扫之刃 |
> | `#ibx_lib:enchantable/axe` | `IbxAxeItem`,含双刃斧(data 里还有 `#minecraft:axes`) | `sharp_weapon`、`mining`、`mining_loot`、`durability` | 锋利、亡灵杀手、节肢杀手、效率、时运、精准采集、耐久、经验修补、消失诅咒 |
> | `#ibx_lib:enchantable/double_axe` | `IbxDoubleAxeItem` | `sharp_weapon`、`mining`、`mining_loot`、`durability` | 同斧 |
> | `#ibx_lib:enchantable/spear` | `IbxSpearItem`(data 里还有 `#minecraft:spears`) | `lunge`、`melee_weapon`、`durability` | 突进、锋利、亡灵杀手、节肢杀手、击退、抢夺、火焰附加、耐久、经验修补、消失诅咒 |
> | `#ibx_lib:enchantable/trident` | `IbxTridentItem`(data 里还有原版的三叉戟) | `trident`、`durability` | 忠诚、激流、引雷、穿刺、耐久、经验修补、消失诅咒 |
>
> 别的物品想附这些,在自己的 data 里加进对应的标签就行。

### 构造参数

除了矛和三叉戟,都是 `(properties, material, attackDamage, attackSpeed)`:

| 参数 | 类型 | 说明 |
| --- | --- | --- |
| `properties` | `Item.Properties` | 注册工厂传进来的那个。耐久由材料给,不用自己设。 |
| `material` | `ToolMaterial` | 耐久、修复材料、附魔能力;攻击伤害再加上它的加成。斧还用它的挖掘速度和等级。 |
| `attackDamage` | `float` | 伤害基数。显示的攻击伤害 = 本值 + 材料加成 + 空手的 1。 |
| `attackSpeed` | `float` | 攻速基数。显示的攻速 = 本值 + 玩家的 4。 |

矛的参数同原版的 `Properties#spear`,时间都是秒:

| 构造方法 | 说明 |
| --- | --- |
| `IbxSpearItem(properties, material)` | 其余九个数用原版铁矛的(`BASELINE_*` 常量)。 |
| `IbxSpearItem(properties, material, attackDuration, damageMultiplier, delay, dismountTime, dismountThreshold, knockbackTime, knockbackThreshold, damageTime, damageThreshold)` | 全部参数。 |

| 参数 | 说明 |
| --- | --- |
| `attackDuration` | 左键刺一下多久。攻速 = 1 ÷ 本值,刺的动作也放这么久。 |
| `damageMultiplier` | 冲刺突刺的伤害倍率:伤害 = 持矛者攻击伤害的基础值(玩家是 1)+ 相对速度 × 本值(向下取整)。 |
| `delay` | 右键按住多久之后冲刺突刺才开始生效。 |
| `dismountTime` / `dismountThreshold` | 生效后这么久以内,持矛者的速度不低于门槛时能把骑着东西的目标撞下来。 |
| `knockbackTime` / `knockbackThreshold` | 生效后这么久以内,持矛者的速度不低于门槛时带击退。 |
| `damageTime` / `damageThreshold` | 生效后这么久以内,相对速度不低于门槛时有伤害;过了这次冲刺就结束。 |

三叉戟在这四个参数后面多两个,`IbxTridentItem(properties, material, attackDamage, attackSpeed, rangedDamage, thrownType)`,见 [三叉戟](#三叉戟)。

种类类没有自己的钩子(斧的右键除外),要加机制就重写 `Item` 的方法。

```java
public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("examplemod");

// 显示 4 攻击伤害(1 + 铁的 2 + 空手 1)、2 攻速
public static final DeferredItem<IbxDaggerItem> IRON_DIRK = ITEMS.registerItem("iron_dirk",
        p -> new IbxDaggerItem(p, ToolMaterial.IRON, 1.0F, -2.0F));

// 原版铁矛的数值
public static final DeferredItem<IbxSpearItem> IRON_PIKE = ITEMS.registerItem("iron_pike",
        p -> new IbxSpearItem(p, ToolMaterial.IRON));
```

### 手持模型与左键动作

手持显示按武器种类在资源里给,不在物品类里。本模组带通用手持模型,除了三叉戟的两个都以 `minecraft:item/handheld` 为父模型,改了第一、第三人称左右手的显示,贴图填 `layer0`:

| 模型 | 用于 |
| --- | --- |
| `ibx_lib:item/dagger_in_hand` | 匕首类 |
| `ibx_lib:item/cutlass_in_hand` | 砍刀类 |
| `ibx_lib:item/claymore_in_hand` | 大剑类。拿在手里放大到 1.7 倍、双手握的角度;掉在地上的显示也改了(略小、抬高)。 |
| `ibx_lib:item/hammer_in_hand` | 锤类。角度同原版手持,放大到 1.275 倍(第一人称 1.02 倍)。 |
| `ibx_lib:item/double_axe_in_hand` | 双刃斧类。第三人称斜着往上抬、放大到 1.25 倍(厚度不变),第一人称缩到 0.85 倍;掉在地上的显示也改了(抬高、0.94 倍)。 |
| `ibx_lib:item/scythe_in_hand` | 镰刀等长柄武器。竖着握柄,第三人称放大到 2.125 倍;掉在地上的显示也改了。按 32×32 的长贴图配的,物品栏的图标见下面。 |
| `ibx_lib:item/trident_in_hand` | 三叉戟类,平时拿在手里用。父模型是 `minecraft:item/generated`,给斜放的平面贴图用(戟尖在贴图右上角):手里平拿、戟尖朝前,第三人称放大到 1.7 倍、厚度减半。和下一个配对,见 [三叉戟](#三叉戟)。 |
| `ibx_lib:item/trident_throwing` | 三叉戟类,举起来掷的时候用。父模型和贴图要求同上,第三人称把戟翻过来举着。 |

`assets/examplemod/models/item/iron_dirk.json`:

```json
{
  "parent": "ibx_lib:item/dagger_in_hand",
  "textures": {
    "layer0": "examplemod:item/iron_dirk"
  }
}
```

长柄武器一般有两张贴图:拿在手里的长贴图,和物品栏里 16×16 的小图标。做两个模型,在物品模型定义里按显示场景选(同原版的矛)。图标模型 `examplemod:item/iron_scythe` 以 `minecraft:item/generated` 为父模型,手持模型 `examplemod:item/iron_scythe_in_hand` 以 `ibx_lib:item/scythe_in_hand` 为父模型;`assets/examplemod/items/iron_scythe.json`:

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

**左键动作**交给 Better Combat(本模组不依赖它,也不引用它的类;没装就是原版挥臂)。装了时,种类类把上表的预设写进物品的默认组件 `bettercombat:preset_id`,每件武器不用再写 `weapon_attributes` 文件;按物品 id 放的 `data/<命名空间>/weapon_attributes/<物品名>.json` 这时也不再生效。

想换动作,注册时在传进来的 `Properties` 上先调一次 `ibx.lib.compat.BetterCombatCompat.preset(properties, 预设 id)`,种类就不再设默认的:

```java
// 剑的规则,太刀的动作
public static final DeferredItem<IbxSwordItem> IRON_KATANA = ITEMS.registerItem("iron_katana",
        p -> new IbxSwordItem(BetterCombatCompat.preset(p, BetterCombatCompat.builtin("katana")), ToolMaterial.IRON, 3.0F, -2.4F));
```

`BetterCombatCompat.builtin(名字)` 得到 Better Combat 自带的预设 id;自己写的预设文件 `data/examplemod/weapon_attributes/my_blade.json` 的 id 是 `examplemod:my_blade`。

### 三叉戟

`IbxTridentItem` 能近战,也能右键掷出去,操作同原版三叉戟。原版没有 `Properties#trident`,规则由它自己设:材料给耐久、修复材料、附魔能力和伤害加成;每次攻击掉 1 点耐久、打不掉盾、创造模式拿着不挖方块;主手挂攻击伤害、攻速,再挂一条远程伤害(修饰符 id `ibx_lib:base_ranged_damage`),tooltip 都是深绿合并行。

| 参数 | 类型 | 说明 |
| --- | --- | --- |
| `properties` | `Item.Properties` | 注册工厂传进来的那个。 |
| `material` | `ToolMaterial` | 耐久、修复材料、附魔能力;攻击伤害再加上它的加成。 |
| `attackDamage` | `float` | 伤害基数。显示的攻击伤害 = 本值 + 材料加成 + 空手的 1。 |
| `attackSpeed` | `float` | 攻速基数。显示的攻速 = 本值 + 玩家的 4。 |
| `rangedDamage` | `float` | 远程伤害:掷出去打中的伤害。 |
| `thrownType` | `Supplier<? extends EntityType<? extends IbxThrownTrident>>` | 掷出去的实体类型,必须给。 |

原版三叉戟的数值是伤害基数 8、攻速基数 -2.9、远程伤害 8(显示 9 攻击伤害、1.1 攻速)。伤害基数 8 是材料没有加成时的,材料有加成就减掉它,比如用铁给 6。

**右键掷出**:

- 右键按住满 `IbxTridentItem.THROW_THRESHOLD_TIME`(10)tick 再松手才掷得出去,初速度 `THROW_POWER`(2.5),同原版。举戟的姿势跟着原版三叉戟的使用动画走。
- 只认主手:远程伤害只挂在主手,副手右键直接失败。
- 掷一次掉 1 点耐久;只剩 1 点耐久时掷不出去。
- 有激流时不掷出去,改成冲刺:只能在水里或雨里用,骑着东西时不行,同原版。
- 创造模式掷出去手里的不少,掷出去的那把只有创造模式的玩家能捡。

**掷出去的伤害**:

- 伤害是出手那一刻投掷者的远程伤害(`RangedWeaponApi.getRangedDamage`),所以加远程伤害的装备对投掷也生效;暴击在出手时按投掷者的暴击率掷一次。
- 命中时先过戟上的附魔(穿刺),再走本模组弓箭的命中结算(暴击倍率、难度缩放,见 [属性](ATTRIBUTE.md))。伤害类型是原版的 `minecraft:trident`。
- 只打中一个目标,打中后落下;水里不减速;只有主人能捡,捡回来的是掷出去的那一把(附魔、耐久都在)。

**附魔**:自动进 `#ibx_lib:enchantable/trident`,能附原版三叉戟的全部附魔:忠诚、激流、引雷、穿刺,加上耐久、经验修补、消失诅咒。原版引雷的附魔数据只认 `minecraft:trident` 这个实体类型,所以引雷由 `IbxThrownTrident` 按原版的条件在代码里补上:雷暴时打中露天的生物,或者扎在露天的避雷针上,落一道闪电。

**左键动作**:Better Combat 的 `bettercombat:trident`(单手直刺)。

**实体类型**:每把戟要配一个自己注册的实体类型,掷出去的就是它。直接用 `ibx.lib.entity.IbxThrownTrident` 就行,`IbxThrownTrident.type(工厂)` 给出实体类型的构造器,大小、追踪距离、同步间隔同原版三叉戟。

```java
public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, "examplemod");
public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("examplemod");

// 掷出去的实体:直接用基类,或者用自己的子类
public static final DeferredHolder<EntityType<?>, EntityType<IbxThrownTrident>> IRON_TRIDENT_ENTITY = ENTITIES.register("iron_trident",
        key -> IbxThrownTrident.type(IbxThrownTrident::new).build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

// 显示 9 攻击伤害(6 + 铁的 2 + 空手 1)、1.1 攻速、8 远程伤害,同原版三叉戟
public static final DeferredItem<IbxTridentItem> IRON_TRIDENT = ITEMS.registerItem("iron_trident",
        p -> new IbxTridentItem(p, ToolMaterial.IRON, 6.0F, -2.9F, 8.0F, IRON_TRIDENT_ENTITY));
```

客户端在 `EntityRenderersEvent.RegisterRenderers` 里给实体类型注册渲染器 `ibx.lib.client.renderer.IbxThrownTridentRenderer`:

```java
event.registerEntityRenderer(ExampleEntities.IRON_TRIDENT_ENTITY.get(), IbxThrownTridentRenderer::new);
```

渲染器画掷出去的那把戟自己的物品模型,戟尖顺着飞行方向,附魔光效跟着物品走。模型按 `ItemDisplayContext.NONE` 取,下面的物品模型定义里走 `fallback`,拿到的就是手持模型。默认按斜放的平面贴图摆,大小同第三人称手持(`IbxThrownTridentRenderer.DEFAULT_SCALE`,1.7 倍、厚度减半);要别的大小用 `new IbxThrownTridentRenderer<>(ctx, 倍数)`。

**资源文件**:两个手持模型共用一张斜放的长贴图(戟尖在右上角、戟尾在左下角),物品栏另有一张小图标:

| 模型 | 父模型 |
| --- | --- |
| `examplemod:item/iron_trident` | `minecraft:item/generated`(物品栏的小图标) |
| `examplemod:item/iron_trident_in_hand` | `ibx_lib:item/trident_in_hand` |
| `examplemod:item/iron_trident_throwing` | `ibx_lib:item/trident_throwing` |

`assets/examplemod/models/item/iron_trident_in_hand.json`(`iron_trident_throwing.json` 只换父模型):

```json
{
  "parent": "ibx_lib:item/trident_in_hand",
  "textures": {
    "layer0": "examplemod:item/iron_trident_in_hand"
  }
}
```

物品模型定义按显示场景分小图标和手持模型,手持模型再按是否正在使用(`minecraft:using_item`)分平拿和举起来掷,同原版三叉戟。`assets/examplemod/items/iron_trident.json`:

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

**给子类留的钩子**:

| 方法 | 说明 |
| --- | --- |
| `IbxTridentItem#onThrow(level, thrower, thrown, trident)` | 掷出去之前调(服务端,`protected`)。`trident` 已经写好位置、主人、远程伤害和暴击,还没进世界;可以改它的伤害(`IbxThrownTrident#setRangedDamage`)、给它挂数据。`thrown` 是从手里分出来的那一把,耐久已经扣过。 |
| `IbxTridentItem#onThrownHit(level, trident, target, source)` | 掷出去的戟打中生物并造成伤害之后调(服务端),附魔的命中效果已经结算。 |

- 要改飞行、命中本身就继承 `IbxThrownTrident`。子类要留 `(EntityType, Level)` 这个构造方法(物品靠实体类型造它,再调 `initThrown`),注册时用 `IbxThrownTrident.type(MyThrownTrident::new)`。
- 手持模型不是斜放平面贴图的(3D 模型、戟尖朝别的方向),继承 `IbxThrownTridentRenderer` 重写 `applyModelPose(poseStack)`:调用时坐标系的 +X 是飞行方向、原点是实体的位置,把模型摆成戟尖朝 +X。

### 自己做新种类

继承 `IbxMeleeWeaponItem`,构造时交给它两样:这一种武器按什么规则设置物品(`setup`),和默认的左键动作(`preset`)。

```java
public class RapierItem extends IbxMeleeWeaponItem {
    public RapierItem(Item.Properties properties, ToolMaterial material, float attackDamage, float attackSpeed) {
        super(properties, p -> p.sword(material, attackDamage, attackSpeed), BetterCombatCompat.builtin("rapier"));
    }
}
```

- `setup` 用原版的 `sword` / `axe` / `spear`,后面还可以接着改组件(战锤就是在 `sword` 后面把 `weapon` 组件换成能打掉盾的)。注册时给的被动属性,基类会和 `setup` 写的合并。
- `preset` 给 `null` 就不挂预设,用哪份动作由 Better Combat 按物品 id 自己认(它认得 id 里带 `sword`、`axe`、`spear` 这类词的物品)。

### 近战伤害类型

伤害类型标签 `#ibx_lib:is_melee`(键 `TagRegistry.IS_MELEE`)标记近战伤害,data 里放了原版的 `minecraft:player_attack`(玩家攻击)、`mob_attack`、`mob_attack_no_aggro`(生物攻击)、`sting`(蜜蜂蛰)、`mace_smash`(重锤下砸)和 `spear`(矛)。要判断「是不是近战」就用 `source.is(TagRegistry.IS_MELEE)`。原版的 `#minecraft:panic_causes` 包含它,被近战打的动物会受惊逃跑(原版山羊冲撞用的 `mob_attack_no_aggro` 本来不让动物受惊,现在也会)。触发反甲的标签 `#ibx_lib:triggers_thorns` 也包含它,所以近战默认都触发反甲(见 [属性](ATTRIBUTE.md))。

- 原版生物的范围招用的也是 `mob_attack`(劫掠兽咆哮、末影龙扇翅等),同样算近战。
- 自己的近战伤害类型(包括武器用 `minecraft:damage_type` 组件换上的),在 `data/ibx_lib/tags/damage_type/is_melee.json` 里加上它(`"replace": false`)。

---

## 3. 远程武器

弓和弩各自继承原版的 `BowItem` / `CrossbowItem`,共用的部分走接口 `ibx.lib.item.general.IbxRangedWeaponItem` 和 `ibx.lib.api.RangedWeaponApi`。

**两者都有的**:

- **伤害和箭速分开**:发射的瞬间把伤害算好写在箭上(伤害快照),命中时覆盖原版伤害。弓 = 射手的远程伤害 × 蓄力百分比,弩 = 射手的远程伤害。箭速只管弹道手感,不影响伤害。
- **拉弦时间跟着属性走**:满蓄 / 装填所需 tick = 拉弦时间(`ibx_lib:draw_time`)÷ 拉弦速率(`ibx_lib:draw_speed`)× 20,最少 1 tick。
- **暴击**:发射时在服务端按射手的暴击率掷一次,结果记在箭的原版暴击标记上(所以有原版的暴击粒子),伤害倍率在命中时才乘。
- **主手挂远程伤害、拉弦时间**:修饰符 id 为 `ibx_lib:base_ranged_damage`、`ibx_lib:base_draw_time`,tooltip 是深绿合并行。
- **只能主手使用**:修饰符只挂主手,副手右键直接失败。
- **自动射击**:物品栈带 `ibx_lib:auto_fire` 组件时拉满自动放(见下面的 [自动射击](#自动射击))。
- **几支箭同时打中都算**:箭和三叉戟的伤害不被受伤无敌时间挡(见下面的 [远程伤害类型](#远程伤害类型))。
- **标签**:自动进 `#c:tools`、`#c:tools/ranged_weapon`,弓再进 `#c:tools/bow` 和 `#ibx_lib:enchantable/bow`(能附力量、冲击、火矢、无限),弩再进 `#c:tools/crossbow` 和 `#ibx_lib:enchantable/crossbow`(能附多重射击、穿透、快速装填)。两个标签的 data 里分别放了原版的弓、弩;本模组的 data 再把它们分别加进了原版的 `#minecraft:enchantable/bow`、`#minecraft:enchantable/crossbow`,也都加进了 `enchantable/durability`;别的物品想附这些,在自己的 data 里加进对应的标签就行。

属性的定义和命中后的结算步骤见 [属性](ATTRIBUTE.md)。

### 弓 IbxBowItem

| 构造方法 | 说明 |
| --- | --- |
| `IbxBowItem(properties, rangedDamage, drawTime)` | 箭速用基准值,弹药为任意箭(`#minecraft:arrows`)。 |
| `IbxBowItem(properties, rangedDamage, drawTime, arrowVelocity)` | 弹药为任意箭。 |
| `IbxBowItem(properties, rangedDamage, drawTime, arrowVelocity, ammo)` | 全部参数。 |

| 参数 | 类型 | 说明 |
| --- | --- | --- |
| `properties` | `Item.Properties` | 注册工厂传进来的那个。**耐久要自己设**(原版弓 384),不设就不会损坏。 |
| `rangedDamage` | `float` | 远程伤害(满蓄时)。 |
| `drawTime` | `float` | 满蓄秒数;不大于 0 用 `BASELINE_DRAW_TIME`(1.0)。 |
| `arrowVelocity` | `float` | 满蓄时的初速度;不大于 0 用 `BASELINE_ARROW_VELOCITY`(3.0)。 |
| `ammo` | `Predicate<ItemStack>` | 弹药谓词,默认 `ARROW_ONLY`。自定义弹药物品必须是 `ArrowItem` 的子类,否则会被当成普通箭射出去。 |

行为:

- 蓄力百分比是线性的:已蓄力 tick ÷ 满蓄 tick,上限 1。
- 实际箭速 = `getArrowVelocity` × 蓄力百分比。
- 蓄力百分比低于 `getMinCharge`(默认 `MIN_CHARGE` = 0.1)时不发射、不消耗。
- 发射前照常触发 NeoForge 的 `ArrowLooseEvent`。

可重写的方法:

| 方法 | 默认 | 说明 |
| --- | --- | --- |
| `protected float getArrowVelocity(ItemStack stack)` | 构造时给的箭速 | 满蓄时的箭速。要按物品栈动态改就重写。 |
| `protected float getMinCharge(ItemStack stack)` | `0.1` | 发射门槛(蓄力百分比)。 |
| `protected @Nullable Consumer<Projectile> prepareShot(ServerLevel level, Player player, ItemStack stack, float chargePercent)` | `null` | 发射前调一次(服务端,已过门槛、马上要射):在这里结算这一发的额外代价。返回的处理会在每支弹射物写好伤害快照之后、生成进世界之前调用(多重射击每支都调),可以改伤害快照、给弹射物挂数据;返回 `null` 表示不额外处理。 |
| `public float getChargePercent(int chargeTicks, LivingEntity shooter, ItemStack stack)` | 线性 | 蓄力百分比。玩家射击和持弓生物的 AI 都读它。 |
| `protected void shootWithDamage(...)` | — | 发射流程本体:散射、多重射击、耐久同原版,每支箭多写一份伤害快照。一般不用动。 |

```java
public static final DeferredItem<IbxBowItem> LONGBOW = ITEMS.registerItem("longbow",
        p -> new IbxBowItem(p.durability(500), 8.0F, 1.2F));
```

带机制的弓:满弓时伤害 +20%。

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

### 弩 IbxCrossbowItem

| 构造方法 | 说明 |
| --- | --- |
| `IbxCrossbowItem(properties, rangedDamage, drawTime)` | 箭速用基准值,弹药为任意箭,手持的烟花火箭也能装。 |
| `IbxCrossbowItem(properties, rangedDamage, drawTime, arrowVelocity)` | 弹药同上。 |
| `IbxCrossbowItem(properties, rangedDamage, drawTime, arrowVelocity, ammo, allowFireworks)` | 全部参数。 |

| 参数 | 类型 | 说明 |
| --- | --- | --- |
| `properties` | `Item.Properties` | 注册工厂传进来的那个。**耐久要自己设**(原版弩 465),不设就不会损坏。 |
| `rangedDamage` | `float` | 远程伤害。 |
| `drawTime` | `float` | 装填秒数;不大于 0 用 `BASELINE_DRAW_TIME`(1.25)。 |
| `arrowVelocity` | `float` | 发射初速度;不大于 0 用 `BASELINE_ARROW_VELOCITY`(3.15)。 |
| `ammo` | `Predicate<ItemStack>` | 能从背包取用的弹药,默认 `ARROW_ONLY`。自定义弹药物品必须是 `ArrowItem` 的子类。 |
| `allowFireworks` | `boolean` | 手持的烟花火箭能不能当弹药(同原版弩),默认 `true`。 |

行为:

- 拉满的那一刻就在服务端装填,不必松手。
- 装填音效在拉到 20%、50% 和装好时各响一次。
- 装的是烟花火箭时速度照原版,也不写伤害快照(快照只给箭)。
- 发射流程(多重射击等)是原版的,没有弓的 `prepareShot`;要改每支箭,重写 `createProjectile`。

可重写的方法:

| 方法 | 默认 | 说明 |
| --- | --- | --- |
| `protected float getArrowVelocity(ItemStack stack)` | 构造时给的箭速 | 发射初速度。玩家和生物用它射箭都走这个值。 |
| `protected ChargingSounds getChargingSoundsFor(ItemStack stack)` | 附魔给的装填音效,没有就用原版弩的三段 | 装填音效。 |
| `protected Projectile createProjectile(Level level, LivingEntity shooter, ItemStack weapon, ItemStack ammo, boolean isCrit)` | 掷暴击、给箭写伤害快照 | 造一支弹射物。重写时先调 `super`。 |

```java
public static final DeferredItem<IbxCrossbowItem> ARBALEST = ITEMS.registerItem("arbalest",
        p -> new IbxCrossbowItem(p.durability(600), 10.0F, 1.5F));
```

### IbxRangedWeaponItem 与 IbxRangedWeaponStats

- `IbxRangedWeaponItem`:弓弩共同实现的接口。`stats()` 返回构造时给的静态数值;`IbxRangedWeaponItem.appendAutoFireTooltip(stack, tooltip)` 给开了自动射击的物品栈加一行强调色(`UiPalette.ACCENT`,琥珀色)的「自动发射」(语言键 `tooltip.ibx_lib.auto_fire`),弓弩的 `appendHoverText` 已经调过。
- `IbxRangedWeaponStats`:`rangedDamage()`、`drawTime()`、`arrowVelocity()`、`modifiers()`(烤好的主手属性修饰符)。

> 运行时不要直接读 `stats()` 里的远程伤害和拉弦时间,一律走 `RangedWeaponApi` 读射手的属性,护甲、饰品、药水效果和按物品栈覆盖的组件才都能生效。箭速没有对应的属性,直接读 `arrowVelocity()`。

### RangedWeaponApi

`ibx.lib.api.RangedWeaponApi`:远程武器系统的读数入口,物品类、命中结算、拉弓动画都从这里取值。

| 方法 | 说明 |
| --- | --- |
| `isManagedBow(weapon)` | 这把弓走不走本模组的远程系统:`IbxBowItem`(含子类),或开了接管的原版弓(见 [4](#4-原版物品的改动))。其他模组继承原版类的弓不算。 |
| `isManagedCrossbow(weapon)` | 同上,判断弩。 |
| `getFullDrawTicks(shooter, weapon)` | 满蓄(弓)/ 装填(弩)所需 tick = 拉弦时间 ÷ 拉弦速率 × 20,最少 `MIN_FULL_DRAW_TICKS`(1)。两端都能调。 |
| `getChargePercent(chargeTicks, shooter, weapon)` | 弓的线性蓄力百分比:已蓄力 tick ÷ 满蓄 tick,上限 1。 |
| `getRangedDamage(shooter, weapon)` | 射手当前的远程伤害(属性总值)。 |
| `setAmmoRangedDamage(projectile, damage)` | 把伤害快照写到弹射物上。箭命中时用它覆盖原版伤害。 |
| `getAmmoRangedDamage(projectile)` | 弹射物上的伤害快照,`Optional<Float>`;没有(没走本模组系统的箭)则为空。 |
| `isAutoFire(weapon)` | 物品栈的 `ibx_lib:auto_fire` 组件是不是 `true`,没有组件算 `false`。 |
| `tickAutoFire(shooter, weapon, remainingTicks)` | 自动射击的每 tick 判定,在物品的 `onUseTick` 里调,返回是否已释放。只对玩家生效。 |

不继承这两个类的远程武器也能用这套结算:发射时给箭(`AbstractArrow`)写上伤害快照,命中时就按它算。带快照的箭如果有原版暴击标记,命中时会乘射手的暴击倍率,所以暴击标记也要自己按 `CriticalStrikeApi.roll` 掷。

### 自动射击

物品栈带 `ibx_lib:auto_fire=true` 时,拉满的那一刻自动释放:弓直接射出,弩装填完毕;右键一直按着就是连发。

- 只对玩家生效,生物的拉弓和射击由 AI 自己掌握。
- 组件不在物品的默认组件里,只有显式打开的物品栈才带,比如 `/give @s minecraft:bow[ibx_lib:auto_fire=true]`,或代码里 `stack.set(DataComponentRegistry.AUTO_FIRE.get(), true)`。
- 开了的物品在名称正下方多一行琥珀色的「自动发射」。

### 远程伤害类型

原版生物挨一下后有 10 tick(半秒)的受伤无敌时间:这期间伤害不比上一下高的攻击整个作废(箭会被弹开),更高的只扣差值。本模组让远程伤害不受这条限制:

- 伤害类型标签 `#ibx_lib:is_ranged`(键 `TagRegistry.IS_RANGED`)里放了原版的 `minecraft:arrow`、`minecraft:trident` 和本模组的 `ibx_lib:generic_ranged`。本模组的 data 把它加进了原版的 `#minecraft:bypasses_cooldown`,所以这些伤害**不被无敌时间挡**:多重射击的几支箭同时打中都算,几个人、几只骷髅一起射同一个目标也支支都中,每支都有击退和受伤动画。
- 只管自己不被挡:远程打完照原版给目标留无敌时间,上次伤害记成这一下的数值,紧跟着的近战不比它高就被挡、比它高只扣差值(原版的箭本来就这样)。
- 箭、三叉戟还是原版的伤害类型,所以对所有箭和戟都有效:玩家、生物、发射器射出的,别的模组的箭只要用的是原版 `arrow` 伤害类型也算。不看远程接管开关。
- 原版的 `#minecraft:panic_causes` 也包含本标签,被远程打的动物会受惊逃跑(原版的箭、戟本来就会)。

`ibx_lib:generic_ranged`(通用远程伤害,键 `RangedDamageTypeRegistry.GENERIC_RANGED`)给不是箭的远程攻击用,比如子弹、飞刀:`level.damageSources().source(RangedDamageTypeRegistry.GENERIC_RANGED, projectile, owner)`。死亡信息借原版箭的(「被射杀」),消耗、难度缩放同原版的箭;照原版的箭进了 `#minecraft:is_projectile`(弹射物保护能减)、`always_kills_armor_stands`、`panic_causes`。

自己的远程伤害类型想享受同样的规则,在 `data/ibx_lib/tags/damage_type/is_ranged.json` 里加上它(`"replace": false`)。

不想让远程伤害穿过无敌时间,用数据包把标签从原版标签里去掉(NeoForge 的标签文件支持 `remove`),在数据包的 `data/minecraft/tags/damage_type/bypasses_cooldown.json` 里写:

```json
{
  "remove": [
    "#ibx_lib:is_ranged"
  ]
}
```

### 物品模型:拉弓动画

物品模型定义在 `assets/<命名空间>/items/<物品名>.json`。原版弓的拉弓阶段用 `minecraft:use_duration` 配 `scale: 0.05`,等于写死 20 tick 拉满,所以本模组注册了一个数值属性:

- **`ibx_lib:pull`**(`ibx.lib.client.RangedWeaponModelProperties.PULL`):已拉弓 tick ÷ 满蓄 tick,拉满为 1。没在拉的弓、装填完毕的 Ibx 弩为 0。

**弓**:照抄原版 `items/bow.json`,把 `"property": "minecraft:use_duration"` 和 `"scale": 0.05` 换成 `"property": "ibx_lib:pull"`,阈值不变。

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

**弩**:直接照抄原版 `items/crossbow.json`,只换模型 id。原版的 `minecraft:crossbow/pull` 对 Ibx 弩已经按属性算装填时长;想统一写法也可以换成 `ibx_lib:pull`,结果一样。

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

**端弩姿势**(`ibx.lib.client.CrossbowArmPose`):第三人称下,原版只给 `minecraft:crossbow` 摆「端着已装填的弩」的姿势。本模组给所有 `IbxCrossbowItem` 自动补上,不用做任何事。

- 例外:如果你给自己的弩注册了客户端扩展(`IClientItemExtensions`,比如自定义渲染),本模组就不再给它注册(同一物品只能有一份)。这时在自己的 `getArmPose` 里调 `CrossbowArmPose.crossbowHold(entity, stack)`:已装填且没在挥手时返回端弩姿势,否则返回 `null`。

### 生物使用弓弩

- **认得模组弓弩**:骷髅系(`AbstractSkeleton`)认任何 `BowItem` 子类,掠夺者、猪灵认任何 `CrossbowItem` 子类,不用再往 NeoForge 的 `skeleton_usable_bows` 等标签里加。
- **持弓生物**(用 `RangedBowAttackGoal` 的,如骷髅系、幻术师)拿着 Ibx 弓时:拉满武器自己的拉弦时间才松手,蓄力百分比用线性值(`IbxBowItem#getChargePercent`);射出的箭带伤害快照 = 生物的远程伤害 × 蓄力百分比。生物射箭不走物品的发射流程,`prepareShot`、`getArrowVelocity`、`getMinCharge` 只对玩家生效。
- **持弩生物**拿着 Ibx 弩时:装填时长按属性算;发射走物品自己的流程,所以箭速是武器的箭速(原版生物固定 1.6),箭带伤害快照 = 生物的远程伤害,暴击按生物的暴击率掷。
- 生物射中玩家时,伤害照原版按难度缩放。
- 本模组的属性挂在全部生物上,武器在主手时修饰符对生物同样生效。

### 改过的原版附魔

本模组在 `data/minecraft/enchantment/` 下覆盖了三个原版附魔的定义。这三个文件一直生效,不受启动配置的开关控制。

| 附魔 | 文件 | 改了什么 |
| --- | --- | --- |
| 力量 | `power.json` | 多了一条属性效果:主手 `ibx_lib:ranged_damage` +3,每多一级再 +1.5(I~V:3 / 4.5 / 6 / 7.5 / 9)。原版的箭伤害加成留着,没走本模组远程系统的弓照旧;走本模组系统的箭命中时伤害被快照覆盖,只吃属性这一份。 |
| 快速装填 | `quick_charge.json` | 多了一条属性效果:主手 `ibx_lib:draw_time` 每级 -0.25 秒。原版的装填时间效果和装填音效留着,没走本模组系统的弩照旧。生效槽位从主手 + 副手改成只有主手。 |
| 荆棘 | `thorns.json` | 原版的效果(按概率反伤 1~5 点,并多掉 2 点耐久)换成属性效果:每级 `ibx_lib:thorns` +1。生效槽位从 `any` 改成 `armor`。反甲的结算见 [属性](ATTRIBUTE.md)。 |

> 附魔能不能附到你的物品上还是看原版的 `#minecraft:enchantable/*` 标签。`IbxBowItem`、`IbxCrossbowItem` 自动进的 `#ibx_lib:enchantable/bow`、`#ibx_lib:enchantable/crossbow` 已经由本模组的 data 加进原版的 `#minecraft:enchantable/bow`、`#minecraft:enchantable/crossbow`,见上面的「标签」。

---

## 4. 原版物品的改动

`ibx.lib.item.vanilla` 包里的三个类改了原版物品。前两个由启动配置 `config/ibx_lib-startup.toml` 控制;启动配置不同步,服务端和客户端要改成一致,改完重启才生效(见 [配置](CONFIG.md))。

| 类 | 改了什么 | 开关 |
| --- | --- | --- |
| `VanillaRangedWeapons` | 原版弓、弩、三叉戟走本模组的远程系统 | `takeOverVanillaRangedWeapons`,默认 `true` |
| `VanillaStackSizes` | 堆叠上限 16 的物品改成 64 | `raiseVanillaStackSizes`,默认 `true` |
| `VanillaSpawnEggs` | 凋灵、末影龙刷怪蛋放进创造栏 | 无 |

### 原版弓弩

只认 `minecraft:bow` 和 `minecraft:crossbow` 这两个物品本身,其他模组继承原版类的弓弩不碰。

| | 远程伤害 | 拉弦时间 | 箭速 |
| --- | --- | --- | --- |
| 弓(`VanillaRangedWeapons.BOW`) | 6 | 1.0 秒 | 3.0 |
| 弩(`VanillaRangedWeapons.CROSSBOW`) | 7 | 1.25 秒 | 3.15 |

- **数值**:远程伤害、拉弦时间的修饰符烤进两个物品的默认组件(`attribute_modifiers`),tooltip 自动出现;按物品栈覆盖的组件(指令、数据包给的)仍然优先。
- **行为**同 Ibx 弓弩(见 [3](#3-远程武器)):线性蓄力、伤害快照、按暴击率掷暴击(原版是弓满蓄才暴击、玩家的弩箭必定暴击)、副手不能用、支持自动射击;拿着它们的生物也按属性结算,持弩生物按 3.15 的箭速射。
- **拉弓动画**:本模组的 `assets/minecraft/items/bow.json` 把原版弓的定义换成了 `ibx_lib:pull`。关掉开关时这个属性对原版弓按 20 tick 算,和原版一样。
- 判断用 `RangedWeaponApi.isManagedBow` / `isManagedCrossbow`;只想问开关用 `VanillaRangedWeapons.isEnabled()`。

### 原版三叉戟

和原版弓弩用同一个开关,只认 `minecraft:trident` 本身,其他模组继承原版类的三叉戟不碰。

- **数值**:原版的攻击伤害、攻速之外,主手再挂一条远程伤害 8(`VanillaRangedWeapons.TRIDENT_RANGED_DAMAGE`,修饰符 id `ibx_lib:base_ranged_damage`),tooltip 和 `IbxTridentItem` 一样是深绿合并行。8 等于原版掷出去的伤害。完整的修饰符见 `VanillaRangedWeapons.tridentModifiers()`。
- **行为**同 `IbxTridentItem`(见 [三叉戟](#三叉戟)):出手那一刻记下投掷者的远程伤害、按暴击率掷暴击;打中时拿记下的伤害代替原版写死的 8,先过穿刺,再走本模组弓箭的命中结算(暴击倍率、难度缩放)。副手不能用(副手掷出去读不到主手的远程伤害)。掷出去的还是原版的 `minecraft:trident` 实体,忠诚、激流、引雷照原版。
- **溺尸**掷出的原版三叉戟同样记下它的远程伤害(主手那把的 8 加上它身上的效果),不掷暴击,同骷髅射箭。
- 发射器射出的、指令召出的戟没有记下的伤害,打中照原版 8。
- 判断用 `VanillaRangedWeapons.isManagedTrident`。拿在主手时这 8 点会算进持有者的远程伤害属性,读这个属性的地方(比如按远程伤害算的法术)会吃到,同 `IbxTridentItem`。

### 堆叠上限

原版里一组只能叠 16 个的物品改成 64 个(`VanillaStackSizes.STACK_SIZE`)。只认下面这些原版物品本身,别的模组的物品不碰:

| 类别 | 物品 |
| --- | --- |
| 告示牌 | 12 种木头的告示牌(橡木、云杉木、白桦木、丛林木、金合欢木、樱花木、深色橡木、苍白橡木、红树木、竹、绯红木、诡异木) |
| 悬挂式告示牌 | 同上 12 种 |
| 旗帜 | 16 种颜色 |
| 投掷物 | 雪球、鸡蛋、蓝色鸡蛋、棕色鸡蛋、末影珍珠 |
| 其他 | 铁桶(空桶)、盔甲架、蜂蜜瓶 |

- **成书不改**,仍是 16。
- 做法同弓弩:改的是物品的默认组件(`max_stack_size`),按物品栈覆盖的组件仍然优先。
- 装了东西的桶(水桶、熔岩桶等)本来就是 1,不受影响。

### 刷怪蛋

凋灵刷怪蛋、末影龙刷怪蛋在原版里注册了却没进创造栏。本模组把它们按这个顺序接在「刷怪蛋」栏的潜影贝刷怪蛋后面;别的模组已经放进去的就不再放。

---

## 5. 法器

`ibx.lib.item.general.IbxMagicWeaponItem` 是所有施法物品的基类,按种类分子类:`ibx.lib.item.IbxTomeItem`(法典)、`ibx.lib.item.IbxStaffItem`(法杖)。本节只讲物品这一侧,施法流程见 [法术系统](SPELL.md)。

**自带的**:

- **耐久**:施法时按实际扣掉的法力掉耐久,每 4 点法力掉 1 点(`SpellCasting.MANA_PER_DURABILITY`),用光就碎。耐久给负数就是无法破坏:没有耐久条、施法不掉耐久,说明框里显示原版的「无法破坏」。不可堆叠。
- **法术强度**:主手挂 `ibx_lib:spell_power`,修饰符 id `ibx_lib:base_spell_power`,tooltip 是深绿合并行。
- **施法时的移速**:写进原版的 `use_effects` 组件。
- **自带法术**:按法术 id 给,不填为空。
- **右键施法**:自动进 `#ibx_lib:can_cast_spell`,手持右键就是放当前选中的法术。
- **施法动作**:按施法类型放一段玩家动作(要装 Player Animation Library,没装只是手臂不动)。
- **标签**:自动进 `#c:tools`、`#c:tools/magic_weapon`,法典再进 `#c:tools/tome`、`#ibx_lib:enchantable/tome`,法杖再进 `#c:tools/staff`、`#ibx_lib:enchantable/staff`。本模组的 data 把这两个 `#ibx_lib:enchantable/*` 标签加进了原版的 `#minecraft:enchantable/durability`,所以能附耐久、经验修补、消失诅咒。

### 构造参数

`IbxMagicWeaponItem` 和 `IbxTomeItem` 的构造方法相同:

| 构造方法 | 说明 |
| --- | --- |
| `(properties, durability, spellPower)` | 施法移速用基准值,不带法术。 |
| `(properties, durability, spellPower, castMoveSpeed)` | 不带法术。 |
| `(properties, durability, spellPower, spells)` | 施法移速用基准值。 |
| `(properties, durability, spellPower, castMoveSpeed, spells)` | 全部参数。 |

`IbxStaffItem` 有同样的四个(攻速用默认值),另加一个带攻速的:`(properties, durability, spellPower, castMoveSpeed, attackSpeed, spells)`。只想改攻速时 `castMoveSpeed` 给 `BASELINE_CAST_MOVE_SPEED`。

| 参数 | 类型 | 说明 |
| --- | --- | --- |
| `properties` | `Item.Properties` | 注册工厂传进来的那个。耐久由下一个参数设,不用自己设。 |
| `durability` | `int` | 耐久;负数是无法破坏。 |
| `spellPower` | `float` | 法术强度(主手)。 |
| `castMoveSpeed` | `float` | 施法时的移速倍率,截到 0~1,0 是施法时站住不动;负数用 `BASELINE_CAST_MOVE_SPEED`(0.5)。 |
| `spells` | `List<Identifier>` | 自带法术的 id,按法术轮盘里的顺序。id 查不到的跳过,所以可以写别的模组的法术而不依赖它。 |
| `attackSpeed`(只有法杖) | `float` | 主手攻速基数,显示的攻速 = 本值 + 玩家的 4。默认 `DEFAULT_ATTACK_SPEED`(-2.8,显示 1.2)。 |

继承 `IbxMagicWeaponItem` 做新种类的法器、要加自己的属性修饰符时,在把 `properties` 交给父类之前调 `IbxAttributeModifiers.add(properties, modifiers)`(法杖的攻速就是这样加的)。说明框里法强排最前,然后是你加的,最后是注册时给的。

```java
public static final DeferredItem<IbxTomeItem> EMBER_TOME = ITEMS.registerItem("ember_tome",
        p -> new IbxTomeItem(p, 1000, 6.0F, List.of(Identifier.fromNamespaceAndPath("examplemod", "fireball"))));

public static final DeferredItem<IbxStaffItem> OAK_STAFF = ITEMS.registerItem("oak_staff",
        p -> new IbxStaffItem(p, 800, 4.0F, 0.7F));
```

### 自带法术

- 构造时给的法术是物品的默认值。物品栈带 `ibx_lib:spells` 组件时以组件为准,指令、战利品可以覆盖;组件给空列表就是没有法术。
- `getSpells(stack)` 返回这件物品现在提供的法术,`innateSpells(stack)` 始终返回构造时给的那几个。
- 法器实现了 `ibx.lib.spell.SpellContainer`。别的物品要提供法术,给物品栈加 `ibx_lib:spells` 组件就行,不用继承法器。
- **tooltip**:只要物品提供法术,名字下面就多一行「法术:」和每个法术的名字;物品用 `tooltip_display` 隐藏了 `ibx_lib:spells` 组件时不显示。

### 可重写的方法

| 方法 | 默认 | 说明 |
| --- | --- | --- |
| `public Identifier castAnimation(CastType type)` | 法典的三段 `ibx_lib:tome.cast_instant` / `tome.cast_hold` / `tome.cast_channel`;法杖换成 `ibx_lib:staff.cast_*` | 这件法器施法时放的玩家动作,按施法类型(瞬发、吟唱、引导和蓄力共用一段)。法术自己指定了动作时以法术为准。 |
| `public List<Holder<Spell>> getSpells(ItemStack stack)` | 组件优先,否则构造时给的 | 要按物品状态(充能、镶嵌等)变化就重写。 |

`IbxMagicWeaponItem.defaultCastAnimation(type)` 是法典那三段,不是 Ibx 法器的施法物品也用它。`spellPower()` 返回构造时给的法术强度。

### 法典的手持模型

本模组带一对法典的 3D 手持模型:合上的 `ibx_lib:item/tome_in_hand` 和翻开的 `ibx_lib:item/tome_in_hand_open`。书页用本模组自带的贴图,你只要给封面贴图 `cover`:

| `cover` 贴图上的区域(按 16×16 算) | 用在哪 |
| --- | --- |
| (0, 0)~(8, 6) | 封面 |
| (8, 0)~(16, 6) | 封底 |
| (0, 6) 一格 | 封面、封底的侧边 |
| (0, 9) 一格 | 书脊 |

`assets/examplemod/models/item/ember_tome_in_hand.json`(翻开的那个同理,父模型换成 `tome_in_hand_open`):

```json
{
  "parent": "ibx_lib:item/tome_in_hand",
  "textures": {
    "cover": "examplemod:item/ember_tome_cover"
  }
}
```

物品模型定义里用条件 **`ibx_lib:casting`** 切换合上 / 翻开:这件物品正拿在手上施法时为真。和原版 `minecraft:using_item` 的区别是瞬发法术也算(瞬发不挂「使用物品」,但施法动作放着的这段时间里也为真;没装 Player Animation Library 时瞬发不算)。

`assets/examplemod/items/ember_tome.json`:手上用 3D 模型,其余地方(物品栏、掉落物等)用平面图标。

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

### 法杖的手持模型

本模组不带法杖模型。法杖的施法动作(右手抬起、法杖向前倾)按这样的握法做:手持模型沿 +Y 方向、握点在模型中心、第三人称显示不旋转,也就是法杖和手臂垂直。新法杖的手持模型照这个握法摆,就能直接用自带的动作。

法杖主手带攻速修饰符,拿去近战时挥一下的快慢看它。装了 Better Combat 时,法杖默认用 `bettercombat:wand`(单手直刺,常量 `IbxStaffItem.PRESET`),写在物品的默认组件里,不用写 `weapon_attributes` 文件;要换同近战武器(见 [2](#手持模型与左键动作))。

---

## 6. 盾牌

基类 `ibx.lib.item.general.IbxAbstractShieldItem`(抽象)管格挡,子类按单双手分:

| 类 | 说明 |
| --- | --- |
| `ibx.lib.item.IbxShieldItem` | 普通盾(单手盾):只挡,主手副手都同原版盾,能和单手武器一起拿。 |
| `ibx.lib.item.IbxHeavyShieldItem` | 双手盾:主手拿着还能普通攻击和盾击。 |

### 格挡

格挡全走原版的 `blocks_attacks` 组件,由构造参数烤出来:

| 参数 | 类型 | 说明 |
| --- | --- | --- |
| `properties` | `Item.Properties` | 注册时只给耐久和修复材料;`blocks_attacks`、副手装备位、破碎音由基类挂。 |
| `blockDelay` | `float` | 举盾几秒后生效,0 是一举起来就能挡;负数用 `BASELINE_BLOCK_DELAY`(0.25)。 |
| `blockFactor` | `float` | 挡掉的比例 0~1;不大于 0 用 `BASELINE_BLOCK_FACTOR`(1.0,全挡)。 |
| `blockAngle` | `float` | 水平格挡角度:正前方左右各多少度;不大于 0 用 `BASELINE_BLOCK_ANGLE`(90)。 |

- 其余同原版盾:`#minecraft:bypasses_shield` 的伤害挡不住,格挡时掉耐久的算法、格挡音、破碎音都一样。
- 继承原版的 `ShieldItem`,第一人称举盾的显示和原版盾一致。
- 标签:自动进 `#c:tools`、`#c:tools/shield`、`#ibx_lib:enchantable/shield`,再按子类进 `#c:tools/one_handed_shield` 或 `#c:tools/heavy_shield`。`#ibx_lib:enchantable/shield` 的 data 里放了原版的盾牌,本模组的 data 再把它加进原版的 `#minecraft:enchantable/durability`,所以能附耐久、经验修补、消失诅咒(原版盾牌没有专属附魔)。

### 单手盾

| 构造方法 | 说明 |
| --- | --- |
| `IbxShieldItem(properties)` | 格挡数值全用原版盾的。 |
| `IbxShieldItem(properties, blockDelay, blockFactor, blockAngle)` | 自定格挡数值。 |

```java
// 举得快,但只挡 60%、正面左右各 60°
public static final DeferredItem<IbxShieldItem> BUCKLER = ITEMS.registerItem("buckler",
        p -> new IbxShieldItem(p.durability(250).repairable(ItemTags.IRON_TOOL_MATERIALS), 0.1F, 0.6F, 60.0F));
```

### 双手盾

| 构造方法 | 说明 |
| --- | --- |
| `(properties, attackDamage, attackSpeed)` | 格挡数值全用原版盾的。 |
| `(properties, blockDelay, blockFactor, blockAngle, attackDamage, attackSpeed)` | 全部参数。 |

| 参数 | 类型 | 说明 |
| --- | --- | --- |
| `attackDamage` | `float` | 主手普通攻击的伤害基数(显示时加空手的 1)。盾击的伤害也看它。 |
| `attackSpeed` | `float` | 主手攻速基数(显示时加玩家的 4)。 |

- **主手普通攻击**:左键就是原版普通攻击,伤害和攻速来自上面两个参数。
- **被动属性**(比如法术抗性):注册时在 `Properties` 上调 `attributes(...)` 给,会和攻击伤害、攻速合并,排在它们后面。
- **双手和攻击动作**交给 Better Combat(见下面的 [资源文件](#双手盾的资源文件)):主手拿着它时副手被当成空手。没装 Better Combat 时不限双手,副手照常拿东西,普通攻击是原版挥臂。
- **盾击**:主手举盾时按左键。举着它时左键只能是盾击,这期间的普通攻击会被取消。
- 盾击只认主手。放在副手时没有盾击:装了 Better Combat 被当成空手,没装就是一面原版盾。
- 装了 JEI 时,`#c:tools/heavy_shield` 里的物品(双手盾自动进这个标签)在 JEI 里多一页信息,讲盾击怎么用(语言键 `jei.ibx_lib.info.heavy_shield.*`)。

### 盾击流程

1. **客户端输入**(`ibx.lib.client.ShieldInput`):主手拿着双手盾并按着右键时,左键不再交给原版和 Better Combat。盾举着、盾击不在冷却时按下左键,发一个 `ShieldBashPayload`(`ibx_lib:shield_bash`,没有数据)。
2. **服务端校验** `ShieldApi.tryBash(player)`:主手是双手盾、主手正举着、冷却已过,才调 `shield.bash(player, stack)`。
3. **`IbxHeavyShieldItem#bash`** 依次:
   - `ShieldApi.markBash` 记下这次盾击,状态同步给自己和周围玩家;
   - 挥臂、播放音效;
   - 趁盾还举着调 `onBash` 结算,打中的生物再交给饰品的触发钩子(见 [8](#触发钩子));
   - 进原版物品冷却 `bashCooldownTicks()` 并停止使用(同被斧子打掉,但不响破碎音)。右键还按着的话,冷却一过会自动重新举起。
4. **`onBash` 默认**:掷一次暴击,`bashTargets` 里的每个目标挨一下 `bashHit`,打中的再走 `onBashHit`。
5. **客户端**收到同步过来的盾击状态时触发 `ShieldBashEvent`,盾击动作靠它放。

盾击冷却就是盾的原版物品冷却:快捷栏上显示冷却,冷却期间盾举不起来、不能格挡,也不能再盾击。

### 盾击的可重写方法

数值(具体某面盾重写来调):

| 方法 | 默认 | 说明 |
| --- | --- | --- |
| `protected int bashCooldownTicks()` | `BASH_COOLDOWN_TICKS` = 20 | 盾击后的物品冷却 tick,期间盾举不起来。 |
| `protected double bashRange()` | `BASH_RANGE` = 2.5 | 打击范围:前方多少格。 |
| `protected float bashHalfAngle()` | `BASH_HALF_ANGLE` = 45 | 打击范围:正前方左右各多少度。 |
| `protected float bashKnockback()` | `BASH_KNOCKBACK` = 0.6 | 受伤本身的击退之外再推多少;击退属性和击退附魔另加。 |

结算:

| 方法 | 默认 | 说明 |
| --- | --- | --- |
| `protected void onBashHit(ServerPlayer player, ItemStack stack, LivingEntity target, boolean critical)` | 什么都不做 | 打中一个目标之后(伤害、击退已结算)的附加效果,比如定身、点燃、减速。最常重写的就是它。 |
| `protected List<LivingEntity> bashTargets(ServerPlayer player)` | 扇形里看得见的敌方,近的先挨;无敌的、弹射物打不中的不算 | 盾击打到谁。 |
| `protected boolean bashHit(ServerPlayer player, ItemStack stack, LivingEntity target, boolean critical)` | 伤害 = 玩家的攻击伤害,暴击时 ×(1 + 暴击伤害);附魔、耐久、统计同普通攻击,不带横扫。目标真受了伤才算打中(被盾挡住、无敌帧里不算),打中再给击退 | 打一个目标,返回打中没有。 |
| `protected List<LivingEntity> onBash(ServerPlayer player, ItemStack stack)` | 上面那一套,返回打中的生物 | 要把盾击的效果整个换掉就重写它;返回值交给饰品的 `onShieldBash`。 |
| `public void bash(ServerPlayer player, ItemStack stack)` | 冷却、挥臂、结算、盾失效 | 盾击的框架,一般不重写。 |
| `public Identifier bashAnimation()` | `ibx_lib:shield.bash` | 盾击放一遍的玩家动作。 |
| `public Identifier guardAnimation()` | `ibx_lib:shield.guard` | 主手举盾时循环放的玩家动作。 |

```java
public class TowerShieldItem extends IbxHeavyShieldItem {
    public TowerShieldItem(Item.Properties properties) {
        super(properties, 5.0F, -3.0F);
    }

    @Override
    protected int bashCooldownTicks() {
        return 100;
    }

    /** 盾击打中的目标减速 2 秒。 */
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

### ShieldApi、ShieldBash 与 ShieldBashEvent

`ibx.lib.api.ShieldApi`:

| 方法 | 说明 |
| --- | --- |
| `isRaisingHeavyShield(entity)` | 主手正举着一面双手盾(盾击的前提)。两端都能读。 |
| `isBashReady(entity)` | 盾击冷却过了没(主手那面盾不在物品冷却里)。两端都能读。 |
| `getState(entity)` | 盾击状态 `ShieldBash`,没出过盾击为 `null`。 |
| `tryBash(player)` | 校验后出盾击。只在服务端调。 |
| `markBash(entity)` | 记下这次盾击的时刻并同步。只在服务端调,`bash` 里已经调过。 |

- `ibx.lib.api.ShieldBash`:记录 `lastBashTick`(上一次盾击的世界时刻,没出过为 -1);冷却不记在这里,是物品冷却。不存盘,同步给自己和周围玩家。读写走 `ShieldApi`。
- `ibx.lib.api.event.ShieldBashEvent`:某个生物出了一次盾击,发在 `NeoForge.EVENT_BUS` 上,**只在客户端触发**,自己和周围玩家的都会收到。`getEntity()`、`getState()`。

### 格挡与盾击的动作

`ibx.lib.client.ShieldAnimations` 用 Player Animation Library 放动作,自己和周围玩家都能看到。Player Animation Library 是可选的,没装时不放动作,其余照常。

- **格挡**:主手举着双手盾时循环放 `guardAnimation()`,放下时淡回原来的姿势。只管第三人称,第一人称照原版画举盾。
- **盾击**:收到 `ShieldBashEvent` 时放一遍 `bashAnimation()`,从格挡姿势起手,第一人称也显示。
- 动作按右手做,主手是左手时整段镜像。动画文件不存在就什么都不放。
- 要换动作:重写 `guardAnimation()` / `bashAnimation()`,返回自己的动画 id。动画文件放在自己模组的 `assets/<命名空间>/player_animations/` 下,id 是「命名空间:文件里 `animations` 下的动画名」,和文件名无关。

本模组的 `assets/ibx_lib/player_animations/shield_attack.json` 里有五段:`shield.guard`、`shield.bash`,以及给 Better Combat 用的 `shield.pose`、`shield.attack_swipe`、`shield.attack_slam`。

### 双手盾的资源文件

**Better Combat**:本模组带一份预设 `data/ibx_lib/weapon_attributes/heavy_shield.json`(id `ibx_lib:heavy_shield`,常量 `IbxHeavyShieldItem.PRESET`):双手持握、站姿 `ibx_lib:shield.pose`、攻击距离 -0.5,普通攻击两段——横扫(120°)和下砸(90°,伤害 ×1.2)。双手盾默认就用它,写在物品的默认组件里,不用每面盾再写 `weapon_attributes` 文件。想换,注册时调 `BetterCombatCompat.preset`,同近战武器(见 [2](#手持模型与左键动作))。

**手持显示**:本模组带两个只有显示变换(`display`)的父模型,几何和贴图由你的模型自己给:

| 模型 | 用于 |
| --- | --- |
| `ibx_lib:item/heavy_shield_in_hand` | 没举盾时 |
| `ibx_lib:item/heavy_shield_in_hand_blocking` | 举盾时。和上一个只差第一人称的显示(换成原版举盾的位置)。 |

物品模型定义用 `minecraft:using_item` 分两支,两支的模型分别以这两个为父模型:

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

两支除了第一人称,其他显示必须一样:

- 第三人称不一样的话,盾击那一下会停止使用、换回没举盾的显示,盾会在手里转一下。
- 物品栏里的这面盾举着时也走举盾那一支,缺了 `gui` 显示图标就会变。

---

## 7. 3D 盔甲

`ibx.lib.item.IbxGeoArmorItem`:穿上的样子由 GeckoLib 画的盔甲件。它只管「穿上长什么样」,护甲、耐久、穿戴部位、修复材料照常由注册时的物品属性给,见下面的 [盔甲材质](#盔甲材质) 和 [盔甲的物品属性](#盔甲的物品属性)。

> 用它必须装 GeckoLib:本模组对 GeckoLib 是可选依赖,你的模组要自己把它设成必需。

| 构造方法 | 说明 |
| --- | --- |
| `IbxGeoArmorItem(properties, model)` | 没有自发光贴图。 |
| `IbxGeoArmorItem(properties, model, glow)` | `glow` 为 `true` 时再叠一层自发光贴图。 |

| 参数 | 类型 | 说明 |
| --- | --- | --- |
| `properties` | `Item.Properties` | 注册时给好材质和部位:用 `IbxArmorProperties`,或者原版的 `humanoidArmor`。 |
| `model` | `Identifier` | 模型 id。一套盔甲的几件传同一个,共用一个模型、一张贴图。 |
| `glow` | `boolean` | 有没有自发光贴图,不填就是 `false`。没有这张图却传 `true` 会画出缺失贴图。 |

```java
private static final Identifier PLATE_MODEL = Identifier.fromNamespaceAndPath("examplemod", "bone_plate");

public static final DeferredItem<IbxGeoArmorItem> BONE_HELMET = ITEMS.registerItem("bone_helmet",
        p -> new IbxGeoArmorItem(IbxArmorProperties.of(p, BONE_MATERIAL, ArmorType.HELMET).build(), PLATE_MODEL, true));
public static final DeferredItem<IbxGeoArmorItem> BONE_CHESTPLATE = ITEMS.registerItem("bone_chestplate",
        p -> new IbxGeoArmorItem(IbxArmorProperties.of(p, BONE_MATERIAL, ArmorType.CHESTPLATE).build(), PLATE_MODEL, true));
```

### 盔甲材质

`ibx.lib.item.general.IbxArmorMaterial`:一套盔甲共用的材质。原版 `ArmorMaterial` 的那几项都在,护甲后面多一项每个部位的法术抗性。原版材质是 record、继承不了,所以这是单独的一个类,参数顺序照原版。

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

| 参数 | 类型 | 说明 |
| --- | --- | --- |
| `durability` | `int` | 耐久倍率:每件耐久 = 部位基数(头 11、胸 16、腿 15、脚 13)× 本值。 |
| `defense` | `Map<ArmorType, Integer>` | 各部位的护甲值。 |
| `spellResistance` | `Map<ArmorType, Integer>` | 各部位的法术抗性。没填或填 0 的部位不带这条属性。 |
| `enchantmentValue` | `int` | 附魔能力。 |
| `equipSound` | `Holder<SoundEvent>` | 穿戴音效。 |
| `toughness` | `float` | 盔甲韧性,每件都是这个值。 |
| `knockbackResistance` | `float` | 击退抗性,每件都是这个值。0 就不带这条属性。 |
| `repairIngredient` | `TagKey<Item>` | 修复材料。 |
| `assetId` | `ResourceKey<EquipmentAsset>` | 装备资源 id。 |

| 方法 | 说明 |
| --- | --- |
| `IbxArmorMaterial.pieces(helmet, chestplate, leggings, boots)` | 四个部位各一个数值,填 `defense`、`spellResistance` 都用它。 |
| `IbxArmorMaterial.of(material, spellResistance)` | 照一个原版 `ArmorMaterial`,再给每个部位配上法术抗性。 |
| `toVanilla()` | 去掉法术抗性的原版 `ArmorMaterial`,别处要原版材质时用。 |
| `createAttributes(type)` | 这个部位的属性修饰符。 |

- **tooltip 的顺序**:护甲、法术抗性、韧性、击退抗性。
- 只用来注册人形盔甲。狼铠、马铠这类走原版 `Item.Properties` 的方法,传 `toVanilla()`,法术抗性不会带上。

### 盔甲的物品属性

`ibx.lib.item.general.IbxArmorProperties`:给一件人形盔甲配物品属性。材质自带护甲、法术抗性、韧性、击退抗性,在这之上逐条加这件自己的属性。它和 3D 盔甲无关,普通盔甲(原版盔甲层画的)也能用。

```java
public static final DeferredItem<IbxGeoArmorItem> BONE_HELMET = ITEMS.registerItem("bone_helmet",
        p -> new IbxGeoArmorItem(IbxArmorProperties.of(p, BONE_MATERIAL, ArmorType.HELMET)
                .add(Attributes.MAX_HEALTH, 2)
                .fireResistant()
                .build(), PLATE_MODEL, true));
```

| 方法 | 说明 |
| --- | --- |
| `IbxArmorProperties.of(properties, material, type)` | 起头:相当于 `properties.humanoidArmor(material, type)`,属性从材质自带的那几条开始。`material` 传 `IbxArmorMaterial`,也可以传原版的 `ArmorMaterial`(没有法术抗性)。 |
| `add(attribute, amount)` | 加一条属性,直接加数值。 |
| `add(attribute, amount, operation)` | 加一条属性,自己指定运算方式(按百分比加的用 `ADD_MULTIPLIED_BASE`)。 |
| `fireResistant()` | 防火:掉进岩浆、火里不烧。 |
| `build()` | 得到 `Item.Properties`,后面还可以接着设稀有度等。之后不要再调 `Properties#attributes`,会把上面加的全盖掉。 |

- 加的修饰符 id 都同原版护甲的 `minecraft:armor.<部位>`(一个部位只穿得下一件,不会撞)。所以**一件上同一种属性只能有一条**:材质已经给的护甲、法术抗性、韧性、击退抗性不能再 `add`,重复了会在注册时抛异常。要调这几项就改材质。
- 只要属性修饰符、不要 `Item.Properties` 时(比如在 `ModifyDefaultComponentsEvent` 里改已有物品),用 `IbxArmorProperties.modifiers(material, type)`(`material` 同样两种都收):同样的 `add`,另有 `remove(attribute)` 去掉材质给的某一种属性,`build()` 得到 `ItemAttributeModifiers`。

### 资源文件

模型 id `examplemod:bone_plate` 对应:

| 文件 | 说明 |
| --- | --- |
| `assets/examplemod/geckolib/models/armor/bone_plate.geo.json` | 模型,几件都在这一个文件里。 |
| `assets/examplemod/textures/armor/bone_plate.png` | 贴图。 |
| `assets/examplemod/textures/armor/bone_plate_glowmask.png` | 自发光贴图,`glow` 为 `true` 时才用。发光的像素照抄贴图上的颜色,其余透明。 |

骨骼名同 GeckoLib 的盔甲模板,每件只画自己部位的骨骼(连同它下面的子骨骼):

| 物品的部位 | 画的骨骼 |
| --- | --- |
| 头盔 | `armorHead` |
| 胸甲 | `armorBody`、`armorRightArm`、`armorLeftArm` |
| 护腿 | `armorRightLeg`、`armorLeftLeg`、`armorWaist` |
| 靴子 | `armorRightBoot`、`armorLeftBoot` |

- **护腿的腰** `armorWaist`(`IbxGeoArmorRenderer.WAIST_BONE`)可以没有。GeckoLib 的盔甲模板里护腿只有两条腿,这根是本模组加的:护腿那件画它,跟着身体动(同原版护腿腰上那一圈),骨骼放在 `bipedBody` 下面、轴心同 `armorBody`。同时穿着胸甲时,腰的贴身层比胸甲的小一圈才不会抢面。

- **物品栏图标**是普通的物品模型,和 3D 模型无关,照常写 `items/<物品名>.json` 和物品贴图。
- **装备资源 id**:材质里的 `assetId` 仍然要填,但原版盔甲层不画这件盔甲,不用写对应的 `equipment/*.json`。盔甲纹饰走的是原版盔甲层,所以纹饰不会显示。
- **标签**:盔甲不在 [9](#9-自动物品标签) 的自动标签里。要能附魔,在自己的 data 里把物品加进 `#minecraft:head_armor`、`#minecraft:chest_armor`、`#minecraft:leg_armor`、`#minecraft:foot_armor`。
- **原版第一人称的手臂**上不画盔甲,同原版和 GeckoLib 的默认行为。

### 第一人称动作

Player Animation Library 播第一人称动作(比如 Better Combat 的攻击)时,会把玩家自己的身体临时画出来。它只会藏原版盔甲层画的盔甲,GeckoLib 盔甲不走那条路,不处理的话头盔会糊在镜头上。

渲染器 `ibx.lib.client.renderer.IbxGeoArmorRenderer` 照它对原版盔甲的规矩处理这一遍:

- 头盔、护腿、靴子不画。
- 胸甲不画身体;手臂只有动作打开了「第一人称显示盔甲」、并且显示那只手时才画。
- 第三人称、别的玩家、物品栏里的人物预览、睡觉时照常画。没装 Player Animation Library 时没有这一遍,也照常画。

要自己判断这一遍(比如给别的不走原版盔甲层的东西用),用 `ibx.lib.compat.playeranim.PlayerAnimFirstPerson`,只在客户端用:

| 方法 | 说明 |
| --- | --- |
| `isFirstPersonPass(state)` | 这份实体渲染状态是不是正被当作第一人称那一遍来画。 |
| `showsArmArmor(state, arm)` | 那一遍里这只手臂上的盔甲画不画;不是那一遍时返回 `false`。 |

没装 Player Animation Library 时两个方法都返回 `false`,不会碰到它的类,不用先判断装没装。只想问装没装,用 `ibx.lib.compat.PlayerAnimCompat.isLoaded()`。

### 会摆的披风

模型里名字以 `sway_` 开头的骨骼(`IbxGeoArmorRenderer.SWAY_PREFIX`)会被当作垂着的布:穿在玩家身上时,它们跟着原版披风的摆动量转——跑起来往后扬、横着走往一边偏、走路时随步子轻抖。不用写代码,只要骨骼这样起名。

- **搭法**:几段披风做成一根套一根的骨骼链,挂在部位骨骼下面,比如 `armorBody > sway_cape_0 > sway_cape_1 > sway_cape_2`。每根骨骼的轴心放在这一段的上沿;披风平时往后飘多少,写成骨骼自带的转角(相对上一段)。摆动是加在这个转角之上的。
- **怎么分**:整条链合起来和原版披风扬起一样多。最上面一段占六成,往下每一段再加两成,所以越靠下摆得越开;左右偏只加在最上面一段。
- **只管玩家**:摆动量取自玩家身上的原版披风状态,算法同原版。盔甲架、僵尸这些穿上时不动,保持模型里的样子。
- **哪个部位都行**:骨骼挂在哪个部位骨骼下面,就跟着那一件画;一般挂在 `armorBody` 下面,跟着胸甲。

### 背上的部件

玩家背上还可能有鞘翅(饰品栏的[鞘翅槽](#鞘翅槽))和皮肤自带的披风,和盔甲背后的披风、翅膀叠在一起会互相穿插。所以背上同一时刻只画一样:把盔甲背后的东西放进胸甲模型里名叫 `armorBack` 的骨骼(`IbxGeoArmorRenderer.BACK_BONE`),该让开时它下面的东西整组不画。不用写代码,只要骨骼这样起名。

- **搭法**:`armorBack` 是一根没有方块的空骨骼,挂在 `armorBody` 下面、轴心同 `armorBody`;背上的东西挂在它下面,比如 `armorBody > armorBack > sway_cape_0 > sway_cape_1 > sway_cape_2`。会摆的(`sway_`)、会浮动的(`float_`)照常动,不会动的硬件(背包、箭袋)也能放。
- **放什么**:只放「背上有鞘翅时不该出现」的东西。背后的下摆、燕尾这些不挡鞘翅的留在 `armorBody` 下面,就一直画。
- **谁让谁**:

| 背上有什么 | 画哪个 |
| --- | --- |
| 鞘翅槽里的鞘翅(这一格在显示) | 鞘翅;盔甲的背部件和皮肤披风都不画 |
| 盔甲的背部件 + 皮肤披风 | 盔甲的背部件;玩家开了「皮肤披风优先」时画皮肤披风 |
| 只有其中一样 | 就画那一样 |

- **皮肤披风优先**:每个玩家管自己的样子,在 选项 → 皮肤自定义 里改(客户端配置 [`preferSkinCape`](CONFIG.md),默认关)。改了会告诉服务端,别的玩家看他也按他的选择画。没有披风、或者在皮肤自定义里把披风关了的玩家,这个开关不起作用,照常画盔甲的背部件。
- **换了 3D 模型的盔甲**([给已有的盔甲换 3D 模型](#给已有的盔甲换-3d-模型))同样算:换成的模型里有 `armorBack` 就按上面的规矩来。
- 模型里没有 `armorBack` 的盔甲不受影响,皮肤披风照原版画。

要自己判断(比如给别的画在背上的东西用),用 `ibx.lib.compat.geckolib.ArmorBackRendering`,只在客户端、装了 GeckoLib 时用:

| 方法 | 说明 |
| --- | --- |
| `yields(entity)` | 这个生物背上这一帧是不是让给了鞘翅或皮肤披风(盔甲的背部件不该画)。 |
| `hasBack(stack)` | 这件物品穿在胸甲栏时画出来的模型带不带 `armorBack`。 |

### 悬浮的小件

模型里名字以 `float_` 开头的骨骼(`IbxGeoArmorRenderer.FLOAT_PREFIX`)会一直缓缓上下浮动,适合悬在身边、不挨着身子的东西(星片、符文、小球)。不用写代码,只要骨骼这样起名。

- **搭法**:每个要单独浮动的小件放进自己的一根骨骼,挂在部位骨骼下面,比如 `armorBody > float_shard_0`、`armorBody > float_shard_1`。骨骼在模型里的位置就是浮动的中点。
- **怎么动**:3 秒(60 刻)一个来回,离中点最远 1 个像素。每根骨骼按名字错开起伏,所以几件不会齐上齐下;名字不变,错开的样子就不变。
- **谁穿都动**:玩家、盔甲架、僵尸身上都浮动;拿不到穿戴者的时候停在中点。
- **要改幅度或快慢**:写一个渲染器子类,重写 `floatBone(snapshot, name, age)`。
- 可以和 `sway_` 一起用:`sway_` 骨骼下面的 `float_` 骨骼先跟着摆、再自己浮动。

### 给已有的盔甲换 3D 模型

`ibx.lib.client.GeoArmorSwaps`:不是 `IbxGeoArmorItem` 的盔甲(原版的、别的模组的)也能穿上时画成一套 3D 模型。物品本身不变,护甲值、图标、名字、耐久都照旧,换的只是穿在身上的样子;玩家、僵尸、盔甲架等所有人形生物身上都换。

> 用它必须装 GeckoLib。没装时登记会被忽略(日志里提醒一次)。

| 方法 | 说明 |
| --- | --- |
| `register(model, items...)` | 按物品:这几种盔甲的每一件穿上时都改画这个模型,没有自发光贴图。 |
| `register(model, glow, items...)` | 同上,`glow` 为 `true` 时再叠一层自发光贴图。 |
| `registerResolver(resolver)` | 按物品堆:登记一个判断,看穿着的这一件要不要换、换成什么。 |
| `get(item)` | 按物品登记的模型(`Swap(model, glow)`);没登记返回 `null`。不管按物品堆的判断。 |
| `resolve(stack)` | 这一件最后换成的模型:先问判断、再查按物品登记的;不换返回 `null`。 |

只在客户端调,在客户端初始化时登记(比如 `FMLClientSetupEvent`)。同一件按物品登记了几次以最后一次为准。

```java
private static final Identifier LEATHER_MODEL = Identifier.fromNamespaceAndPath("examplemod", "leather_armor");

private static void onClientSetup(FMLClientSetupEvent event) {
    GeoArmorSwaps.register(LEATHER_MODEL, Items.LEATHER_HELMET, Items.LEATHER_CHESTPLATE, Items.LEATHER_LEGGINGS, Items.LEATHER_BOOTS);
}
```

**按物品堆判断**:判断(`GeoArmorSwaps.Resolver`)拿到穿着的那一件,返回三种结果之一:

| 返回 | 意思 |
| --- | --- |
| `new Swap(model, glow)` | 这一件换成这个模型。 |
| `GeoArmorSwaps.KEEP_ORIGINAL` | 这一件明确不换,照原样画;按物品登记的也不用。 |
| `null` | 不表态,交给后面的判断和按物品登记的。 |

```java
GeoArmorSwaps.registerResolver(stack -> {
    ArmorLook look = stack.get(ExampleComponents.ARMOR_LOOK);       // 物品上带的外观组件
    if (look == null) {
        return null;                                                  // 没带外观:不表态
    }
    return look.model() != null ? new GeoArmorSwaps.Swap(look.model(), look.glow()) : GeoArmorSwaps.KEEP_ORIGINAL;
});
```

- **谁说了算**:先按登记顺序问每个判断,第一个返回非 `null` 的为准;都不表态再查按物品登记的。所以按物品堆的总是压过按物品的,比如物品上带的外观压过整套换模型。
- **要快**:每次画盔甲都会问(每个部位、每一帧好几次),判断里只读读物品上的组件这类,别做遍历大表、读资源这种慢的事。
- 判断返回的模型文件找不到时照原样画,不会再去查按物品登记的。

- **模型和资源文件**同上面的 `IbxGeoArmorItem`:模型 id 对应的 geo、贴图、自发光贴图放在同样的位置,骨骼名同样按部位画(护腿的腰也一样)。一套的几件登记同一个模型。第一人称动作、会摆的披风也一样(画的是同一个渲染器)。
- **原来的样子不画了**:染色、盔甲纹饰、附魔光效都没有。染过色的皮甲也是模型贴图的颜色。
- **原来就是 GeckoLib 盔甲的**也能换,以登记的为准。
- **模型文件找不到**(id 写错、资源没带上)时照原样画,日志里提醒一次。
- **占位物品**:GeckoLib 的盔甲渲染器要一个 GeoItem 挂动画状态,原版盔甲不是,所以装了 GeckoLib 时本模组多注册一个物品 `ibx_lib:geo_armor_proxy` 顶上。玩家拿不到也用不上;服务端和客户端要么都装 GeckoLib、要么都不装,否则物品注册对不上进不了服。
- 做法:在原版盔甲层(`HumanoidArmorLayer`)画每个部位的地方接管换了模型的部位,mixin 在 `ibx_lib.geckolib.mixins.json`,只在装了 GeckoLib 时加载。别的模组在同一处包了自己的画法时,本模组的优先级更低,它们先轮到。

### 可重写的部分

| 想做什么 | 做法 |
| --- | --- |
| 加动画 | 继承 `IbxGeoArmorItem`,重写 `registerControllers` 加动画控制器;动画文件是 `geckolib/animations/armor/<名字>.animation.json`。 |
| 换画法(加渲染层、改骨骼映射等) | 继承 `IbxGeoArmorRenderer`(构造参数同物品:模型 id、`glow`,`glow` 同样可以不填),再在物品子类里重写 `createGeoRenderer` 用它。 |
| 改第一人称那一遍画哪些部位 | 重写 `IbxGeoArmorRenderer#firstPersonSegments(wearer, slot, segments)`,返回要画的部位;`segments` 是平时这个部位画的。 |
| 改披风怎么摆(幅度、每段分多少) | 重写 `IbxGeoArmorRenderer#swayBone(snapshot, depth, sway)`:`snapshot` 是这根骨骼这一帧的姿态(转角是弧度,X 负数是下沿往身后扬,Z 正数是下沿偏向穿戴者的右手边),`depth` 是它在链里排第几(最上面一段是 0),`sway` 是 `CapeSway(lean, side, flap)`,三个数的含义和范围同原版披风,单位是度。 |

---

## 8. 饰品

本模组对 Curios(模组 id `curios`)是可选依赖。饰品本身是普通物品,槽位、属性加成按 Curios 自己的办法配;本模组提供下面几样东西。

**`ibx.lib.item.IbxCurioItem`**:饰品的基类。普通饰品直接 `new`,链式设置常用的几样;有自己机制的继承它,重写 Curios 的 `ICurioItem` 或[触发钩子](#触发钩子)的方法。Curios 会自动认出它,不用另外挂。

拿在手上右键就能戴上(Curios 默认不行,要物品自己打开):放进第一个能戴的空格子,格子都满了就和第一个能放的格子里的饰品对换,播放穿盔甲的声音。戴上了就不再走物品自己的 `use`,没有能戴的格子时照常走 `use`。不要的用 `noEquipFromUse()` 关掉。

```java
// 普通饰品
public static final DeferredItem<IbxCurioItem> SIGNET_RING = ITEMS.registerItem("signet_ring",
        p -> new IbxCurioItem(p).unique(), p -> p.stacksTo(1));

public static final DeferredItem<IbxCurioItem> GOGGLES = ITEMS.registerItem("goggles",
        p -> new IbxCurioItem(p).unique().effect(MobEffects.NIGHT_VISION).enderMask().keepOnDeath(),
        p -> p.stacksTo(1));

// 有自己机制的:在构造函数里设置,重写时记得调 super
public class WhoopieCushionItem extends IbxCurioItem {
    public WhoopieCushionItem(Properties properties) {
        super(properties);
        keepOnDeath();
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        super.curioTick(slotContext, stack);
        // 每刻的逻辑
    }
}
```

| 方法 | 说明 |
| --- | --- |
| `unique()` | 同一种只能戴一个。饰品栏别的格子里已经有同一物品就不让放;放回自己原来那格不算。不设就是能戴多个,每个都算加成。 |
| `effect(effect)` / `effect(effect, amplifier)` | 戴着一直有这个状态效果:无限时长,不闪、不冒粒子、HUD 不显示图标;摘下来就去掉。可以调多次给多个效果。`amplifier` 同 `MobEffectInstance`,0 是一级。 |
| `enderMask()` | 看末影人不会惹它,同戴南瓜头。 |
| `keepOnDeath()` | 死了不掉,留在饰品栏。 |
| `piglinNeutral()` | 猪灵不主动攻击穿戴者,同穿金盔甲。 |
| `noEquipFromUse()` | 拿在手上右键不戴上,右键只走物品自己的 `use`。给右键有自己功能的饰品用。 |

- **设置要在构造物品时做完**:`registerItem` 的工厂里,或者子类的构造函数里。槽位、属性加成照旧按 Curios 的办法配(物品标签、`curios:attribute_modifiers` 组件)。
- **常驻效果和药水**:同一效果的药水,等级更高的生效期间不动它,到期后再补上;等级不比它高的会被盖住。摘下时只去掉饰品给的那个(无限时长、不显示粒子、等级相同),别处来的留着;它当时被更强的药水、信标盖住的话,压在下面的那份也会摘掉,上面的到期后不会再冒出来。给、摘的公共方法在 `ibx.lib.effect.GrantedEffects`(`grant` / `revoke`),套装的常驻效果也用它。
- **重写时记得调 `super`**:重写 `canEquip`、`curioTick`、`onUnequip` 不调 `super` 的话,`unique()`、常驻效果就失效了。`isEnderMask`、`makesPiglinsNeutral`、`canEquipFromUse`、`getDropRule` 重写了就以子类为准。
- **用它的模组必须装 Curios**:`IbxCurioItem` 实现了 Curios 的接口,没装 Curios 时一加载就 `NoClassDefFoundError`。

**`ibx.lib.compat.CuriosCompat`**:

| 方法 | 说明 |
| --- | --- |
| `isLoaded()` | 装没装 Curios。 |
| `forEachCurio(entity, action)` | 按 Curios 的槽位顺序逐个给出饰品栏里的物品(跳过空格)。两端都能用。 |
| `anyCurio(entity, condition)` | 饰品栏里有没有满足条件的物品。两端都能用。 |
| `onCurioChange(listener)` | 饰品换了时通知,`listener` 拿到穿戴者。只在服务端触发。 |

> `CuriosCompat` 里除 `isLoaded()` 以外的方法都会碰到 Curios 的类。你的模组如果也把 Curios 当可选依赖,调用前先过 `CuriosCompat.isLoaded()`,否则没装 Curios 时会 `NoClassDefFoundError`。

饰品也能提供法术:饰品栏里带 `ibx_lib:spells` 组件的物品会算进玩家能放的法术(见 [法术系统](SPELL.md))。

### 触发钩子

**`ibx.lib.item.general.CurioTriggers`**:饰品在战斗里的触发时机。`IbxCurioItem` 已经实现了它,继承后重写自己需要的方法就行,其余默认什么都不做;不继承 `IbxCurioItem` 的饰品物品类也可以自己实现这个接口。

```java
public class VampireFangItem extends IbxCurioItem {
    public VampireFangItem(Properties properties) {
        super(properties);
    }

    @Override
    public void onDamageDealt(SlotContext slot, ItemStack stack, LivingEntity target, DamageSource source, float amount) {
        // 打中后按伤害的 10% 回血
        slot.entity().heal(amount * 0.1F);
    }
}
```

| 方法 | 什么时候 | 能做什么 |
| --- | --- | --- |
| `onDealDamage(slot, stack, target, source, amount)` | 穿戴者打中别人:本模组的基础伤害(远程伤害、远程暴击)已定,还没算护甲、法术抗性 | 返回新的伤害量 |
| `onTakeDamage(slot, stack, source, amount)` | 穿戴者挨打,同一时间点,在攻击方的饰品之后 | 返回新的伤害量 |
| `onDamageDealt(slot, stack, target, source, amount)` | 打中之后,伤害已结算、已扣血;`amount` 是最终伤害,大于 0 才调 | 只通知 |
| `onDamageTaken(slot, stack, source, amount)` | 挨打之后,同上 | 只通知 |
| `onKill(slot, stack, victim, source)` | 穿戴者杀死一个生物;召唤物杀的算主人的 | 只通知 |
| `onSpellCastStart(slot, stack, event)` | 施法开始前,条件都已通过(`SpellCastEvent.Pre`) | `setManaCost`、`setCooldownTicks`、`setCanceled(true)` |
| `onSpellCast(slot, stack, event)` | 每次施法生效之后,引导每次都调(`SpellCastEvent.Post`) | 只通知 |
| `onSummon(slot, stack, summon)` | 召唤出一只召唤物之后 | 只通知,可以给召唤物加效果 |
| `onBlock(slot, stack, source, blocked)` | 举盾挡下一次攻击,原版盾和本模组的盾都算;`blocked` 是挡下的量 | 只通知 |
| `onShieldBash(slot, stack, shield, hits)` | 打出一次盾击之后;`hits` 是打中的生物,可能为空 | 只通知 |

- **只在服务端调用**,只认戴在饰品栏里的(化妆栏不算)。`slot` 是这件饰品所在的格子,`slot.entity()` 是穿戴者;`stack` 是这件饰品本身。
- **按槽位顺序逐件调用**:同一种戴了几个就调几次,改伤害的会一件接一件叠上去。不想叠的照上面设 `unique()`。
- **冷却、触发几率由饰品自己处理**(比如 `Player#getCooldowns`、`slot.entity().getRandom()`),框架不管。
- **伤害**:近战、弹射物(穿戴者是射手)、法术都走 `onDealDamage` / `onDamageDealt`,用 `source` 区分。改的伤害会再被护甲、法术抗性减免,和原版附魔的伤害加成一样。致命的那一下,`onKill` 在 `onDamageDealt` 之前调。
- **被别的模组取消的不触发**:取消了的伤害、死亡、格挡都不会调到。
- **盾击**:由 `IbxHeavyShieldItem` 的服务端流程调用。重写了 `onBash` 的盾,返回值就是交给这里的 `hits`。
- 分发在 `ibx.lib.compat.curios.CurioTriggerHandler`。

> `CurioTriggers` 引用了 Curios 的类(`SlotContext`):实现它的饰品所在的模组要把 Curios 设成必需。

### 鞘翅槽

本模组注册了 Curios 槽位 `elytra`(鞘翅):放在里面的鞘翅和穿在胸甲栏里一样能滑翔、滑翔时一样掉耐久。

**默认 0 格**:本模组只提供槽位和功能,玩家身上看不到这一格。要用的模组自己加格数,两种办法任选:

- 在自己的 data 里写 `data/<你的模组 id>/curios/slots/elytra.json`。几个模组都写了 `size` 时取最大的,写 1 就是 1 格:

  ```json
  {
    "size": 1
  }
  ```

- 用 Curios 的槽位修饰符按人加,比如 `ICuriosItemHandler#addPermanentSlotModifier("elytra", id, 1, AttributeModifier.Operation.ADD_VALUE)`。

规则:

- **能放什么按标签,同 Curios 别的槽位**:`#curios:elytra` 里的物品能放,`#curios:curio`(所有槽位都能放)里的也能放。本模组在 `#curios:elytra` 里放了原版鞘翅(`data/curios/tags/item/elytra.json`);别的模组的鞘翅自己加进这个标签,不想让原版鞘翅放进来就用 `"remove"` 去掉。
- **带滑翔组件的才能飞**:放进来的物品带 `minecraft:glider` 组件才能滑翔,原版鞘翅和照原版做的模组鞘翅都带;别的东西放进来只是占着格子。
- **滑翔同原版**:在地上、骑着东西、飘浮、创造模式飞行时不能起飞;再掉一点耐久就坏的鞘翅不算(同原版,鞘翅不会真的碎掉)。
- **掉耐久**:胸甲栏和鞘翅槽都有能用的鞘翅时,每次掉的耐久在它们里面随机挑一件扣,同原版身上有几件滑翔装备时的做法。经验修补照样修得到(Curios 自己处理)。
- **外观**:鞘翅槽里的鞘翅画在玩家背上,画法同原版(附魔光效、皮肤自带的鞘翅图、披风图案都照原版),背上画了鞘翅就不画披风,3D 盔甲的[背部件](#背上的部件)也不画。这一格的化妆栏有东西就画化妆栏的,没有就看这一格的显示开关;胸甲栏已经有鞘翅时只画胸甲栏那件;隐身时按「隐身连装备一起藏」的配置一起藏。空格子的图标是 `ibx_lib:slot/empty_elytra_slot`(`assets/ibx_lib/textures/slot/empty_elytra_slot.png`)。
- 只给玩家开这个槽位。槽位文件在 `data/ibx_lib/curios/slots/elytra.json`;代码在 `ibx.lib.compat.curios.ElytraCurioSlot`(槽位 id `SLOT`、`isGlider`、`usableElytras`、`canGlide`),接进原版滑翔判定的是 `ibx.lib.mixin.curios.LivingEntityElytraSlotMixin`,画在背上的是 `ibx.lib.compat.curios.client.ElytraCurioRendering`(披风让开靠 `CapeLayerMixin`),都只在装了 Curios 时加载。

---

## 9. 自动物品标签

用本模组的基类、接口注册的物品(含子类、含别的模组注册的)会自动进下面的标签,各模组的 data 里不用再写。规则在 `ibx.lib.registry.AutoItemTags`,子类同时满足父类的规则。

| 基类 / 接口 | 自动进的标签 |
| --- | --- |
| `IbxMeleeWeaponItem` | `#c:tools`、`#c:tools/melee_weapon` |
| 近战的种类类 | `IbxMeleeWeaponItem` 的,加各自的种类标签(见 [2](#2-近战武器));`IbxDoubleAxeItem` 同时有斧的,`IbxTridentItem` 另外进 `#c:tools/ranged_weapon` |
| `IbxRangedWeaponItem`(接口) | `#c:tools`、`#c:tools/ranged_weapon` |
| `IbxBowItem` | `IbxRangedWeaponItem` 的,加 `#c:tools/bow`、`#ibx_lib:enchantable/bow` |
| `IbxCrossbowItem` | `IbxRangedWeaponItem` 的,加 `#c:tools/crossbow`、`#ibx_lib:enchantable/crossbow` |
| `IbxAbstractShieldItem` | `#c:tools`、`#c:tools/shield`、`#ibx_lib:enchantable/shield` |
| `IbxShieldItem` | `IbxAbstractShieldItem` 的,加 `#c:tools/one_handed_shield` |
| `IbxHeavyShieldItem` | `IbxAbstractShieldItem` 的,加 `#c:tools/heavy_shield` |
| `IbxMagicWeaponItem` | `#ibx_lib:can_cast_spell`、`#c:tools`、`#c:tools/magic_weapon` |
| `IbxTomeItem` | `IbxMagicWeaponItem` 的,加 `#c:tools/tome`、`#ibx_lib:enchantable/tome` |
| `IbxStaffItem` | `IbxMagicWeaponItem` 的,加 `#c:tools/staff`、`#ibx_lib:enchantable/staff` |

- 是真的标签成员:同步到客户端,指令、JEI、别的模组都认得。
- 物品插在各标签的最前面,数据包可以用 `"remove"` 把某件物品去掉;`"replace": true` 去不掉。
- 近战的十个种类标签,以及 `#c:tools/magic_weapon`、`#c:tools/tome`、`#c:tools/staff`、`#c:tools/one_handed_shield`、`#c:tools/heavy_shield` 是本模组自建的通用标签,靠自动填。其中 `#c:tools/sword`、`#c:tools/axe`、`#c:tools/spear` 有数据文件,分别放了原版的 `#minecraft:swords`、`#minecraft:axes`、`#minecraft:spears`,所以原版的剑、斧、矛也在里面;其余没有数据文件。三叉戟的种类标签用 NeoForge 自带的 `#c:tools/trident`,原版三叉戟本来就在里面;它另外还进 `#c:tools/ranged_weapon`,同原版三叉戟(NeoForge 把原版三叉戟同时放在近战、远程两个标签里)。`#ibx_lib:enchantable/*` 这十六个标签有数据文件(弓、弩、剑、斧、矛、三叉戟、盾的放了对应的原版物品,其余是空的),原版的附魔标签各自引用它们,见 [2](#2-近战武器)、[3](#3-远程武器)、[6](#6-盾牌)、[5](#5-法器)。
- 附魔标签只跟种类走:直接继承 `IbxMeleeWeaponItem`、`IbxMagicWeaponItem` 这类基类、不属于任何种类的物品不进 `#ibx_lib:enchantable/*`,要附魔就在自己的 data 里加进对应的标签(或者直接加进原版的 `#minecraft:enchantable/durability` 等)。
- 标签的 key 在 `ibx.lib.registry.TagRegistry`:`CAN_CAST_SPELL`、`TOOLS_MAGIC_WEAPON`、`TOOLS_TOME`、`TOOLS_STAFF`、`TOOLS_ONE_HANDED_SHIELD`、`TOOLS_HEAVY_SHIELD`,近战的 `TOOLS_SWORD`、`TOOLS_DAGGER`、`TOOLS_CUTLASS`、`TOOLS_CLAYMORE`、`TOOLS_SCYTHE`、`TOOLS_FIST`、`TOOLS_HAMMER`、`TOOLS_AXE`、`TOOLS_DOUBLE_AXE`、`TOOLS_SPEAR`、`ENCHANTABLE_BOW`、`ENCHANTABLE_CROSSBOW`、`ENCHANTABLE_SHIELD`、`ENCHANTABLE_SWORD`、`ENCHANTABLE_DAGGER`、`ENCHANTABLE_CUTLASS`、`ENCHANTABLE_CLAYMORE`、`ENCHANTABLE_SCYTHE`、`ENCHANTABLE_HAMMER`、`ENCHANTABLE_FIST`、`ENCHANTABLE_TOME`、`ENCHANTABLE_STAFF`、`ENCHANTABLE_AXE`、`ENCHANTABLE_DOUBLE_AXE`、`ENCHANTABLE_SPEAR`、`ENCHANTABLE_TRIDENT`;`#c:tools/trident` 是 NeoForge 的 `Tags.Items.TOOLS_TRIDENT`。

**`#ibx_lib:can_cast_spell`**(能施法的物品):手持右键放当前选中的法术,使用时长统一为 72000 tick(同弓,能一直按着)。不是 Ibx 法器的物品要施法,由物品所在模组在 `data/ibx_lib/tags/item/can_cast_spell.json` 里加进去。食物、药水这类本来有使用时长的物品不要进这个标签,否则吃不完、喝不完。

---

## 10. 数据组件

`ibx.lib.registry.DataComponentRegistry` 注册了五个物品数据组件:

| id | 字段 | 类型 | 说明 |
| --- | --- | --- | --- |
| `ibx_lib:auto_fire` | `AUTO_FIRE` | 布尔 | 自动射击(见 [3](#3-远程武器))。对 Ibx 弓弩和被接管的原版弓弩有效。缺省视为 `false`,不在任何物品的默认组件里。读取走 `RangedWeaponApi.isAutoFire`。 |
| `ibx_lib:spells` | `SPELLS` | 法术 id 的列表 | 物品提供的法术,按法术轮盘里的顺序。带它的物品就是法术容器;法器上有它时代替构造时给的自带法术(见 [5](#5-法器))。 |
| `ibx_lib:counters` | `COUNTERS` | 名字 → `{count, tick}` 的表 | 物品上的通用计数,一件物品可以同时记好几种。读写走 `ItemCounters`(见[物品计数](#物品计数))。 |
| `ibx_lib:stages` | `STAGES` | 名字 → 整数的表,限时的写成 `{stage, until, back}` | 物品上的通用阶段,从 1 起,没记过是 0。读写走 `ItemStages`(见[物品阶段](#物品阶段))。 |
| `ibx_lib:state_attributes` | `STATE_ATTRIBUTES` | `{stages}` | 跟着阶段变的属性,注册物品时由 `ItemStateAttributes` 写进默认组件(见[跟着变的属性](#跟着变的属性))。 |

```
/give @s minecraft:bow[ibx_lib:auto_fire=true]
/give @s minecraft:book[ibx_lib:spells=["examplemod:fireball"]]
/give @s minecraft:stick[ibx_lib:counters={"examplemod:kills":{count:3}}]
/give @s minecraft:stick[ibx_lib:stages={"examplemod:temper":2}]
```

基类用到的原版组件:

| 组件 | 谁设的 |
| --- | --- |
| `attribute_modifiers` | 所有基类(主手的数值);被接管的原版弓弩、原版三叉戟是改默认组件。 |
| `tool`、`weapon` | 近战的种类类(同原版剑、斧、矛;战锤换了 `weapon`;`IbxTridentItem` 照原版三叉戟自己设)。 |
| `kinetic_weapon`、`piercing_weapon`、`attack_range`、`swing_animation`、`minimum_attack_charge`、`damage_type` | `IbxSpearItem`(同原版矛)。 |
| `use_effects`、`unbreakable` | `IbxMagicWeaponItem`(施法时的移速;耐久给负数时无法破坏)。 |
| `blocks_attacks`、`break_sound`、副手装备位 | `IbxAbstractShieldItem`。 |
| `bettercombat:preset_id`(Better Combat 的,装了它才有) | 近战的种类类、`IbxStaffItem`、`IbxHeavyShieldItem`(左键动作)。 |

### 物品计数

`ibx.lib.item.component.ItemCounters` 在物品栈上记数,存在 `ibx_lib:counters` 组件里。一件物品可以同时记好几种数,每种一个名字(`Identifier`),互不影响;每种存「数到几」和「最后一次记数的游戏时刻」。

```java
public class ComboSwordItem extends IbxSwordItem {
    private static final Identifier KILLS = Identifier.fromNamespaceAndPath("examplemod", "kills");
    private static final Identifier COMBO = Identifier.fromNamespaceAndPath("examplemod", "combo");

    // 构造方法略

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        super.hurtEnemy(stack, target, attacker);
        if (!(target.level() instanceof ServerLevel level)) {
            return;
        }
        long now = level.getGameTime();
        // 每 3 下一轮,40 tick 没打中就从头数;同一 tick 扫到几个目标只算一下
        if (ItemCounters.cycle(stack, COMBO, now, 3, 40) == 3) {
            target.igniteForSeconds(3.0F);
        }
        if (target.isDeadOrDying()) {
            ItemCounters.set(stack, KILLS, ItemCounters.count(stack, KILLS) + 1, now);
        }
    }
}
```

| 方法 | 说明 |
| --- | --- |
| `count(stack, name)` | 现在数到几,没记过是 0。 |
| `set(stack, name, count, tick)` | 记成 `count`,时刻记成 `tick`;`count` ≤ 0 就清掉这一种。 |
| `clear(stack, name)` | 清掉这一种,别的不动。 |
| `countedAt(stack, name, now)` | 这种计数在 `now` 这一刻是不是已经记过。 |
| `cycle(stack, name, now, every, resetTicks)` | 按「每 `every` 次一轮」记一次,返回这次是第几次(1 ~ `every`)。同一 tick 里重复调不重复记;隔了 `resetTicks` 以上没记就从 1 数起。 |
| `peekCycle(stack, name, now, every, resetTicks)` | 这一刻再 `cycle` 会数到第几,只看不记。 |

- 名字用自己模组的命名空间,定义成常量:写错名字不报错,只会读出 0。
- 在服务端写;组件会存盘、同步给客户端,说明框里可以直接 `count`。
- 计数变化不触发换手动画;全部清空后物品上就没有这个组件了。
- 计数不同的物品不能堆叠到一起。

### 物品阶段

`ibx.lib.item.component.ItemStages` 记物品现在第几阶段,没记过是 0。和计数一样按名字分开,一件物品可以有好几种。强化等级、切换形态都用它;只有开和关两种状态的(觉醒了没有)用 0 和 1,`cycle(stack, name, 2)` 就是来回切。一直在变、要记时刻的数用 `ItemCounters`。

| 方法 | 说明 |
| --- | --- |
| `ItemStages.get(stack, name)` | 现在第几阶段。 |
| `ItemStages.set(stack, name, stage)` | 设成第几阶段,不限时;≤ 0 就清掉。 |
| `ItemStages.setFor(stack, name, stage, ticks, now)` | 设成第几阶段,从 `now` 起 `ticks` 个 tick 后回到上一阶段(`stage` - 1)。 |
| `ItemStages.setFor(stack, name, stage, ticks, now, back)` | 同上,到点回到第 `back` 阶段,更高的也行;小于 0 按 0 算。 |
| `ItemStages.ticksLeft(stack, name, now)` | 限时的还剩多少 tick;不限时的是 0。 |
| `ItemStages.expire(stack, now)` | 让已经到点的阶段回去。身上的物品 lib 每 tick 都会调,不用自己写。 |
| `ItemStages.advance(stack, name, max)` | 升一阶段,到 `max` 为止;升了返回 `true`,已经到顶返回 `false`。 |
| `ItemStages.cycle(stack, name, count)` | 换到下一个,一共 `count` 个(0 ~ `count` - 1),最后一个之后回到 0;返回换到了第几阶段。 |

- 名字的规矩、在服务端写、同步、不触发换手动画、不同的不能堆叠,都和[物品计数](#物品计数)一样。
- 阶段的上限不存在物品上,由调用处传。

**限时**是可选的,用 `setFor` 设。`now` 传 `level.getGameTime()`:

```java
long now = level.getGameTime();
ItemStages.setFor(stack, AWAKENED, 1, 200, now);     // 觉醒 10 秒,然后回到 0
ItemStages.setFor(stack, TEMPER, 3, 200, now);       // 第 3 阶段 10 秒,然后回到 2
ItemStages.setFor(stack, TEMPER, 3, 200, now, 1);    // 第 3 阶段 10 秒,然后回到 1
ItemStages.setFor(stack, TEMPER, 0, 200, now, 3);    // 封住 10 秒,然后恢复到 3
```

- 回去之后就不限时了,不会接着一档一档往下掉。
- 限时中再 `setFor` 一次就重新计时;`set`、`advance`、`cycle` 会去掉限时。
- 到点由服务端检查玩家的背包、装备和饰品栏,以及其他生物的装备。放在箱子里、掉在地上时时间照走,回到身上才变。

### 跟着变的属性

`ibx.lib.item.component.ItemStateAttributes` 在注册物品时登记「到了第几阶段加什么属性」。阶段一变,拿着它的生物的属性和说明框自动跟着变,物品自己不用管。

下面这把剑每杀 10 个升一阶段,阶段越高攻击越高,升满 3 阶段时再加暴击率:

```java
public class SoulEaterItem extends IbxSwordItem {
    public static final Identifier SOULS = Identifier.fromNamespaceAndPath("examplemod", "souls");
    public static final Identifier TEMPER = Identifier.fromNamespaceAndPath("examplemod", "temper");

    // 构造方法略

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

- **同一个名字的阶段只取已经达到的最高一条,不累加**,所以每条写的是总数:上面第 3 阶段是 +6,不是 1 + 3 + 6。中间没写的阶段沿用低一条的。不同名字的阶段各算各的,互相叠加。
- 0 阶段什么都不加,`stage` 的第二个参数从 1 起。
- 只在物品本来的属性上另加,不改写 `attribute_modifiers`。
- 会同时生效的两条不能对同一个属性用同一个修饰符 id,同一个名字的同一阶段也不能写两次,加载时会报错。同一个名字的不同阶段可以共用 id。
- 修饰符 id 也别和物品本来的属性重复:重复的那条不生效,日志里有警告。
- 手持物和盔甲都能用(槽位写在修饰符里);饰品栏里不生效,Curios 的属性走它自己的组件。

### 稀有度

原版的物品稀有度(`minecraft:rarity` 组件,决定名字的颜色)有四档,本模组用 NeoForge 的枚举扩展在后面加了两档,`ibx.lib.item.general.IbxRarities` 取:

| 档位 | id | 名字颜色 | 取值 |
| --- | --- | --- | --- |
| 普通 | `common` | 白 `#FFFFFF` | `Rarity.COMMON` |
| 罕见 | `uncommon` | 黄 `#FFFF55` | `Rarity.UNCOMMON` |
| 稀有 | `rare` | 青 `#55FFFF` | `Rarity.RARE` |
| 史诗 | `epic` | 亮紫 `#FF55FF` | `Rarity.EPIC` |
| 传说 | `ibx_lib:legendary` | 金 `#FFAA00` | `IbxRarities.legendary()` |
| 神话 | `ibx_lib:mythic` | 红 `#FF5555` | `IbxRarities.mythic()` |

用法和原版稀有度一样,注册时设在 `Properties` 上:

```java
ITEMS.registerItem("dragon_heart", Item::new, p -> p.rarity(IbxRarities.legendary()));
```

- 指令、数据里写 id:`/give @s minecraft:stick[rarity="ibx_lib:legendary"]`。
- 原版附魔会把普通、罕见提成稀有,稀有提成史诗;传说、神话附魔后不变。
- 这两档是加进原版 `Rarity` 枚举的,服务端和客户端都要装本模组。

---

## 11. 套装

几件物品凑在一起穿戴时,给穿戴者额外的属性和状态效果。盔甲、手持物(武器、盾、法器)、饰品都能算件,一个套装由任意物品组成,不要求有盔甲。代码在 `ibx.lib.gearset`。

```java
public static final GearSet HUNTER = GearSets.register(GearSet.builder(Identifier.fromNamespaceAndPath("examplemod", "hunter"))
        .piece(HUNTER_HELMET)
        .piece(HUNTER_CHESTPLATE)
        .anyOf(HUNTER_BOW, HUNTER_CROSSBOW)   // 弓或弩,合计只算 1 件
        .piece(HUNTER_RING)
        .bonus(2, b -> b.attribute(Attributes.MAX_HEALTH, 4, AttributeModifier.Operation.ADD_VALUE))
        .bonus(4, b -> b
                .attribute(AttributeRegistry.RANGED_DAMAGE, 2, AttributeModifier.Operation.ADD_VALUE)
                .effect(MobEffects.NIGHT_VISION))
        .build());
```

一个套装是一列**件位**加上几档效果。每个件位最多算 1 件,套装的总件数就是件位的个数(上面这个是 4 件套);在位的件位达到某一档的件数,这一档就生效,低档一起保留。

**`GearSet.builder(id)`**:

| 方法 | 说明 |
| --- | --- |
| `piece(item)` | 加一个件位:这件物品在位就算 1 件。 |
| `anyOf(items...)` | 加一个件位:列出的几样里有任意一样在位就算 1 件,同时有几样也只算 1 件。 |
| `bonus(pieces, config)` | 加一档效果:在位件数达到 `pieces` 就生效。每个件数只能配一档,先把件位都加完再调。 |
| `build()` | 建好套装,再交给 `GearSets.register`。 |

`bonus` 里能配的:

| 方法 | 说明 |
| --- | --- |
| `attribute(attribute, amount, operation)` | 这一档生效期间给穿戴者挂一条属性修饰符,掉档摘掉。修饰符 id 是 `<套装命名空间>:gearset/<套装路径>/<件数>/<这一档里的第几条>`。开关属性(如「法术可暴击」)照样挂 +1。 |
| `effect(effect)` / `effect(effect, amplifier)` | 这一档生效期间一直有这个状态效果:无限时长,不闪、不冒粒子、显示图标;掉档去掉。`amplifier` 同 `MobEffectInstance`,0 是一级。 |
| `triggers(triggers)` | 这一档生效期间的触发钩子(命中、挨打、击杀、施法……),见[套装的触发钩子](#套装的触发钩子)。可以调多次。 |

**物品在哪里才算在位**(按物品自己定,不用在套装里配):

| 位置 | 规则 |
| --- | --- |
| 盔甲槽(头、胸、腿、脚) | 里面的都算。 |
| Curios 饰品栏 | 里面的都算,化妆栏不算。没装 Curios 就没有这一条。 |
| 主手、副手 | 只算手持物:能穿进盔甲槽的物品、带 `curios` 命名空间物品标签的饰品拿在手上不算。 |

规则:

- **手持的件离手后保留 1 秒**:靠手上的物品算上的件位,离手后再保留 `GearSetHandler.HAND_GRACE_TICKS`(20 tick)才掉;期间拿回来,或者换成同一件位的另一样,保留就取消。盔甲和饰品摘下立刻掉。
- **一件物品可以属于几个套装**,各算各的;同一个套装里一件物品只能出现在一个件位上,否则第一次用到时报错。
- **几个套装可以同时生效**。玩家和生物都算。
- **属性是临时修饰符**:不存盘,实体进世界后按身上的装备重新挂。加最大生命值的档位掉了再回来不会回血(同原版盔甲)。
- **常驻效果和药水**:同一效果的药水,等级更高的生效期间不动它,到期后再补上;等级不比它高的会被盖住。掉档时只去掉套装给的那个(无限时长、不显示粒子、等级相同),别处来的留着;它当时被更强的药水、信标盖住的话,压在下面的那份也会摘掉,上面的到期后不会再冒出来。
- **物品可以直接传 `DeferredItem`**:第一次用到时才取物品,所以套装可以写成静态字段,和物品注册写在一起。
- **套装要在模组加载期间注册**:写成静态字段时,要保证所在的类在模组构造函数里被加载到(比如调一下它的 `register` 方法),否则这个套装不存在。
- **套装名**:`GearSet#name()`,语言键是 `gearset.<命名空间>.<路径>`(上面的例子是 `gearset.examplemod.hunter`)。

**`ibx.lib.gearset.GearSets`**:

| 方法 | 说明 |
| --- | --- |
| `register(set)` | 注册一个套装,原样返回。id 重复会抛异常。 |
| `all()` / `get(id)` | 全部套装(按注册顺序)/ 按 id 取。 |
| `piecesOf(item)` / `setsOf(item)` | 认这件物品的件位 / 这件物品属于哪些套装;不属于任何套装就是空表。 |
| `count(entity, set)` | 这个套装现在算几件。服务端是生效中的件数(含离手保留);客户端按眼下的装备现数。 |
| `isActive(entity, set, pieces)` | 某一档现在有没有生效:`count` 达到 `pieces`。 |
| `countWorn(entity, set)` | 按眼下的装备数有几个件位在位,不算离手保留。两端都能用。 |
| `isWorn(entity, piece)` | 这个件位眼下在不在位,不算离手保留。两端都能用。 |

- 件数在盔甲槽、双手换了物品(`LivingEquipmentChangeEvent`)和饰品栏换了饰品时重数,只在服务端;分发在 `ibx.lib.gearset.GearSetHandler`。用别的办法改了「算不算在位」的结果(比如换了物品标签)时,自己调 `GearSetHandler.recount(entity)`。
- 状态存在实体附加数据 `ibx_lib:gear_sets` 上(`AttachmentRegistry.GEAR_SETS`),不存盘、不同步。

### 套装的触发钩子

**`ibx.lib.gearset.SetTriggers`**:挂在某一档上的触发时机。实现这个接口,重写自己需要的方法,其余默认什么都不做;用 `bonus(件数, b -> b.triggers(...))` 挂上去。

```java
public class HunterFourPiece implements SetTriggers {
    @Override
    public void onDamageDealt(LivingEntity wearer, LivingEntity target, DamageSource source, float amount) {
        // 弹射物打中后按伤害的 10% 回血
        if (source.is(DamageTypeTags.IS_PROJECTILE)) {
            wearer.heal(amount * 0.1F);
        }
    }
}

// 套装里
.bonus(4, b -> b.triggers(new HunterFourPiece()))
```

| 方法 | 什么时候 | 能做什么 |
| --- | --- | --- |
| `onActivate(wearer)` | 这一档刚生效。实体读档、重生后进世界,身上的套装会重新生效一次,这里也会再调一次 | 只通知 |
| `onDeactivate(wearer)` | 这一档刚掉。实体下线、卸载时不调,只适合收拾不存盘的东西 | 只通知 |
| `tick(wearer)` | 这一档生效期间每刻(穿戴者活着时) | 只通知 |
| `onDealDamage(wearer, target, source, amount)` | 穿戴者打中别人:本模组的基础伤害(远程伤害、远程暴击)已定,还没算护甲、法术抗性 | 返回新的伤害量 |
| `onTakeDamage(wearer, source, amount)` | 穿戴者挨打,同一时间点,在攻击方的钩子之后 | 返回新的伤害量 |
| `onDamageDealt(wearer, target, source, amount)` | 打中之后,伤害已结算、已扣血;`amount` 是最终伤害,大于 0 才调 | 只通知 |
| `onDamageTaken(wearer, source, amount)` | 挨打之后,同上 | 只通知 |
| `onKill(wearer, victim, source)` | 穿戴者杀死一个生物;召唤物杀的算主人的 | 只通知 |
| `onSpellCastStart(wearer, event)` | 施法开始前,条件都已通过(`SpellCastEvent.Pre`) | `setManaCost`、`setCooldownTicks`、`setCanceled(true)` |
| `onSpellCast(wearer, event)` | 每次施法生效之后,引导每次都调(`SpellCastEvent.Post`) | 只通知 |
| `onSummon(wearer, summon)` | 召唤出一只召唤物之后 | 只通知,可以给召唤物加效果 |
| `onBlock(wearer, source, blocked)` | 举盾挡下一次攻击,原版盾和本模组的盾都算;`blocked` 是挡下的量 | 只通知 |
| `onShieldBash(wearer, shield, hits)` | 打出一次盾击之后;`hits` 是打中的生物,可能为空 | 只通知 |

- **只在服务端调用**,只在所挂的那一档生效期间调用;手持件离手保留的那 1 秒也算生效。
- **顺序**:同一个时机先调饰品的钩子(`CurioTriggers`),再调套装的;套装之间按注册顺序,同一个套装里档位从低到高。改伤害的一个接一个叠上去。
- **一个钩子对象是所有穿戴者共用的**:每个穿戴者各自的状态要记在穿戴者身上(附加数据之类),不要记在钩子的字段里。
- **冷却、触发几率由钩子自己处理**(比如 `Player#getCooldowns`、`wearer.getRandom()`),框架不管。
- 伤害怎么区分、被取消的不触发、盾击由谁调,这几条同[饰品的触发钩子](#触发钩子)。
- `SetTriggers` 不引用 Curios 的类,没装 Curios 也能用。分发在 `ibx.lib.gearset.SetTriggerHandler`(生效、失效、每刻由 `GearSetHandler` 调)。

### 套装的说明框

属于套装的物品,说明框的最后(原版属性行之后)自动多一段,不用登记:

```
猎人套装 [2/4]
按住[Alt]查看套装详情
```

按住 Alt 时展开:

```
猎人套装 [2/4]
 猎人头盔
 猎人胸甲
 猎人弓 / 猎人弩
 猎人戒指
[2] +4 最大生命值
[4] +2 远程伤害
[4] 夜视 I
```

- **套装名那一行**:套装名 + 在位件数 / 总件数,强调色。物品属于几个套装就列几行,展开时几个套装之间空一行。
- **件位**:物品图标 + 物品名,在位的正面色,不在位的禁用色;任选一的件位把几样用 ` / ` 连起来。
- **各档效果**:每行前面是 `[件数]`。生效的档位照常上色(件数用正面色),没生效的整行禁用色。
- **属性加成、常驻效果自动写出来**(属性行同原版的写法)。触发钩子这类写不出来的效果,在客户端入口里用 `ibx.lib.client.tooltip.GearSetTooltips.describe(set, pieces, lines)` 给这一档登记说明,排在自动写的行后面;写法同物品说明(`TooltipLines`),长句自动换行:

  ```java
  GearSetTooltips.describe(HUNTER, 4, tooltip ->
          tooltip.accept(TooltipLines.body("tooltip.examplemod.hunter.4", TooltipLines.percent(0.1F))));
  ```

- **件数按看说明的玩家眼下的装备现数**,不算离手保留。
- **语言键**:套装名 `gearset.<命名空间>.<路径>`;套装名那一行的格式 `tooltip.ibx_lib.gearset.name`(三个参数:套装名、在位件数、总件数);提示行 `tooltip.ibx_lib.alt_hint`(`TooltipLines.altHint()`)。
- 开了高级提示(F3+H)时,这一段排在耐久、物品 id 那几行前面。
- 只能在客户端调;没给哪一档登记说明、这一档又没有属性和常驻效果时,这一档不显示。

---

## 12. 冷却中也能右键

物品在原版物品冷却(`player.getCooldowns()`)中时,原版在调用 `Item#use`、`Item#useOn` 之前就把右键拦掉,物品自己没机会处理。本模组给 `Item` 加了一个可重写的方法 `canUseOnCooldown`,返回 `true` 的物品在冷却中右键照样有反应;默认返回 `false`,同原版。

```java
@Override
public boolean canUseOnCooldown(ItemStack stack, Player player, InteractionHand hand) {
    return true;
}
```

也可以按情况放行,比如只在蹲下时:

```java
return player.isShiftKeyDown();
```

- **只管右键**:对空气、对方块都算。攻击、举盾格挡不归它管;冷却的计时、图标上的遮罩、`isOnCooldown` 的结果都不变。
- **两端都会调**:客户端和服务端各判断一次,两边的结果要一致。
- **右键技能要自己查冷却**:放行后 `use`、`useOn` 在冷却中也会执行,右键里需要冷却的那部分要自己查 `player.getCooldowns().isOnCooldown(stack)`。
- **不要和 `use_cooldown` 组件一起用**:带这个组件(`Item.Properties#useCooldown`)的物品,使用成功后原版会重新加一次冷却,冷却中放行的使用也一样,剩余时间会变回完整的一轮。要在冷却中放行的物品,自己在 `use` 里调 `player.getCooldowns().addCooldown(stack, ticks)`。
- **右键事件也会触发**:放行后 NeoForge 的 `PlayerInteractEvent.RightClickItem` 在冷却中也会触发。Curios 的右键佩戴靠它,所以饰品在冷却中也能右键戴上;别的监听这个事件的功能也会执行。
- **副手**:主手放行并且使用成功后,这次右键就不再轮到副手。
- **只对自己写的物品类有效**:要重写方法,所以原版和别的模组的物品不受影响。

**在自己的模组里重写**:所有继承 `Item` 的类都能直接重写,靠的是接口注入:编译时让 `Item` 带上 `ibx.lib.item.general.CooldownUsable`。依赖本模组的模组要在自己的 `build.gradle` 里配一份,写法同[药水效果](MOB_EFFECT.md#3-在自己的模组里调用),`interfaces.json` 里要有这一条:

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

不想配的话,物品类自己写 `implements CooldownUsable`,游戏里效果一样:

```java
public class ExampleItem extends Item implements CooldownUsable {
    // 照样重写 canUseOnCooldown
}
```
