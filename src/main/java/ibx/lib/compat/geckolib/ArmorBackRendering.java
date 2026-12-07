package ibx.lib.compat.geckolib;

import com.geckolib.cache.GeckoLibResources;
import com.geckolib.cache.model.BakedGeoModel;
import com.google.common.reflect.TypeToken;
import ibx.lib.IbxLib;
import ibx.lib.client.GeoArmorSwaps;
import ibx.lib.client.SkinCapePriority;
import ibx.lib.client.renderer.IbxGeoArmorRenderer;
import ibx.lib.compat.CuriosCompat;
import ibx.lib.compat.curios.client.ElytraCurioRendering;
import ibx.lib.item.IbxGeoArmorItem;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import org.jspecify.annotations.Nullable;

/**
 * 背上同一时刻只画一样：鞘翅、盔甲的背部件（胸甲模型里的 {@link IbxGeoArmorRenderer#BACK_BONE}，披风、翅膀这类）、皮肤披风。
 *
 * <ul>
 *   <li>背上画着鞘翅（饰品栏鞘翅槽里的）：盔甲的背部件不画，皮肤披风也不画（同原版）。</li>
 *   <li>否则盔甲的背部件盖过皮肤披风；玩家选了「皮肤披风优先」（{@link SkinCapePriority}）并且真有披风在显示时反过来。</li>
 * </ul>
 *
 * 盔甲那一侧由渲染器每帧问 {@link #yields}；皮肤披风那一侧由 {@code mixin.geckolib.CapeLayerArmorBackMixin} 看 {@link #SHOWN}。
 * 引用了 GeckoLib 的类，只在装了 GeckoLib 时注册。
 */
public final class ArmorBackRendering {
    private ArmorBackRendering() {}

    /** 这一帧盔甲的背部件画出来了（皮肤披风要让开）。没画就不设。 */
    public static final ContextKey<Boolean> SHOWN = new ContextKey<>(Identifier.fromNamespaceAndPath(IbxLib.MODID, "armor_back_shown"));

    /** MOD 总线。调用前先过 GeckoLibCompat.isLoaded()。 */
    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ArmorBackRendering::onRegisterRenderStateModifiers);
    }

    private static void onRegisterRenderStateModifiers(RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier(new TypeToken<LivingEntityRenderer<LivingEntity, LivingEntityRenderState, ?>>() {}, (entity, state) -> {
            if (state instanceof AvatarRenderState && hasBack(entity.getItemBySlot(EquipmentSlot.CHEST)) && !yields(entity)) {
                state.setRenderData(SHOWN, true);
            }
        });
    }

    /** 这个生物背上这一帧是不是让给了别的东西（鞘翅、皮肤披风），盔甲的背部件不该画。 */
    public static boolean yields(LivingEntity entity) {
        if (CuriosCompat.isLoaded() && ElytraCurioRendering.drawsWings(entity)) {
            return true;
        }
        return entity instanceof Avatar avatar && entity instanceof ClientAvatarEntity client
                && client.getSkin().cape() != null && avatar.isModelPartShown(PlayerModelPart.CAPE)
                && SkinCapePriority.prefersSkinCape(entity);
    }

    /** 穿在胸甲栏的这件物品画出来的模型带不带背部件。 */
    public static boolean hasBack(ItemStack chest) {
        Identifier model = model(chest);
        if (model == null) {
            return false;
        }
        BakedGeoModel baked = GeckoLibResources.getBakedModels().cache().get(model.withPrefix("armor/"));
        return baked != null && baked.getBone(IbxGeoArmorRenderer.BACK_BONE).isPresent();
    }

    /** 这件物品穿在胸甲栏时用的模型 id：换了 3D 模型的按换成的算，否则看它是不是 Ibx 3D 盔甲；都不是返回 null。 */
    private static @Nullable Identifier model(ItemStack chest) {
        GeoArmorSwaps.Swap swap = GeoArmorSwapRendering.of(chest, EquipmentSlot.CHEST);
        if (swap != null) {
            return swap.model();
        }
        return chest.getItem() instanceof IbxGeoArmorItem armor && HumanoidArmorLayer.shouldRender(chest, EquipmentSlot.CHEST)
                ? armor.model() : null;
    }
}
