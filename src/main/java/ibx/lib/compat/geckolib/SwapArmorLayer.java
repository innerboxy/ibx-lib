package ibx.lib.compat.geckolib;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;

/**
 * 原版盔甲层（{@code HumanoidArmorLayer}）被 mixin 加上的接口：把它私有的「这个部位用哪个盔甲模型」露出来，
 * 换上的 3D 模型要拿这个模型的姿势去摆自己的骨骼（见 {@link GeoArmorSwapRendering#capture}）。
 */
public interface SwapArmorLayer {
    /** 这份渲染状态、这个部位用的原版盔甲模型（成年 / 幼年各一套）。 */
    HumanoidModel<?> ibx_lib$armorModel(HumanoidRenderState state, EquipmentSlot slot);
}
