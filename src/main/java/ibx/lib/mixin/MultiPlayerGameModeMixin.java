package ibx.lib.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import ibx.lib.item.general.CooldownUsable;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** 冷却中的右键由物品决定放不放行（{@link CooldownUsable}），客户端：对空气、对方块。 */
@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin {
    /** 对空气：原版的冷却判断在 {@code useItem} 的 lambda 里。 */
    @WrapOperation(method = "lambda$useItem$0", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemCooldowns;isOnCooldown(Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean ibx_lib$allowUseOnCooldown(ItemCooldowns cooldowns, ItemStack stack, Operation<Boolean> original,
                                               @Local(argsOnly = true) Player player, @Local(argsOnly = true) InteractionHand hand) {
        return original.call(cooldowns, stack) && !stack.getItem().canUseOnCooldown(stack, player, hand);
    }

    /** 对方块。 */
    @WrapOperation(method = "performUseItemOn", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemCooldowns;isOnCooldown(Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean ibx_lib$allowUseOnBlockOnCooldown(ItemCooldowns cooldowns, ItemStack stack, Operation<Boolean> original,
                                                      @Local(argsOnly = true) LocalPlayer player, @Local(argsOnly = true) InteractionHand hand) {
        return original.call(cooldowns, stack) && !stack.getItem().canUseOnCooldown(stack, player, hand);
    }
}
