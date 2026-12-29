package ibx.lib.mixin;

import ibx.lib.item.general.CooldownUsable;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;

/** 给 {@link Item} 加 {@code canUseOnCooldown}，用接口的默认实现，见 {@link CooldownUsable}。 */
@Mixin(Item.class)
public abstract class ItemMixin implements CooldownUsable {
}
