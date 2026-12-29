package ibx.lib.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import ibx.lib.registry.DataComponentRegistry;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * 物品上的通用计数（{@link DataComponentRegistry#COUNTERS}）：一件物品可以同时记好几种数，按名字分开，互不影响。
 * 名字用自己模组的命名空间，定义成常量（写错名字不会报错，只会读出 0）。
 *
 * <p>没记过的名字读出来是 0；所有计数都清空后组件也去掉。存盘、同步给客户端，变了不触发换手动画。
 * 读写走这里的静态方法，在服务端写。</p>
 */
public record ItemCounters(Map<Identifier, Counter> counters) {
    /** 一种计数：数到几、最后一次记数的游戏时刻。 */
    public record Counter(int count, long tick) {
        public static final Codec<Counter> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.INT.fieldOf("count").forGetter(Counter::count),
                Codec.LONG.optionalFieldOf("tick", 0L).forGetter(Counter::tick)
        ).apply(instance, Counter::new));

        public static final StreamCodec<ByteBuf, Counter> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Counter::count,
                ByteBufCodecs.VAR_LONG, Counter::tick,
                Counter::new);
    }

    public static final Codec<ItemCounters> CODEC =
            Codec.unboundedMap(Identifier.CODEC, Counter.CODEC).xmap(ItemCounters::new, ItemCounters::counters);

    public static final StreamCodec<ByteBuf, ItemCounters> STREAM_CODEC =
            ByteBufCodecs.<ByteBuf, Identifier, Counter, Map<Identifier, Counter>>map(HashMap::new, Identifier.STREAM_CODEC, Counter.STREAM_CODEC)
                    .map(ItemCounters::new, ItemCounters::counters);

    /** 组件的值不能变，存一份不可改的。 */
    public ItemCounters {
        counters = Map.copyOf(counters);
    }

    /** 这种计数现在数到几，没记过是 0。 */
    public static int count(ItemStack stack, Identifier name) {
        Counter counter = get(stack, name);
        return counter == null ? 0 : counter.count();
    }

    /** 把这种计数记成 count（时刻 tick）；count ≤ 0 就清掉。 */
    public static void set(ItemStack stack, Identifier name, int count, long tick) {
        ItemCounters old = stack.get(type());
        Map<Identifier, Counter> counters = new HashMap<>(old == null ? Map.of() : old.counters());
        if (count <= 0) {
            counters.remove(name);
        } else {
            counters.put(name, new Counter(count, tick));
        }
        if (counters.isEmpty()) {
            stack.remove(type());
        } else {
            stack.set(type(), new ItemCounters(counters));
        }
    }

    /** 清空这种计数，别的不动。 */
    public static void clear(ItemStack stack, Identifier name) {
        set(stack, name, 0, 0L);
    }

    /** 这种计数在这一刻（now）已经记过了没有：同一 tick 里重复的触发（一拳扫到几个目标）只算一次时用。 */
    public static boolean countedAt(ItemStack stack, Identifier name, long now) {
        Counter counter = get(stack, name);
        return counter != null && counter.tick() == now;
    }

    /**
     * 按「每 {@code every} 次一轮」记一次，返回这次是这一轮的第几次（1 ~ every），第 every 次之后从 1 重新数。
     * 同一 tick 里重复调不重复记、返回同一个数；隔了 {@code resetTicks} tick 以上没记就从 1 数起。
     */
    public static int cycle(ItemStack stack, Identifier name, long now, int every, int resetTicks) {
        int next = peekCycle(stack, name, now, every, resetTicks);
        if (!countedAt(stack, name, now)) {
            set(stack, name, next, now);
        }
        return next;
    }

    /** 这一刻再 {@link #cycle} 会数到第几（不记）。 */
    public static int peekCycle(ItemStack stack, Identifier name, long now, int every, int resetTicks) {
        Counter counter = get(stack, name);
        if (counter == null) {
            return 1;
        }
        if (counter.tick() == now) {
            return counter.count();
        }
        boolean restart = counter.count() >= every || now - counter.tick() > resetTicks;
        return restart ? 1 : counter.count() + 1;
    }

    private static @Nullable Counter get(ItemStack stack, Identifier name) {
        ItemCounters all = stack.get(type());
        return all == null ? null : all.counters().get(name);
    }

    private static DataComponentType<ItemCounters> type() {
        return DataComponentRegistry.COUNTERS.get();
    }
}
