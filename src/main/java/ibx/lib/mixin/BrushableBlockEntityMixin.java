package ibx.lib.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ibx.lib.api.BrushApi;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** 刷扫速度：可疑方块自己也有写死的 10 tick 冷却和 40 tick 回退，跟着使用者的属性走，不然刷子刷得再快进度也不变。 */
@Mixin(BrushableBlockEntity.class)
public abstract class BrushableBlockEntityMixin {
    @ModifyExpressionValue(method = "brush", at = @At(value = "CONSTANT", args = "longValue=10"))
    private long ibx_lib$cooldownBySpeed(long original, long gameTime, ServerLevel level, LivingEntity user,
                                         Direction direction, ItemStack brush) {
        return BrushApi.getBlockCooldownTicks(user);
    }

    @ModifyExpressionValue(method = "brush", at = @At(value = "CONSTANT", args = "longValue=40"))
    private long ibx_lib$resetBySpeed(long original, long gameTime, ServerLevel level, LivingEntity user,
                                      Direction direction, ItemStack brush) {
        return BrushApi.getBlockResetTicks(user);
    }
}
