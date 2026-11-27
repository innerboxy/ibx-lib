package ibx.lib.client;

import ibx.lib.IbxLib;
import ibx.lib.compat.GeckoLibCompat;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 给已有的盔甲物品（原版的、别的模组的）换一套 GeckoLib 3D 模型：穿在身上时不再画原来的样子，改画登记的模型。
 * 物品本身不变，护甲值、图标、名字、耐久都照旧，换的只是穿上的样子。玩家、僵尸、盔甲架等所有人形生物身上都换。
 *
 * <p>两种登记方式：</p>
 * <ul>
 *   <li>按物品（{@link #register}）：这种物品的每一件都换。</li>
 *   <li>按物品堆（{@link #registerResolver}）：由一个判断看这一件要不要换、换成什么（比如物品上带了某个外观组件才换）。
 *       判断优先：先按登记顺序问每个判断，第一个表态的为准；都不表态再查按物品登记的。</li>
 * </ul>
 *
 * <ul>
 *   <li>模型的规矩同 {@link ibx.lib.item.IbxGeoArmorItem}：模型 id {@code <命名空间>:<名字>} 对应
 *       {@code geckolib/models/armor/<名字>.geo.json} 和 {@code textures/armor/<名字>.png}，骨骼名 armorHead、armorBody……
 *       一套的几件登记同一个模型，每件只画自己部位的骨骼。第一人称、会摆的披风也照它（画的是同一个渲染器）。</li>
 *   <li>原来的样子里染色、盔甲纹饰、附魔光效这些都不画了：染过色的皮甲也是模型贴图的颜色。</li>
 *   <li>原来就是 GeckoLib 盔甲的也能换，以登记的为准。</li>
 *   <li>模型文件找不到（id 写错、资源没带上）时照原样画，日志里提醒一次。</li>
 * </ul>
 *
 * <p>只在客户端用，在 {@code FMLClientSetupEvent} 之类的客户端初始化时登记。要装 GeckoLib：没装时登记会被忽略（日志里提醒一次），
 * 用到它的模组自己要把 GeckoLib 设成必需。实际的画法在 {@code ibx.lib.compat.geckolib.GeoArmorSwapRendering}。</p>
 */
public final class GeoArmorSwaps {
    private GeoArmorSwaps() {}

    /**
     * 一件盔甲换成的模型。
     *
     * @param model 模型 id
     * @param glow  有没有自发光贴图（{@code _glowmask}）
     */
    public record Swap(Identifier model, boolean glow) {}

    /**
     * 按物品堆的判断：这一件穿上时换成什么。
     */
    @FunctionalInterface
    public interface Resolver {
        /**
         * @param stack 穿着的那件物品，不会是空的
         * @return 换成的模型；{@link #KEEP_ORIGINAL} 表示明确不换、照原样画（按物品登记的也不用）；null 表示不表态，交给后面的判断和按物品登记的
         */
        @Nullable Swap resolve(ItemStack stack);
    }

    /** 判断返回它表示「这一件明确不换」。按引用认，别自己 new 一个同样的值。 */
    public static final Swap KEEP_ORIGINAL = new Swap(Identifier.fromNamespaceAndPath(IbxLib.MODID, "keep_original"), false);

    private static final Map<Item, Swap> SWAPS = new ConcurrentHashMap<>();
    private static final List<Resolver> RESOLVERS = new CopyOnWriteArrayList<>();
    private static boolean warnedMissingGeckoLib;

    /** 这几件盔甲穿上时改画这个模型，没有自发光贴图。 */
    public static void register(Identifier model, Item... items) {
        register(model, false, items);
    }

    /**
     * 这几件盔甲穿上时改画这个模型。同一件登记了几次以最后一次为准。
     *
     * @param model 模型 id，见类说明
     * @param glow  有没有自发光贴图；没有这张图却传 true 会画出缺失贴图
     * @param items 一套里的几件（头盔、胸甲、护腿、靴子），传几件换几件
     */
    public static void register(Identifier model, boolean glow, Item... items) {
        if (missingGeckoLib(model.toString())) {
            return;
        }
        Swap swap = new Swap(model, glow);
        for (Item item : items) {
            SWAPS.put(item, swap);
        }
    }

    /**
     * 登记一个按物品堆的判断。每次画盔甲时都会问，判断要快（读一下物品上的组件这种）。
     * 几个判断按登记顺序问，第一个返回非 null 的为准。
     */
    public static void registerResolver(Resolver resolver) {
        if (missingGeckoLib("resolver " + resolver)) {
            return;
        }
        RESOLVERS.add(resolver);
    }

    /** 按物品登记的模型；没登记返回 null。不管按物品堆的判断。 */
    public static @Nullable Swap get(Item item) {
        return SWAPS.get(item);
    }

    /** 这一件穿上时换成的模型：先问按物品堆的判断，都不表态再查按物品登记的；不换返回 null。不检查模型文件在不在。 */
    public static @Nullable Swap resolve(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        for (Resolver resolver : RESOLVERS) {
            Swap swap = resolver.resolve(stack);
            if (swap != null) {
                return swap == KEEP_ORIGINAL ? null : swap;
            }
        }
        return SWAPS.get(stack.getItem());
    }

    private static boolean missingGeckoLib(String what) {
        if (GeckoLibCompat.isLoaded()) {
            return false;
        }
        if (!warnedMissingGeckoLib) {
            warnedMissingGeckoLib = true;
            IbxLib.LOGGER.warn("GeoArmorSwaps needs GeckoLib, which is not installed; {} is ignored", what);
        }
        return true;
    }
}
