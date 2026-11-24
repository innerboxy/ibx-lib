package ibx.lib.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ibx.lib.api.RangedWeaponApi;
import ibx.lib.item.IbxBowItem;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * 让持弓生物（骷髅、流髑、沼骸、幻术师）按武器自己的拉弓时间和蓄力曲线射击。
 *
 * <p>原版 {@code tick()} 里两处写死：松手判定 {@code i >= 20}，力度 {@code BowItem.getPowerForTime(i)}（二次曲线）。
 * 本模组的弓拉弓时间由属性决定、蓄力是线性的，所以只改这两处表达式的值，目标 AI 其余结构原样不动。
 * 只对 {@link RangedWeaponApi#isManagedBow} 认的弓生效，其他弓一律返回原值。</p>
 */
@Mixin(RangedBowAttackGoal.class)
public abstract class RangedBowAttackGoalMixin {
    /** 目标类里是 {@code private final T mob}，泛型 {@code T extends Mob & RangedAttackMob} 擦除后就是 Mob。 */
    @Shadow
    @Final
    private Mob mob;

    /**
     * 把已拉弓 tick 换算到原版的 20 tick 刻度上，这样 {@code i >= 20} 就等于"拉满武器自己的拉弓时间"。
     * 不改常量是因为同方法里还有另外两个字面量 20（视线计时、走位计时），按序号改太脆。
     */
    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "getTicksUsingItem()I"))
    private int ibx_lib$scaleDrawTicks(int ticks) {
        ItemStack weapon = this.mob.getUseItem();
        if (!RangedWeaponApi.isManagedBow(weapon)) {
            return ticks;
        }
        return ticks * BowItem.MAX_DRAW_DURATION / RangedWeaponApi.getFullDrawTicks(this.mob, weapon);
    }

    /**
     * 力度改用线性蓄力百分比，作为 {@code power} 传进 {@code performRangedAttack} 决定箭的伤害（见 {@link ProjectileUtilMixin}）。
     * Ibx 弓走它可重写的 {@link IbxBowItem#getChargePercent}。这里重新读一次真实 tick：上面的换算只改了那个调用点的返回值。
     */
    @ModifyExpressionValue(
            method = "tick",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/BowItem;getPowerForTime(I)F"))
    private float ibx_lib$linearChargePercent(float original) {
        ItemStack weapon = this.mob.getUseItem();
        if (!RangedWeaponApi.isManagedBow(weapon)) {
            return original;
        }
        int ticks = this.mob.getTicksUsingItem();
        return weapon.getItem() instanceof IbxBowItem bow
                ? bow.getChargePercent(ticks, this.mob, weapon)
                : RangedWeaponApi.getChargePercent(ticks, this.mob, weapon);
    }
}
