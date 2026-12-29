package ibx.lib.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import ibx.lib.IbxLib;
import ibx.lib.item.general.IbxItemComponents;
import ibx.lib.registry.DataComponentRegistry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * 跟着物品的阶段（{@link ItemStages}）变的属性，注册物品时登记，存成默认组件
 * （{@link DataComponentRegistry#STATE_ATTRIBUTES}）。阶段一变，装备者的属性和说明框自动跟着变。
 *
 * <pre>{@code
 * ITEMS.registerItem("temper_blade", p -> new IbxSwordItem(p, ToolMaterial.NETHERITE, 4.0F, -2.4F),
 *         p -> ItemStateAttributes.on(p)
 *                 .stage(TEMPER, 1, mods -> mods.add(Attributes.ATTACK_DAMAGE, new AttributeModifier(TEMPER, 2.0, ADD_VALUE), MAINHAND))
 *                 .stage(TEMPER, 3, mods -> mods.add(Attributes.ATTACK_DAMAGE, new AttributeModifier(TEMPER, 6.0, ADD_VALUE), MAINHAND))
 *                 .build());
 * }</pre>
 *
 * <ul>
 *   <li>同一个名字的阶段只取已经达到的最高一条，不累加，所以每条写的是总数；不同名字的阶段各算各的，互相叠加。</li>
 *   <li>只在物品本来的属性上另加，不改写 {@code attribute_modifiers}。</li>
 *   <li>会同时生效的两条不能对同一个属性用同一个修饰符 id，组件初始化时抛异常；同一个名字的不同阶段可以共用。</li>
 *   <li>只管手持和盔甲这些原版装备槽，饰品栏里的不算（Curios 的属性走它自己的组件）。</li>
 * </ul>
 */
public record ItemStateAttributes(List<StageRule> stages) {
    /** 这种阶段到了 {@code from} 起加的属性，直到更高的一条接上。 */
    public record StageRule(Identifier stage, int from, ItemAttributeModifiers modifiers) {
        public static final Codec<StageRule> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Identifier.CODEC.fieldOf("stage").forGetter(StageRule::stage),
                ExtraCodecs.POSITIVE_INT.fieldOf("from").forGetter(StageRule::from),
                ItemAttributeModifiers.CODEC.fieldOf("modifiers").forGetter(StageRule::modifiers)
        ).apply(instance, StageRule::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, StageRule> STREAM_CODEC = StreamCodec.composite(
                Identifier.STREAM_CODEC, StageRule::stage,
                ByteBufCodecs.VAR_INT, StageRule::from,
                ItemAttributeModifiers.STREAM_CODEC, StageRule::modifiers,
                StageRule::new);
    }

    public static final Codec<ItemStateAttributes> CODEC = RecordCodecBuilder.<ItemStateAttributes>create(instance -> instance.group(
            StageRule.CODEC.listOf().fieldOf("stages").forGetter(ItemStateAttributes::stages)
    ).apply(instance, ItemStateAttributes::new)).validate(value -> {
        String problem = value.findProblem();
        return problem == null ? DataResult.success(value) : DataResult.error(() -> problem);
    });

    public static final StreamCodec<RegistryFriendlyByteBuf, ItemStateAttributes> STREAM_CODEC = StreamCodec.composite(
            StageRule.STREAM_CODEC.apply(ByteBufCodecs.list()), ItemStateAttributes::stages,
            ItemStateAttributes::new);

    /** 已经提醒过和物品本来的属性撞 id 的物品，一件只提醒一次。 */
    private static final Set<Item> WARNED = ConcurrentHashMap.newKeySet();

    public ItemStateAttributes {
        stages = List.copyOf(stages);
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(ItemStateAttributes::onItemAttributes);
    }

    /** 开始给一件物品登记，写完调 {@link Builder#build()} 拿回 {@code properties}。 */
    public static Builder on(Item.Properties properties) {
        return new Builder(properties);
    }

    public static final class Builder {
        private final Item.Properties properties;
        private final List<StageRule> stages = new ArrayList<>();

        private Builder(Item.Properties properties) {
            this.properties = properties;
        }

        /** 阶段 stage 到了第 from 阶段（从 1 起）加这些属性，直到更高的一条接上。 */
        public Builder stage(Identifier stage, int from, Consumer<ItemAttributeModifiers.Builder> modifiers) {
            if (from < 1) {
                throw new IllegalArgumentException("Stage " + stage + " attributes must start at 1 or higher, got " + from);
            }
            this.stages.add(new StageRule(stage, from, build(modifiers)));
            return this;
        }

        /** 写进默认组件；同一件物品登记过的（比如基类先登记了一份）接在后面，不顶掉。 */
        public Item.Properties build() {
            ItemStateAttributes added = new ItemStateAttributes(this.stages);
            return IbxItemComponents.then(this.properties, (components, context, item) -> {
                ItemStateAttributes old = components.get(DataComponentRegistry.STATE_ATTRIBUTES.get());
                ItemStateAttributes all = old == null ? added : old.and(added);
                String problem = all.findProblem();
                if (problem != null) {
                    throw new IllegalStateException("Item " + item.identifier() + ": " + problem);
                }
                components.set(DataComponentRegistry.STATE_ATTRIBUTES.get(), all);
            });
        }

        private static ItemAttributeModifiers build(Consumer<ItemAttributeModifiers.Builder> modifiers) {
            ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
            modifiers.accept(builder);
            return builder.build();
        }
    }

    private ItemStateAttributes and(ItemStateAttributes other) {
        List<StageRule> all = new ArrayList<>(this.stages);
        all.addAll(other.stages);
        return new ItemStateAttributes(all);
    }

    /** 会同时生效的两条撞了 id，或者同一个阶段写了两条，返回哪里不对；没问题返回 null。 */
    private @Nullable String findProblem() {
        // 修饰符 → 用它的那种阶段；只有同一种阶段的不同条目可以共用
        Map<String, String> users = new HashMap<>();
        Set<String> steps = new HashSet<>();
        for (StageRule rule : this.stages) {
            String stage = rule.stage().toString();
            if (!steps.add(stage + "@" + rule.from())) {
                return "stage " + stage + " has two sets of attributes starting at " + rule.from();
            }
            Set<String> own = new HashSet<>();
            for (ItemAttributeModifiers.Entry entry : rule.modifiers().modifiers()) {
                String user = users.putIfAbsent(key(entry), stage);
                if (!own.add(key(entry)) || user != null && !user.equals(stage)) {
                    return duplicate(entry);
                }
            }
        }
        return null;
    }

    private static String duplicate(ItemAttributeModifiers.Entry entry) {
        return "state attribute modifier " + entry.modifier().id() + " for " + entry.attribute().getRegisteredName()
                + " is used twice by rules that can be active together";
    }

    /** 装备时会互相顶掉的两条键相同：同一个属性（按注册名比，不同的 Holder 指向同一个也算）、同一个修饰符 id。 */
    private static String key(ItemAttributeModifiers.Entry entry) {
        return entry.attribute().getRegisteredName() + "|" + entry.modifier().id();
    }

    /** 这件物品现在生效的那几条，按登记的顺序。 */
    private List<ItemAttributeModifiers> active(ItemStack stack) {
        List<ItemAttributeModifiers> active = new ArrayList<>();
        for (StageRule rule : this.stages) {
            if (isCurrent(rule, ItemStages.get(stack, rule.stage()))) {
                active.add(rule.modifiers());
            }
        }
        return active;
    }

    /** 现在在第 stage 阶段时，这一条是不是同名里已经达到的最高一条。 */
    private boolean isCurrent(StageRule rule, int stage) {
        if (rule.from() > stage) {
            return false;
        }
        for (StageRule other : this.stages) {
            if (other.stage().equals(rule.stage()) && other.from() > rule.from() && other.from() <= stage) {
                return false;
            }
        }
        return true;
    }

    private static void onItemAttributes(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        ItemStateAttributes rules = stack.get(DataComponentRegistry.STATE_ATTRIBUTES.get());
        if (rules == null) {
            return;
        }
        for (ItemAttributeModifiers modifiers : rules.active(stack)) {
            for (ItemAttributeModifiers.Entry entry : modifiers.modifiers()) {
                boolean taken = event.getModifiers().stream().anyMatch(existing -> key(existing).equals(key(entry)));
                if (!taken) {
                    event.addModifier(entry.attribute(), entry.modifier(), entry.slot());
                } else if (WARNED.add(stack.getItem())) {
                    IbxLib.LOGGER.warn("{}: state attribute modifier {} for {} has the same id as one the item already has, ignored",
                            stack.getItem(), entry.modifier().id(), entry.attribute().getRegisteredName());
                }
            }
        }
    }
}
