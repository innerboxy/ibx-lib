package ibx.lib.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import ibx.lib.api.BrushApi;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.UseCycle;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BrushItem;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** 刷扫速度：刷子模型的刷毛按 {@code minecraft:use_cycle} 轮换，跟着使用者的属性加快或放慢。只管刷子，别的物品照旧。 */
@Mixin(UseCycle.class)
public abstract class UseCycleMixin {
    @Shadow
    @Final
    private float period;

    @ModifyReturnValue(method = "get", at = @At("RETURN"))
    private float ibx_lib$brushBySpeed(float original, ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        LivingEntity entity = owner == null ? null : owner.asLivingEntity();
        if (entity == null || !(stack.getItem() instanceof BrushItem) || entity.getUseItem() != stack) {
            return original;
        }
        // 原版是剩余 tick 倒着数，这里用已用 tick 取反，速度为 1 时结果相同
        return Mth.positiveModulo((float) (-entity.getTicksUsingItem() * BrushApi.getBrushSpeed(entity)), this.period);
    }
}
