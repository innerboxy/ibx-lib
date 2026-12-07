package ibx.lib.mixin.geckolib;

import com.mojang.blaze3d.vertex.PoseStack;
import ibx.lib.compat.geckolib.ArmorBackRendering;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 盔甲的背部件（披风、翅膀）画出来时不画皮肤披风，两样叠在一起会互相穿插（见 {@link ArmorBackRendering}）。
 */
@Mixin(CapeLayer.class)
public abstract class CapeLayerArmorBackMixin {
    @Inject(
            method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/AvatarRenderState;FF)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void ibx_lib$hideUnderArmorBack(PoseStack poseStack, SubmitNodeCollector collector, int light, AvatarRenderState state, float yRot, float xRot, CallbackInfo ci) {
        if (state.getRenderData(ArmorBackRendering.SHOWN) != null) {
            ci.cancel();
        }
    }
}
