# ibx_lib

**简体中文** | [English](README/README_en.md)

---

## 简介

本模组是一个前置库:只放框架,不放具体内容。法术、召唤物、目标选择、装备基类、属性、特效、药水效果、创造栏子栏和物品说明都在这里,其他模组在它上面注册自己的法术、武器和生物。

### 法术

法术是一个注册表条目,施法物品(法杖、法典)带着它;玩家用法术轮盘选、右键放,生物和 Boss 走同一套入口。瞬发、吟唱、引导、蓄力四种施法方式,伤害在施法瞬间算成快照、命中时结算,法力、冷却、法术抗性和暴击都由框架处理;还带法术弹射物、范围效果、射线三个实体基类。

详见 [法术系统](TUTORIAL/SPELL.md)。

### 召唤物

召唤物按名额算:主人的「召唤物上限」是总名额,每只占几个由法术定,名额不够、或者上限变小时,最早召唤的先消散。主人死亡、下线时全部消散;友伤保护、标记目标、击杀归属主人都是自动的,还带一组跟随、协同攻击的 AI 目标。

详见 [召唤物](TUTORIAL/SUMMON.md)。

### 目标选择

通用的「打谁、打哪」模块:指向一个生物、选一个落点、朝一个方向,读条时在目标脚下和地上画出提示。敌我判断全模组一套(队伍、PvP、宠物和召唤物跟主人),法术和物品都能用。

详见 [目标选择](TUTORIAL/TARGETING.md)。

### 装备基类

近战武器(剑、匕首、砍刀、大剑、镰刀、拳套、战锤、斧、双刃斧、矛、三叉戟)、弓、弩、法杖、法典、普通盾、双手盾、3D 盔甲和饰品的物品基类,继承后只写自己的数值和钩子。装了 Better Combat 时,近战武器、法杖、双手盾按种类自带攻击动作。弓弩走属性结算(远程伤害、拉弦时间),箭和三叉戟的伤害不被受伤无敌时间挡(几支同时打中都算),双手盾带盾击,3D 盔甲由 GeckoLib 画、一套共用一个模型,原版或别的模组的盔甲也能换成 3D 模型,盔甲材质可以直接填每个部位的法术抗性,原版弓弩、三叉戟也可以一并接管,原版里只能叠 16 个的物品可以改成叠 64 个,物品稀有度在原版四档之后多了传说(金色)、神话(红色)两档。装了 Curios 时还有一个鞘翅槽:放在里面的鞘翅和穿在胸甲栏一样能滑翔,默认 0 格,由要用的模组自己加。另有套装效果:盔甲、手持物、饰品都能算件,凑够件数给属性和状态效果。物品类还可以重写 `canUseOnCooldown`,让物品在原版物品冷却中也能右键。

详见 [装备基类](TUTORIAL/EQUIPMENT.md)。

### 属性

远程伤害、拉弦、暴击、护甲穿透、生命回复、回复效率、反甲、法力、法术强度、法术抗性与穿透、召唤物上限、坐骑移速与跳跃力、刷扫速度……全部生物都有、全部同步到客户端。背包左边可以打开属性面板,列出玩家身上的全部属性;别的模组可以登记自己属性的默认顺序和默认隐藏,按路径放图标就有图标。

详见 [属性](TUTORIAL/ATTRIBUTE.md)。

### 特效

只管画面、不带结算的三样:地面预警(地上标一块圆或长条)、地面起伏(地表方块像浪一样弹起来)、换颜色的火(实体身上和屏幕上的火换贴图)。服务端一行调用,客户端自己画。另外,隐身的生物连身上的盔甲和手里的物品也一起看不见(原版只藏身体,可在服务端配置里改回原版)。

详见 [特效](TUTORIAL/EFFECT.md)。

### 药水效果

原版 `addEffect` 的扩展版本:末尾多「是否叠加」「上限」两个参数,叠加时在目标现有的等级上往上加、时长取较长的,上限用放大等级、不填就是不封顶。用 mixin 加在 `LivingEntity` 上,写法 `entity.addEffect(效果, 来源, true, 4)`;原版的 `addEffect` 行为不变。另有一个服务端配置可以修改原版中毒:每 10 tick 扣一次、每次扣血等于等级、不吃受伤无敌时间(默认关闭)。

详见 [药水效果](TUTORIAL/MOB_EFFECT.md)。

### 创造栏子栏

把一个创造栏的物品分成几组:创造模式背包左边多一列图标,点一组只显示这一组的物品,再点一次回到整个创造栏。注册创造栏时把 `displayItems` 换成 `CreativeSubTabs`,一组一个 `add`;搜索栏和 JEI 拿到的还是全部物品。

详见 [创造栏子栏](TUTORIAL/CREATIVE_TAB.md)。

### 物品说明

按物品登记说明框里的说明行,插在物品名正下方;长句自动换行、保持颜色,还可以分出一段按住 Shift 才显示的详情。`TooltipLines` 提供一套统一的写法和配色:被动、主动、冷却这些标题行,数值、百分比、秒数、效果名、法术名、物品名、方块名、生物名、群系名、维度名、按键这些带颜色的片段,属性、效果、法术、物品、方块的名字前面还带小图标。在客户端入口里调 `ItemTooltips.register`。

详见 [物品说明](TUTORIAL/TOOLTIP.md)。

---

## 文档

| 文档 | 内容 |
| --- | --- |
| [法术系统](TUTORIAL/SPELL.md) | 注册法术、施法流程、法术容器、法术伤害、法力、法术实体基类、事件 |
| [召唤物](TUTORIAL/SUMMON.md) | `SummonApi`、名额与寿命、`Summoned` 接口、AI 目标、事件 |
| [目标选择](TUTORIAL/TARGETING.md) | `TargetApi`、阵营、瞄准方式、选取时机、读条提示、法术和物品里怎么用 |
| [装备基类](TUTORIAL/EQUIPMENT.md) | 近战、弓弩、法器、盾牌、3D 盔甲、饰品的基类,`RangedWeaponApi`、`ShieldApi`,自动物品标签,物品计数和阶段(`ItemCounters`、`ItemStages`),套装效果,冷却中也能右键 |
| [属性](TUTORIAL/ATTRIBUTE.md) | 属性一览、伤害与治疗的结算顺序、`CriticalStrikeApi`、属性类型、属性面板 |
| [特效](TUTORIAL/EFFECT.md) | `GroundWarnings`、`BlockWave`、`CustomFire`、`ScreenShake`、`GroundFinder` |
| [药水效果](TUTORIAL/MOB_EFFECT.md) | 可叠加、可设上限的 `addEffect`,`IbxEffectTarget`,接口注入配置,修改原版中毒 |
| [创造栏子栏](TUTORIAL/CREATIVE_TAB.md) | `CreativeSubTabs`、分组规则 |
| [物品说明](TUTORIAL/TOOLTIP.md) | `ItemTooltips`、`TooltipLines`、按住 Shift 展开、配色 |
| [配置](TUTORIAL/CONFIG.md) | 服务端配置、启动配置、客户端配置 |
| [指令](TUTORIAL/COMMAND.md) | `/ibx mana`、`spell`、`summon` |

---

## 依赖

| 模组 | 类型 | 说明 |
| --- | --- | --- |
| NeoForge `26.1.2.112+` | **必需** | — |
| Minecraft `26.1.2` | **必需** | — |
| [GeckoLib](https://modrinth.com/mod/geckolib) `5.5.2+` | 可选 | 只有 3D 模型的法术弹射物 `GeoSpellProjectile`、3D 盔甲 `IbxGeoArmorItem`、给已有盔甲换 3D 模型的 `GeoArmorSwaps` 和它们的渲染器用到;用到这些的模组自己要把它设成必需 |
| [Player Animation Library](https://modrinth.com/mod/player-animation-library) `1.2.6+` | 可选(客户端) | 装了才有施法、格挡和盾击时的玩家动作,没装只是手臂不动;它播第一人称动作时,3D 盔甲照它对原版盔甲的规矩藏起来 |
| [Curios API](https://modrinth.com/mod/curios) `15.0.0+` | 可选 | 饰品基类(右键戴上、只戴一个、常驻效果等)、饰品的触发钩子、鞘翅槽、饰品栏里的施法物品、饰品栏界面上的属性面板按钮;物品说明里 Curios 的「栏位:」「佩戴饰品时:」标题改成原版灰色 |
| [Jade](https://modrinth.com/mod/jade) | 可选 | 提示框里在护甲后面显示法术抗性;生物身上不冒粒子、但显示图标的药水效果也显示出来(原版 Jade 只显示冒粒子的,要服务端也装 Jade);第一次进世界时关掉一次 Jade 的「显示Boss」,免得和 Boss 血条重复 |
| [MmmMmmMmmMmm](https://modrinth.com/mod/mmmmmmmmmmmm)(试验假人) | 可选 | 远程、法术暴击显示成暴击数字,法术伤害的数字用专属的蓝色;拿装备右键假人不再直接穿上,空手右键打开装备界面再穿 |
| [JEI](https://modrinth.com/mod/jei) | 可选(客户端) | 属性面板、饰品槽、创造栏子栏显示时让 JEI 的书签栏让开;双手盾(`#c:tools/heavy_shield`)在 JEI 里多一页盾击说明,施法物品和法术容器多一页施法说明(右键施法、法术轮盘) |
| [InventoryHUD+](https://modrinth.com/mod/inventoryhudplus) | 可选(客户端) | 当前法术框避开它贴着快捷栏画的盔甲栏 HUD |
| [Better Combat](https://modrinth.com/mod/better-combat) `3.2.2+` | 可选 | 近战武器、法杖、双手盾的左键攻击动作;没装就是原版挥臂 |

---

## 许可证

本模组以 [MIT 许可证](LICENSE)开源。你可以自由地使用、修改、分发本模组及其源码,或将其打包进整合包(含商业整合包),只需保留版权与许可声明。
