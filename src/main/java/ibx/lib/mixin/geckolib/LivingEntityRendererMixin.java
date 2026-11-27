package ibx.lib.mixin.geckolib;

import ibx.lib.compat.geckolib.GeoArmorSwapRendering;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * 换了 3D 模型的盔甲的采集：生物渲染器采集实体状态时，顺带把身上各部位的 3D 模型也采集好（见 {@link GeoArmorSwapRendering#capture}）。
 * 这时才拿得到实体本身，等到盔甲层提交时只剩状态了。
 */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin<T extends LivingEntity, S extends LivingEntityRenderState, M extends EntityModel<? super S>>
        extends EntityRenderer<T, S> {
    @Shadow
    @Final
    protected List<RenderLayer<S, M>> layers;

    private LivingEntityRendererMixin(EntityRendererProvider.Context context) {
        super(context);
    }

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
            at = @At("TAIL"))
    private void ibx_lib$captureSwappedArmor(T entity, S state, float partialTicks, CallbackInfo ci) {
        GeoArmorSwapRendering.capture(this, this.layers, entity, state, partialTicks);
    }
}
