package ibx.lib.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import ibx.lib.api.BrushApi;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BrushItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** 刷扫速度：第一人称来回刷的摆动原版固定 10 tick 一趟，按使用者的属性加快或放慢，和实际刷的那一下对上。 */
@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
    @WrapOperation(method = "applyBrushTransform", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;cos(D)F"))
    private float ibx_lib$swipeBySpeed(double angle, Operation<Float> original, PoseStack poseStack, float frameInterp,
                                       HumanoidArm arm, Player player) {
        if (!(player.getUseItem().getItem() instanceof BrushItem)) {
            return original.call(angle);
        }
        double strokes = (player.getTicksUsingItem() - 1.0D + frameInterp) / BrushApi.getStrokeTicks(player);
        return original.call(strokes * 2.0D * Math.PI);
    }
}
