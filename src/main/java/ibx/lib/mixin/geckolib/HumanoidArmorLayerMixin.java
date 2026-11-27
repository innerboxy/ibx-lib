package ibx.lib.mixin.geckolib;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import ibx.lib.compat.geckolib.GeoArmorSwapRendering;
import ibx.lib.compat.geckolib.SwapArmorLayer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 换了 3D 模型的盔甲（{@link ibx.lib.client.GeoArmorSwaps}）：在原版盔甲层「画一个部位」的地方接管。原版盔甲和 GeckoLib 盔甲就在这一处分叉——
 * GeckoLib 在同一次调用前面加了个判断，物品是 GeckoLib 盔甲就由它画、原版那段跳过。它的判断总在我们的包裹外面
 * （和 mixin 的先后无关），所以分两步：整层开始前先让它对换了模型的部位放手，再在「画一个部位」这里画我们的模型。
 * 画法见 {@link GeoArmorSwapRendering}。
 *
 * <p>优先级比默认低：别的模组在同一处包了自己的画法（比如按物品带的外观换样子）时，它们包在外面、先轮到它们。</p>
 */
@Mixin(value = HumanoidArmorLayer.class, priority = 900)
public abstract class HumanoidArmorLayerMixin<S extends HumanoidRenderState, M extends HumanoidModel<S>, A extends HumanoidModel<S>>
        implements SwapArmorLayer {
    @Shadow
    private A getArmorModel(S state, EquipmentSlot slot) {
        throw new AssertionError();
    }

    @SuppressWarnings("unchecked")
    @Override
    public HumanoidModel<?> ibx_lib$armorModel(HumanoidRenderState state, EquipmentSlot slot) {
        return this.getArmorModel((S) state, slot);
    }

    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V",
            at = @At("HEAD"))
    private void ibx_lib$releaseSwappedArmor(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, S state,
                                             float yRot, float xRot, CallbackInfo ci) {
        GeoArmorSwapRendering.releaseFromGeckoLib(state);
    }

    @WrapOperation(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/layers/HumanoidArmorLayer;renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V"))
    private void ibx_lib$renderSwappedArmor(HumanoidArmorLayer<S, M, A> layer, PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
                                            ItemStack itemStack, EquipmentSlot slot, int lightCoords, S state, Operation<Void> original) {
        // 换了模型：我们画，原版那段不走。没换、或者没采集到（不该发生），都照常画
        if (GeoArmorSwapRendering.of(itemStack, slot) == null || !GeoArmorSwapRendering.submit(state, slot, poseStack, submitNodeCollector)) {
            original.call(layer, poseStack, submitNodeCollector, itemStack, slot, lightCoords, state);
        }
    }
}
