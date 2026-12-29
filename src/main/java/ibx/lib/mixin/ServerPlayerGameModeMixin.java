package ibx.lib.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import ibx.lib.item.general.CooldownUsable;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** 冷却中的右键由物品决定放不放行（{@link CooldownUsable}），服务端：对空气、对方块。 */
@Mixin(ServerPlayerGameMode.class)
public abstract class ServerPlayerGameModeMixin {
    @WrapOperation(method = {"useItem", "useItemOn"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemCooldowns;isOnCooldown(Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean ibx_lib$allowUseOnCooldown(ItemCooldowns cooldowns, ItemStack stack, Operation<Boolean> original,
                                               @Local(argsOnly = true) ServerPlayer player, @Local(argsOnly = true) InteractionHand hand) {
        return original.call(cooldowns, stack) && !stack.getItem().canUseOnCooldown(stack, player, hand);
    }
}
