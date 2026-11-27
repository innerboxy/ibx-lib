package ibx.lib.compat.geckolib;

import com.geckolib.animatable.GeoItem;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.util.GeckoLibUtil;
import ibx.lib.IbxLib;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 换了 3D 模型的盔甲（{@link ibx.lib.client.GeoArmorSwaps}）用的占位物品，玩家拿不到也用不上。
 *
 * <p>GeckoLib 的盔甲渲染器要一个「既是物品又是 GeoItem」的对象来挂动画状态。原来的盔甲本身是 GeckoLib 盔甲时用它自己；
 * 原版盔甲这类不是 GeoItem 的，就拿这个物品顶上。没有动画。只在装了 GeckoLib 时注册（{@link #register}）。</p>
 */
public class GeoArmorProxyItem extends Item implements GeoItem {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(IbxLib.MODID);

    public static final DeferredItem<GeoArmorProxyItem> PROXY = ITEMS.registerItem("geo_armor_proxy", GeoArmorProxyItem::new);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public GeoArmorProxyItem(Properties properties) {
        super(properties);
    }

    /** MOD 总线：注册占位物品。调用前先过 {@link ibx.lib.compat.GeckoLibCompat#isLoaded()}。 */
    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {}

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
