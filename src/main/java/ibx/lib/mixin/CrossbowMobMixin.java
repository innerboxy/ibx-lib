package ibx.lib.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * 让掠夺者和疣猪兽认可任意模组弩，而不只是标签里登记过的弩。
 *
 * <p>NeoForge 让 {@code canUseNonMeleeWeapon(ItemStack)} 分别查物品标签 {@code neoforge:pillager_usable_crossbows} /
 * {@code neoforge:piglin_usable_crossbows}，没进标签的模组弩会被判为不能用。两者逻辑一致，合并成一个多目标 mixin。</p>
 *
 * <p><b>疣猪兽这里是真正的卡点</b>：它的 Brain AI 经 {@code BehaviorUtils#isWithinAttackRange} 查这个方法，
 * 返回 false 就永远不会开始装填，{@code MeleeAttack} 也靠它决定要不要改打近战。
 * 掠夺者的 {@code RangedCrossbowAttackGoal} 已经是 {@code instanceof CrossbowItem}，这里只为统一判断口径。</p>
 */
@Mixin({Pillager.class, Piglin.class})
public class CrossbowMobMixin {
    @ModifyReturnValue(method = "canUseNonMeleeWeapon", at = @At("RETURN"))
    private boolean ibx_lib$allowModdedCrossbows(boolean original, ItemStack item) {
        return original || item.getItem() instanceof CrossbowItem;
    }
}
