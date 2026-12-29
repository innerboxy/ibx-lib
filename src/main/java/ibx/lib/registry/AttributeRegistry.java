package ibx.lib.registry;

import ibx.lib.IbxLib;
import ibx.lib.attribute.FlagAttribute;
import ibx.lib.attribute.UnitAttribute;
import ibx.lib.attribute.WeaponAttribute;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.PercentageAttribute;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 本模组注册的属性（Attribute）。
 *
 * <p>两个远程属性对标近战的 {@code attack_damage}：实体基础值 0，数值由武器物品的属性修饰符提供
 * （见 {@link ibx.lib.item.general.IbxRangedWeaponStats}）。
 * 本类注册的所有属性都挂到全部生物上，见 {@code attachToLivingEntities}。</p>
 */
public final class AttributeRegistry {
    private AttributeRegistry() {}

    public static final DeferredRegister<Attribute> ATTRIBUTES =
            DeferredRegister.create(Registries.ATTRIBUTE, IbxLib.MODID);

    /** 武器"基础远程伤害"修饰符的 id（对标原版 {@code minecraft:base_attack_damage}）。 */
    public static final Identifier BASE_RANGED_DAMAGE_ID =
            Identifier.fromNamespaceAndPath(IbxLib.MODID, "base_ranged_damage");

    /** 武器"基础拉弓时间"修饰符的 id。 */
    public static final Identifier BASE_DRAW_TIME_ID =
            Identifier.fromNamespaceAndPath(IbxLib.MODID, "base_draw_time");

    /** 法器"基础法术强度"修饰符的 id。 */
    public static final Identifier BASE_SPELL_POWER_ID =
            Identifier.fromNamespaceAndPath(IbxLib.MODID, "base_spell_power");

    /** 拉弓时间数值的语言键。自带的语言文件里只是 {@code "%s"}（单位写在属性名「拉弦时间(秒)」里），别的语言 / 材质包可以改成带单位的写法。 */
    public static final String SECONDS_VALUE_KEY = "attribute.value." + IbxLib.MODID + ".seconds";

    /** 远程伤害 Ranged Damage：远程武器命中时的伤害点数，弩 = 本值，弓 = 本值 × 蓄力百分比。 */
    public static final DeferredHolder<Attribute, Attribute> RANGED_DAMAGE =
            ATTRIBUTES.register("ranged_damage",
                    () -> new WeaponAttribute(
                            "attribute.name." + IbxLib.MODID + ".ranged_damage",
                            0.0D,    // 默认值
                            0.0D,    // 最小值
                            2048.0D, // 最大值
                            BASE_RANGED_DAMAGE_ID,
                            null
                    ).setSyncable(true));

    /**
     * 拉弦时间 Draw Time：武器的基础拉弦秒数，实际还要除以 {@link #DRAW_SPEED}；只由武器提供，射手自身的快慢走 {@link #DRAW_SPEED}。
     * 越大越坏，所以 Sentiment 取 NEGATIVE。最小值放到负数只为让负修饰符如实显示，总值不大于 0 时由
     * {@link ibx.lib.api.RangedWeaponApi#getFullDrawTicks} 兜底。
     */
    public static final DeferredHolder<Attribute, Attribute> DRAW_TIME =
            ATTRIBUTES.register("draw_time",
                    () -> new WeaponAttribute(
                            "attribute.name." + IbxLib.MODID + ".draw_time",
                            0.0D,    // 默认值
                            -1024.0D, // 最小值
                            1024.0D, // 最大值
                            BASE_DRAW_TIME_ID,
                            SECONDS_VALUE_KEY
                    ).setSyncable(true).setSentiment(Attribute.Sentiment.NEGATIVE));

    /**
     * 拉弦速率 Draw Speed：{@code 实际拉弦时间 = draw_time ÷ 本值}，用除法让加速收益递减、永远减不到 0。
     * 加成建议用 {@code add_multiplied_base}。
     */
    public static final DeferredHolder<Attribute, Attribute> DRAW_SPEED =
            ATTRIBUTES.register("draw_speed",
                    () -> new RangedAttribute(
                            "attribute.name." + IbxLib.MODID + ".draw_speed",
                            1.0D,    // 默认值
                            0.01D,   // 最小值
                            1024.0D  // 最大值
                    ).setSyncable(true));

    /** 暴击率 Critical Chance：0~1 之间按概率判定，<b>大于等于 1 必定暴击</b>。判定见 {@link ibx.lib.api.CriticalStrikeApi}。 */
    public static final DeferredHolder<Attribute, Attribute> CRITICAL_CHANCE =
            ATTRIBUTES.register("critical_chance",
                    () -> new PercentageAttribute(
                            "attribute.name." + IbxLib.MODID + ".critical_chance",
                            0.05D,   // 默认值
                            0.0D,    // 最小值
                            1024.0D  // 最大值
                    ).setSyncable(true));

    /** 暴击伤害 Critical Damage：暴击时的<b>额外</b>伤害比例，{@code 最终伤害 = 原伤害 × (1 + 本值)}。 */
    public static final DeferredHolder<Attribute, Attribute> CRITICAL_DAMAGE =
            ATTRIBUTES.register("critical_damage",
                    () -> new PercentageAttribute(
                            "attribute.name." + IbxLib.MODID + ".critical_damage",
                            0.5D,    // 默认值
                            0.0D,    // 最小值
                            2048.0D  // 最大值
                    ).setSyncable(true));

    /**
     * 护甲穿透 Armor Penetration：{@code 实际减免 = 护甲减免 × (1 − 本值)}，读攻击者（弹射物读射手）。
     * 只打折护甲这一步，保护附魔和抗性效果照常减免。
     */
    public static final DeferredHolder<Attribute, Attribute> ARMOR_PENETRATION =
            ATTRIBUTES.register("armor_penetration",
                    () -> new PercentageAttribute(
                            "attribute.name." + IbxLib.MODID + ".armor_penetration",
                            0.0D,    // 默认值
                            0.0D,    // 最小值
                            1.0D     // 最大值
                    ).setSyncable(true));

    /** 回复效率 Heal Efficiency：{@code 实际回复量 = 回复量 × 本值}。结算见 {@link ibx.lib.event.HealHandler}。 */
    public static final DeferredHolder<Attribute, Attribute> HEAL_EFFICIENCY =
            ATTRIBUTES.register("heal_efficiency",
                    () -> new RangedAttribute(
                            "attribute.name." + IbxLib.MODID + ".heal_efficiency",
                            1.0D,    // 默认值
                            0.0D,    // 最小值
                            1024.0D  // 最大值
                    ).setSyncable(true));

    /**
     * 反甲 Thorns：被攻击后对攻击者造成本值点 {@code minecraft:thorns} 伤害，伤害来源算被攻击的这个实体。
     * 原版荆棘附魔由数据包改成按等级加本属性。结算见 {@link ibx.lib.event.DamageHandler}。
     */
    public static final DeferredHolder<Attribute, Attribute> THORNS =
            ATTRIBUTES.register("thorns",
                    () -> new RangedAttribute(
                            "attribute.name." + IbxLib.MODID + ".thorns",
                            0.0D,    // 默认值
                            0.0D,    // 最小值
                            2048.0D  // 最大值
                    ).setSyncable(true));

    /** 每秒数值的语言键（"%s/秒"）。 */
    public static final String PER_SECOND_VALUE_KEY = "attribute.value." + IbxLib.MODID + ".per_second";

    /** 生命回复 Health Regeneration：每秒回复的生命点数（固定值），走原版 {@code heal}，所以也乘 {@link #HEAL_EFFICIENCY}。 */
    public static final DeferredHolder<Attribute, Attribute> HEALTH_REGENERATION =
            ATTRIBUTES.register("health_regeneration",
                    () -> new UnitAttribute(
                            "attribute.name." + IbxLib.MODID + ".health_regeneration",
                            0.0D,     // 默认值
                            0.0D,     // 最小值
                            2048.0D,  // 最大值
                            PER_SECOND_VALUE_KEY
                    ).setSyncable(true));

    /** 最大法力值 Max Mana：上限降低时当前法力被截断，提高时不自动补满（同原版血量）。当前法力见 {@link ibx.lib.api.ManaApi}。 */
    public static final DeferredHolder<Attribute, Attribute> MAX_MANA =
            ATTRIBUTES.register("max_mana",
                    () -> new RangedAttribute(
                            "attribute.name." + IbxLib.MODID + ".max_mana",
                            100.0D,       // 默认值
                            0.0D,         // 最小值
                            1000000.0D    // 最大值
                    ).setSyncable(true));

    /** 法力回复效率 Mana Regeneration：每秒回复的法力点数（固定值），负数表示持续流失。结算见 {@link ibx.lib.event.ManaHandler}。 */
    public static final DeferredHolder<Attribute, Attribute> MANA_REGENERATION =
            ATTRIBUTES.register("mana_regeneration",
                    () -> new UnitAttribute(
                            "attribute.name." + IbxLib.MODID + ".mana_regeneration",
                            2.0D,     // 默认值
                            -1024.0D, // 最小值
                            1024.0D,  // 最大值
                            PER_SECOND_VALUE_KEY
                    ).setSyncable(true));

    /**
     * 法力消耗倍率 Mana Cost Multiplier：实际消耗 = 基础消耗 × 本值，越大越坏，所以 Sentiment 取 NEGATIVE。
     * 减耗用 {@code add_multiplied_total}（连乘，永远叠不到 0）；{@code add_multiplied_base} 的多个减值是相加的，会叠成免费。
     */
    public static final DeferredHolder<Attribute, Attribute> MANA_COST_MULTIPLIER =
            ATTRIBUTES.register("mana_cost_multiplier",
                    () -> new RangedAttribute(
                            "attribute.name." + IbxLib.MODID + ".mana_cost_multiplier",
                            1.0D,    // 默认值
                            0.0D,    // 最小值
                            1024.0D  // 最大值
                    ).setSyncable(true).setSentiment(Attribute.Sentiment.NEGATIVE));

    /**
     * 法术强度 Spell Power：法术伤害与治疗的基础值，法术按系数取用。对标 {@link #RANGED_DAMAGE}：由法器用
     * {@link #BASE_SPELL_POWER_ID} 挂 ADD_VALUE 修饰符提供，施法时读进 {@link ibx.lib.api.SpellDamageContext}。
     */
    public static final DeferredHolder<Attribute, Attribute> SPELL_POWER =
            ATTRIBUTES.register("spell_power",
                    () -> new WeaponAttribute(
                            "attribute.name." + IbxLib.MODID + ".spell_power",
                            0.0D,    // 默认值
                            0.0D,    // 最小值
                            2048.0D, // 最大值
                            BASE_SPELL_POWER_ID,
                            null
                    ).setSyncable(true));

    /**
     * 法术冷却倍率 Spell Cooldown Ratio：实际冷却 = 基础冷却 × 本值，越大越坏；减冷却的约定同 {@link #MANA_COST_MULTIPLIER}。
     * 结算见 {@link ibx.lib.spell.SpellCasting#getCooldownTicks}。
     */
    public static final DeferredHolder<Attribute, Attribute> SPELL_COOLDOWN_RATIO =
            ATTRIBUTES.register("spell_cooldown_ratio",
                    () -> new RangedAttribute(
                            "attribute.name." + IbxLib.MODID + ".spell_cooldown_ratio",
                            1.0D,    // 默认值
                            0.0D,    // 最小值
                            1024.0D  // 最大值
                    ).setSyncable(true).setSentiment(Attribute.Sentiment.NEGATIVE));

    /**
     * 施法速率 Cast Speed：{@code 实际吟唱时间 = 法术吟唱时间 ÷ 本值}，口径同 {@link #DRAW_SPEED}。
     * 结算见 {@link ibx.lib.spell.SpellCasting#getCastTicks}。
     */
    public static final DeferredHolder<Attribute, Attribute> SPELL_CAST_SPEED =
            ATTRIBUTES.register("spell_cast_speed",
                    () -> new RangedAttribute(
                            "attribute.name." + IbxLib.MODID + ".spell_cast_speed",
                            1.0D,    // 默认值
                            0.01D,   // 最小值
                            1024.0D  // 最大值
                    ).setSyncable(true));

    /**
     * 法术抗性 Spell Resistance：法术伤害的"护甲点"，套原版护甲公式（{@code CombatRules#getDamageAfterAbsorb}），
     * 韧性用原版 {@code armor_toughness}。装备用 ADD_VALUE 给点数；公式和结算见 {@link ibx.lib.event.DamageHandler}。
     */
    public static final DeferredHolder<Attribute, Attribute> SPELL_RESISTANCE =
            ATTRIBUTES.register("spell_resistance",
                    () -> new RangedAttribute(
                            "attribute.name." + IbxLib.MODID + ".spell_resistance",
                            0.0D,    // 默认值
                            0.0D,    // 最小值
                            4096.0D  // 最大值
                    ).setSyncable(true));

    /**
     * 法术穿透 Spell Penetration：{@code 实际减免 = 法术抗性减免 × (1 − 本值)}，口径同 {@link #ARMOR_PENETRATION}。
     * 施法时读进快照（{@link ibx.lib.api.SpellDamageSnapshot}），之后换装备不影响已经放出去的法术。
     */
    public static final DeferredHolder<Attribute, Attribute> SPELL_PENETRATION =
            ATTRIBUTES.register("spell_penetration",
                    () -> new PercentageAttribute(
                            "attribute.name." + IbxLib.MODID + ".spell_penetration",
                            0.0D,    // 默认值
                            0.0D,    // 最小值
                            1.0D     // 最大值
                    ).setSyncable(true));

    /**
     * 法术可暴击 Spells Can Crit：开关（{@link FlagAttribute}），开着时法术按 {@link #CRITICAL_CHANCE} / {@link #CRITICAL_DAMAGE} 暴击，
     * 每个目标各掷一次，治疗法术同样适用。
     */
    public static final DeferredHolder<Attribute, Attribute> CAN_SPELL_CRIT =
            ATTRIBUTES.register("can_spell_crit",
                    () -> new FlagAttribute(
                            "attribute.name." + IbxLib.MODID + ".can_spell_crit"
                    ).setSyncable(true));

    /**
     * 召唤物上限 Max Summons：同时在场的召唤物最多占几个名额（每只占几个由召唤法术定），超了让最早召唤的消散。
     * 结算见 {@link ibx.lib.summon.SummonApi}。
     */
    public static final DeferredHolder<Attribute, Attribute> MAX_SUMMONS =
            ATTRIBUTES.register("max_summons",
                    () -> new RangedAttribute(
                            "attribute.name." + IbxLib.MODID + ".max_summons",
                            1.0D,    // 默认值
                            0.0D,    // 最小值
                            1024.0D  // 最大值
                    ).setSyncable(true));

    /**
     * 坐骑移速 Mount Speed：挂在骑手身上，骑手操控坐骑时给坐骑的 {@code movement_speed} 挂一个同比例的
     * {@code add_multiplied_base} 修饰符，下马就摘掉；快乐恶魂飞行看 {@code flying_speed}，不受影响。同步见 {@link ibx.lib.event.MountHandler}。
     */
    public static final DeferredHolder<Attribute, Attribute> MOUNT_SPEED =
            ATTRIBUTES.register("mount_speed",
                    () -> new PercentageAttribute(
                            "attribute.name." + IbxLib.MODID + ".mount_speed",
                            0.0D,    // 默认值
                            -1.0D,   // 最小值
                            1024.0D  // 最大值
                    ).setSyncable(true));

    /** 坐骑跳跃力 Mount Jump Strength：口径同 {@link #MOUNT_SPEED}，加到坐骑的 {@code jump_strength} 上。 */
    public static final DeferredHolder<Attribute, Attribute> MOUNT_JUMP_STRENGTH =
            ATTRIBUTES.register("mount_jump_strength",
                    () -> new PercentageAttribute(
                            "attribute.name." + IbxLib.MODID + ".mount_jump_strength",
                            0.0D,    // 默认值
                            -1.0D,   // 最小值
                            1024.0D  // 最大值
                    ).setSyncable(true));

    /**
     * 刷扫速度 Brush Speed：{@code 两次刷扫的间隔 = 10 tick ÷ 本值}，口径同 {@link #DRAW_SPEED}。每 tick 最多刷一下，所以大于 10 不再变快。
     * 结算见 {@link ibx.lib.api.BrushApi}。
     */
    public static final DeferredHolder<Attribute, Attribute> BRUSH_SPEED =
            ATTRIBUTES.register("brush_speed",
                    () -> new RangedAttribute(
                            "attribute.name." + IbxLib.MODID + ".brush_speed",
                            1.0D,    // 默认值
                            0.1D,    // 最小值
                            1024.0D  // 最大值
                    ).setSyncable(true));

    public static void register(IEventBus modEventBus) {
        ATTRIBUTES.register(modEventBus);
        modEventBus.addListener(AttributeRegistry::attachToLivingEntities);
        makeVanillaAttributesSyncable();
    }

    /**
     * 让原版的攻击伤害、击退、击退抗性同步到客户端：原版没给它们标同步，装备的修饰符又只在服务端加，
     * 客户端（属性面板）读到的永远是基础值。在模组构造时调用，早于任何实体生成。
     */
    private static void makeVanillaAttributesSyncable() {
        Attributes.ATTACK_DAMAGE.value().setSyncable(true);
        Attributes.ATTACK_KNOCKBACK.value().setSyncable(true);
        Attributes.KNOCKBACK_RESISTANCE.value().setSyncable(true);
    }

    /**
     * 把本类注册的所有属性挂到全部生物上（遍历注册表条目，新加的属性自动挂上）。
     * 玩家必须挂：tooltip 渲染基础值时会调 {@code player.getAttributeBaseValue}，没有该属性会直接抛异常。
     */
    private static void attachToLivingEntities(EntityAttributeModificationEvent event) {
        for (EntityType<? extends LivingEntity> type : event.getTypes()) {
            for (DeferredHolder<Attribute, ? extends Attribute> attribute : ATTRIBUTES.getEntries()) {
                if (!event.has(type, attribute)) {
                    event.add(type, attribute);
                }
            }
        }
    }
}
