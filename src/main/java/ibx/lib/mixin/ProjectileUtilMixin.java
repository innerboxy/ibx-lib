package ibx.lib.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import ibx.lib.api.RangedWeaponApi;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * 让生物用本模组的弓射出的箭也带上伤害快照，伤害口径和玩家一致。
 *
 * <p>生物射箭不走物品的发射流程：{@code AbstractSkeleton#performRangedAttack} 和 {@code Illusioner#performRangedAttack}
 * 都自己造箭，只经过 {@code ProjectileUtil.getMobArrow}。在这个汇合点补写快照，两种生物一并覆盖，别的模组调它也照顾到。
 * 快照会盖掉原版按难度浮动的箭伤，射中玩家时的难度缩放由 {@code DamageHandler} 补回。</p>
 *
 * <p>{@code power} 对弓 AI 而言是蓄力百分比（已由 {@link RangedBowAttackGoalMixin} 换成线性值）。
 * 只认 {@link RangedWeaponApi#isManagedBow} 认的武器，其余一律不碰。</p>
 */
@Mixin(ProjectileUtil.class)
public class ProjectileUtilMixin {
    @ModifyReturnValue(method = "getMobArrow", at = @At("RETURN"))
    private static AbstractArrow ibx_lib$applyAmmoRangedDamage(
            AbstractArrow arrow, LivingEntity shooter, ItemStack ammo, float power, @Nullable ItemStack weapon) {
        if (weapon == null) {
            return arrow;
        }
        float damage;
        if (RangedWeaponApi.isManagedBow(weapon)) {
            damage = RangedWeaponApi.getRangedDamage(shooter, weapon) * Mth.clamp(power, 0.0F, 1.0F);
        } else if (RangedWeaponApi.isManagedCrossbow(weapon)) {
            // 生物用弩不经过这里（走物品的发射流程），仅为其他模组直接调用本方法时兜底。
            damage = RangedWeaponApi.getRangedDamage(shooter, weapon);
        } else {
            return arrow;
        }
        RangedWeaponApi.setAmmoRangedDamage(arrow, damage);
        return arrow;
    }
}
