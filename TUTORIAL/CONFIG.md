# 配置

**简体中文** | [English](CONFIG_en.md)

[← 返回首页](../README.md)

---

## 1. 服务端配置

配置类型为 **SERVER**,随存档保存在 `<存档>/serverconfig/ibx_lib-server.toml`,会同步给客户端。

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

| 选项 | 类型 | 默认 | 说明 |
| --- | --- | --- | --- |
| `enableVanillaCritical` | boolean | `false` | 是否保留原版的跳劈必暴。开启后跳劈仍必定暴击,平地攻击另按暴击率判定(两者取或)。无论开关如何,暴击倍率都取 `critical_damage`(见 [属性 3](ATTRIBUTE.md#3-伤害与治疗的结算顺序))。 |
| `hideEquipmentWhenInvisible` | boolean | `true` | 隐身的生物是否连盔甲、鞘翅、头上戴的南瓜 / 头颅和手里的物品也一起藏起来;`false` 为原版,只藏身体。看得见隐身的人(旁观者、开了「看见隐身队友」的队友)照原版显示;盔甲架不受影响;第一人称自己手里的物品照常显示。按服务器的值算,玩家在客户端改不了。 |
| `modifyVanillaPoison` | boolean | `false` | 是否修改原版中毒:每次扣血等于中毒等级(I 级 1 点、每级 +1,不封顶),每 10 tick 扣一次(不随等级变),不吃受伤无敌时间;照原版不会把生物毒死。见 [药水效果 4](MOB_EFFECT.md#4-修改原版中毒)。 |

> SERVER 配置在存档加载后才可用。开发者在代码里读要走 `Config.get(选项)`:配置还没加载时(注册期、主菜单)它取默认值;直接调选项的 `get()` 会抛异常。

---

## 2. 启动配置

配置类型为 **STARTUP**,文件位于 `config/ibx_lib-startup.toml`。这几项要在物品注册时就定下来(原版物品的默认属性、堆叠上限在那时烤进物品),所以放在启动配置里。

```toml
#是否接管原版弓、弩与三叉戟，让它们按本模组的远程属性结算。
takeOverVanillaRangedWeapons = true
#是否把原版里堆叠上限为 16 的物品改成 64。
raiseVanillaStackSizes = true
```

| 选项 | 类型 | 默认 | 说明 |
| --- | --- | --- | --- |
| `takeOverVanillaRangedWeapons` | boolean | `true` | 是否接管原版弓、弩与三叉戟。开启后原版弓弩带上远程伤害 / 拉弦时间属性,伤害、蓄力、装填、暴击与本模组的弓弩一致,副手不能用;手持原版弓弩的生物(骷髅、掠夺者等)同样按属性结算。原版三叉戟主手带上 8 点远程伤害,掷出去的伤害、暴击与本模组的三叉戟一致,副手不能用;溺尸掷戟同样按属性结算。关闭则保持原版(见 [装备基类](EQUIPMENT.md))。 |
| `raiseVanillaStackSizes` | boolean | `true` | 是否把原版里堆叠上限为 16 的物品改成 64:告示牌、悬挂式告示牌、旗帜、雪球、鸡蛋、末影珍珠、铁桶、盔甲架、蜂蜜瓶。成书仍是 16(见 [装备基类](EQUIPMENT.md))。 |

- **改完要重启游戏**才生效。
- **不会同步**:服务端和客户端各读各的文件。两边要改成一致,否则客户端显示的数值(tooltip、拉弓动画、堆叠上限)会和服务端实际结算对不上。多人游戏时,整合包要让服务器和玩家用同一份文件。

---

## 3. 客户端配置

每个玩家自己的显示和操作设置,文件位于 `config/ibx_lib-client.toml`,不同步。也可以在模组列表里点本模组的「配置」改;施法相关的五项还在 **选项 → 控制 → 法术操作设置** 里(控制界面里「鼠标设置… / 按键绑定…」下面一行的按钮)。都是现读的,游戏里改了立即生效。代码里读走 `ClientConfig.get(选项)`(颜色走 `ClientConfig.color(选项)`),没加载时取默认值。

### HUD 与画面

| 选项 | 类型 | 默认 | 说明 |
| --- | --- | --- | --- |
| `vanillaHud` | boolean | `true` | 是否使用原版的生命、饥饿、护甲、氧气、等级显示。`false` 时心形 / 鸡腿换成生命条、饥饿条(氧气画在生命条外框上),隐藏原版护甲行,等级数字挪到经验条正中。吟唱条、蓝条不受这一项影响,两种都显示,叠在生命 / 饥饿那几行上方。 |
| `alwaysShowManaBar` | boolean | `false` | 蓝条是否常驻。`false` 时蓝不满才显示,回满 3 秒后淡出。 |
| `replaceFireOverlay` | boolean | `true` | 第一人称着火时,`true` 换成屏幕四角的火焰边框(中间不挡视线);`false` 为原版镜头前的两大片火(见 [特效 4](EFFECT.md#4-换颜色的火))。 |
| `preferSkinCape` | boolean | `false` | 穿着自带披风、翅膀的 3D 盔甲、皮肤又有披风时背上显示哪个:`false` 显示盔甲的,`true` 显示皮肤披风。游戏里在 选项 → 皮肤自定义 里改;是玩家自己的样子,会告诉服务端,别的玩家看他也是这样(见 [装备 7](EQUIPMENT.md#背上的部件))。 |
| `screenShake` | double(0.0~1.0) | `1.0` | 震屏强度(砸地、爆炸时镜头抖动的幅度),`0` 为关掉(见 [特效 5](EFFECT.md#5-震屏))。 |
| `spellWheelScale` | double(1.0~4.0) | `2.3` | 法术轮盘的大小倍数,以「刚好放得下 16×16 图标」为 1。屏幕放不下时自动缩小,但不小于 1。 |

### 施法操作(也在 选项 → 控制 → 法术操作设置 里)

| 选项 | 界面里的名字 | 默认 | 说明 |
| --- | --- | --- | --- |
| `toggleCastSpell` | 吟唱法术 | `true`(切换) | 切换:按一下右键开始,读完自动放出,读条中再按一下取消。按住:按住右键读条,松开取消。 |
| `toggleChannelSpell` | 引导法术 | `false`(按住) | 切换:按一下右键开始,蓝耗尽或再按一下结束。按住:按住右键持续引导,松开结束。 |
| `spellWheelSelectOnRelease` | 法术轮盘选择 | `true`(可以不点击) | 可以不点击:松开轮盘键时选中鼠标指着的那格(指着中间空白不改),左键点选也照常有效。必须点击:只有左键点一格才选中。 |
| `targetUnitLockAtStart` | 指向目标 | `false`(生效时选取) | 指向型(锁一个生物)什么时候选目标。生效时选取:开始时选中的只当后备,读完 / 松手时按当时的准星重新选。开始时锁定:开始时选中就锁死,读条中目标死了、走远了就取消。 |
| `targetPointLockAtStart` | 地点目标 | `false`(生效时选取) | 地点型(选落点)什么时候选落点。生效时选取:读完 / 松手时按当时的准星重新选。开始时锁定:开始时选中就定下。 |

后两项会告诉服务端,改了马上生效(见 [目标选择](TARGETING.md))。

### 目标提示

读条时地上的提示(锁定目标脚下、范围的圆 / 扇形),见 [目标选择](TARGETING.md)。

| 选项 | 类型 | 默认 | 说明 |
| --- | --- | --- | --- |
| `showTargetSelf` | boolean | `true` | 是否显示自己的。 |
| `showTargetPlayerAlly` | boolean | `true` | 是否显示友方玩家的(友方 / 敌方相对你来说,按服务器的 PvP 规则和队伍算)。 |
| `showTargetPlayerEnemy` | boolean | `true` | 是否显示敌方玩家的。 |
| `showTargetMobAlly` | boolean | `true` | 是否显示友方生物(你的宠物、召唤物……)的。 |
| `showTargetMobEnemy` | boolean | `true` | 是否显示敌方生物(怪物、Boss……)的。 |
| `targetColorAlly` | `#RRGGBB` | `#55D16A` | 作用于友方的(治疗、护盾……)颜色。 |
| `targetColorEnemy` | `#RRGGBB` | `#E5484D` | 作用于敌方的(伤害、减益……)颜色。 |
| `targetColorAll` | `#RRGGBB` | `#F2C230` | 敌我都作用的,以及只标落点的颜色。 |

三个颜色也用在地面预警上(见 [特效 2](EFFECT.md#2-地面预警));地面预警不跟上面的显示开关走。颜色写错时按默认值算。

### 属性面板

背包左边的属性面板(见 [属性 7](ATTRIBUTE.md#7-属性面板)),一般在面板的设置界面里改。

| 选项 | 类型 | 默认 | 说明 |
| --- | --- | --- | --- |
| `attributePanelOpen` | boolean | `false` | 面板是否开着(点卷轴按钮开关,记住上次的状态)。 |
| `attributePanelShowIcons` | boolean | `true` | 每行是否画图标。 |
| `attributePanelShowNames` | boolean | `true` | 每行是否写属性名。 |
| `attributePanelGroupByMod` | boolean | `false` | 是否按模组分组(带组名);`false` 不分组排成一列。 |
| `attributePanelHideDefault` | boolean | `false` | 是否不列出还是默认值的属性(只列被装备、效果等改过的)。 |
| `attributePanelSort` | `DEFAULT` / `NAME` / `CUSTOM` | `DEFAULT` | 默认顺序 / 按名称 / 自定义(设置界面里用 ▲▼ 调的顺序)。 |
| `attributePanelOrder` | 属性 id 列表 | 空 | 自定义顺序,排序选 `CUSTOM` 时用;没列出的按默认顺序接在后面。 |
| `attributePanelHidden` | 属性 id 列表 | 见说明 | 面板里不显示的属性。默认不显示镜头距离、路径点传输 / 接收距离、名称标签渲染距离、创造模式飞行;别的模组登记了「默认不显示」的属性,打开面板时也会加进来一次(见下一项)。 |
| `attributePanelDefaultsApplied` | 属性 id 列表 | 空 | 内部记录,一般不用改:别的模组登记了「默认不显示」(见 [属性 7](ATTRIBUTE.md#7-属性面板))、已经替你隐藏过一次的属性。隐藏过之后你在设置界面里勾回来就一直显示;从这里删掉一项,下次打开属性面板会再替你隐藏它一次。 |

### 其他

| 选项 | 类型 | 默认 | 说明 |
| --- | --- | --- | --- |
| `jadeBossesHiddenOnce` | boolean | `false` | 内部记录,一般不用改:是否已经替你关掉过 Jade 的「显示Boss」(装了 Jade 才有用)。Jade 准星对着 Boss 时会再显示一遍血量,和 Boss 血条重复,所以第一次进世界时自动关一次;之后在 Jade 里重新打开就不会再关。改回 `false`,下次进世界会再关一次。 |
