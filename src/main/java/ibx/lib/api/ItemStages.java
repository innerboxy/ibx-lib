package ibx.lib.api;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import ibx.lib.compat.CuriosCompat;
import ibx.lib.compat.curios.CuriosAccess;
import ibx.lib.registry.DataComponentRegistry;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 物品上的通用阶段（{@link DataComponentRegistry#STAGES}）：名字 → 现在第几阶段，没记过是 0；一件物品可以有好几种。
 * 强化等级、切换形态都用它，只有开和关两种状态的就用 0 和 1。名字用自己模组的命名空间，定义成常量（写错名字不会报错，只会读出 0）。
 *
 * <p>上限不存在物品上，由调用处传。全部回到 0 后组件也去掉（限时停在 0、之后还要变的留着）。存盘、同步给客户端，变了不触发换手动画。
 * 读写走这里的静态方法，在服务端写。到了第几阶段加属性见 {@link ibx.lib.item.general.ItemStateAttributes}；
 * 一直在变、要记时刻的数用 {@link ItemCounters}。</p>
 *
 * <p>阶段默认一直留着；用 {@link #setFor} 设的带限时，到点回到指定的阶段，没指定就回到上一阶段。到点由服务端每 tick 检查：玩家的背包、装备和饰品栏，
 * 其他生物的装备。放在箱子里、掉在地上时没人检查，时间照走，回到身上才变。</p>
 */
public record ItemStages(Map<Identifier, Stage> stages) {
    /** 不限时。 */
    private static final long FOREVER = 0L;

    /** 一种阶段：第几阶段、限时到哪个游戏时刻（{@code until} 为 0 表示不限时）、到点回到第几阶段（不限时的没用，记成 0）。 */
    public record Stage(int stage, long until, int back) {
        private static final Codec<Stage> TIMED_CODEC = RecordCodecBuilder.<Stage>create(instance -> instance.group(
                ExtraCodecs.NON_NEGATIVE_INT.fieldOf("stage").forGetter(Stage::stage),
                Codec.LONG.optionalFieldOf("until", FOREVER).forGetter(Stage::until),
                ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("back").forGetter(stage -> Optional.of(stage.back()))
        ).apply(instance, (stage, until, back) -> new Stage(stage, until, back.orElseGet(() -> previous(stage)))))
                .validate(value -> value.stage() > 0 || value.timed() ? DataResult.success(value)
                        : DataResult.error(() -> "Stage 0 is only stored with a time limit"));

        /** 不限时的只写一个数，限时的写成 {@code {stage, until, back}}，{@code back} 不写就是上一阶段。 */
        public static final Codec<Stage> CODEC = Codec.either(ExtraCodecs.POSITIVE_INT, TIMED_CODEC).xmap(
                either -> either.map(stage -> new Stage(stage, FOREVER, 0), timed -> timed),
                stage -> stage.timed() ? Either.right(stage) : Either.left(stage.stage()));

        public static final StreamCodec<ByteBuf, Stage> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Stage::stage,
                ByteBufCodecs.VAR_LONG, Stage::until,
                ByteBufCodecs.VAR_INT, Stage::back,
                Stage::new);

        public Stage {
            back = until == FOREVER ? 0 : Math.max(0, back);
        }

        /** 带限时没有。 */
        public boolean timed() {
            return this.until != FOREVER;
        }
    }

    public static final Codec<ItemStages> CODEC =
            Codec.unboundedMap(Identifier.CODEC, Stage.CODEC).xmap(ItemStages::new, ItemStages::stages);

    public static final StreamCodec<ByteBuf, ItemStages> STREAM_CODEC =
            ByteBufCodecs.<ByteBuf, Identifier, Stage, Map<Identifier, Stage>>map(HashMap::new, Identifier.STREAM_CODEC, Stage.STREAM_CODEC)
                    .map(ItemStages::new, ItemStages::stages);

    /** 组件的值不能变，存一份不可改的。 */
    public ItemStages {
        stages = Map.copyOf(stages);
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(ItemStages::onEntityTick);
    }

    /** 现在第几阶段，没记过是 0。 */
    public static int get(ItemStack stack, Identifier name) {
        Stage stage = find(stack, name);
        return stage == null ? 0 : stage.stage();
    }

    /** 设成第几阶段，不限时（原来有限时就去掉），别的不动；stage ≤ 0 就清掉。 */
    public static void set(ItemStack stack, Identifier name, int stage) {
        put(stack, name, stage, FOREVER, 0);
    }

    /** 同 {@link #setFor(ItemStack, Identifier, int, int, long, int)}，到点回到上一阶段（stage - 1）。 */
    public static void setFor(ItemStack stack, Identifier name, int stage, int ticks, long now) {
        setFor(stack, name, stage, ticks, now, previous(stage));
    }

    /**
     * 设成第几阶段（可以是 0），从 now 起 ticks 个 tick 后回到第 back 阶段（不小于 0），回去之后不限时。
     * 限时中再设一次就重新计时；ticks ≤ 0 就直接到 back。
     */
    public static void setFor(ItemStack stack, Identifier name, int stage, int ticks, long now, int back) {
        if (ticks <= 0) {
            set(stack, name, back);
        } else {
            put(stack, name, stage, now + ticks, back);
        }
    }

    /** 限时的阶段还剩多少 tick；不限时、没记过、已经到点都是 0。 */
    public static int ticksLeft(ItemStack stack, Identifier name, long now) {
        Stage stage = find(stack, name);
        return stage == null || !stage.timed() ? 0 : Math.clamp(stage.until() - now, 0, Integer.MAX_VALUE);
    }

    /** 升一阶段（升完不限时），到 max 为止；升了返回 true，已经到顶返回 false。 */
    public static boolean advance(ItemStack stack, Identifier name, int max) {
        int stage = get(stack, name);
        if (stage >= max) {
            return false;
        }
        set(stack, name, stage + 1);
        return true;
    }

    /** 换到下一个阶段（不限时），一共 count 个（0 ~ count - 1），最后一个之后回到 0；返回换到了第几阶段。 */
    public static int cycle(ItemStack stack, Identifier name, int count) {
        int next = get(stack, name) + 1;
        if (next >= count) {
            next = 0;
        }
        set(stack, name, next);
        return next;
    }

    /** 已经到点的限时阶段回到该回的阶段。身上的物品 lib 每 tick 都会调，别处放着的物品要结算时自己调。 */
    public static void expire(ItemStack stack, long now) {
        ItemStages all = stack.get(type());
        if (all == null) {
            return;
        }
        all.stages().forEach((name, stage) -> {
            if (stage.timed() && stage.until() <= now) {
                set(stack, name, stage.back());
            }
        });
    }

    private static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity entity) || entity.level().isClientSide()) {
            return;
        }
        long now = entity.level().getGameTime();
        if (entity instanceof Player player) {
            Inventory inventory = player.getInventory();
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                expire(inventory.getItem(i), now);
            }
            if (CuriosCompat.isLoaded()) {
                CuriosAccess.forEachCurio(player, stack -> expire(stack, now));
            }
        } else {
            for (EquipmentSlot slot : EquipmentSlot.VALUES) {
                expire(entity.getItemBySlot(slot), now);
            }
        }
    }

    private static int previous(int stage) {
        return Math.max(0, stage - 1);
    }

    private static void put(ItemStack stack, Identifier name, int stage, long until, int back) {
        ItemStages old = stack.get(type());
        Map<Identifier, Stage> stages = new HashMap<>(old == null ? Map.of() : old.stages());
        Stage value = new Stage(Math.max(0, stage), until, back);
        // 停在 0、之后也不会变的不用存
        if (value.stage() == 0 && value.back() == 0) {
            stages.remove(name);
        } else {
            stages.put(name, value);
        }
        if (stages.isEmpty()) {
            stack.remove(type());
        } else {
            stack.set(type(), new ItemStages(stages));
        }
    }

    private static @Nullable Stage find(ItemStack stack, Identifier name) {
        ItemStages all = stack.get(type());
        return all == null ? null : all.stages().get(name);
    }

    private static DataComponentType<ItemStages> type() {
        return DataComponentRegistry.STAGES.get();
    }
}
