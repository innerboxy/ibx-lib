package ibx.lib.mixin;

import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ibx.lib.api.BrushApi;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BrushItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * 刷扫速度：原版写死每 10 tick 刷一下（{@code timeElapsed % 10 == 5}），换成按使用者的属性判断。
 * 粒子、音效、推进可疑方块都跟着这一个判断走。
 */
@Mixin(BrushItem.class)
public abstract class BrushItemMixin {
    @Expression("? % 10 == 5")
    @ModifyExpressionValue(method = "onUseTick", at = @At("MIXINEXTRAS:EXPRESSION"))
    private boolean ibx_lib$strokeBySpeed(boolean original, Level level, LivingEntity user, ItemStack stack, int ticksRemaining) {
        int elapsed = ((BrushItem) (Object) this).getUseDuration(stack, user) - ticksRemaining + 1;
        return BrushApi.isStrokeTick(user, elapsed);
    }
}
