package ibx.lib.item.general;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 物品在原版物品冷却中能不能右键。lib 用 mixin 把它加到 {@link Item} 上，并用接口注入让所有继承 {@link Item} 的类能直接重写；
 * 没有接口注入时让物品类自己写 {@code implements CooldownUsable}，效果一样。
 *
 * <p>只管右键（对空气、对方块）；冷却的计时、图标上的遮罩和别处查冷却的结果都不变。</p>
 */
public interface CooldownUsable {
    /**
     * 冷却中右键要不要放行，只在这件物品冷却中时才问。默认不放行，同原版。
     *
     * <p>客户端和服务端都会调，两边的结果要一致。返回 {@code true} 后，{@code use}、{@code useOn} 和 NeoForge 的
     * {@code RightClickItem} 事件在冷却中也会执行：右键本身是要冷却的技能时，要在里面自己查
     * {@code player.getCooldowns().isOnCooldown(stack)}。</p>
     *
     * <p>物品带 {@code use_cooldown} 组件时，使用成功后原版会重新加一次冷却，冷却中放行也一样；
     * 不想被重置就别用这个组件，自己调 {@code addCooldown}。</p>
     */
    default boolean canUseOnCooldown(ItemStack stack, Player player, InteractionHand hand) {
        return false;
    }
}
