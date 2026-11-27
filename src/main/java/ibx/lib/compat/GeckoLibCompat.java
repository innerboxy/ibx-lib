package ibx.lib.compat;

import net.neoforged.fml.ModList;

/**
 * GeckoLib（modId {@code geckolib}）联动。本模组对它是<b>非强制依赖</b>。
 *
 * <p><b>凡是会碰到 {@code com.geckolib} 的类，加载前必须先过 {@link #isLoaded()}</b>，否则没装 GeckoLib 时会 NoClassDefFoundError。
 * 3D 盔甲物品 {@link ibx.lib.item.IbxGeoArmorItem}、3D 弹射物这些只给下游模组继承、本模组自己不加载的类不受这条限制；
 * 本模组自己要加载的（给已有盔甲换 3D 模型，见 {@link ibx.lib.client.GeoArmorSwaps}）在 {@code ibx.lib.compat.geckolib}，装了才注册。</p>
 */
public final class GeckoLibCompat {
    public static final String MODID = "geckolib";

    private GeckoLibCompat() {}

    /** GeckoLib 是否已加载。 */
    public static boolean isLoaded() {
        return ModList.get().isLoaded(MODID);
    }
}
