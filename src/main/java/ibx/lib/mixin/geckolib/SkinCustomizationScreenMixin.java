package ibx.lib.mixin.geckolib;

import ibx.lib.client.SkinCapePriority;
import ibx.lib.config.ClientConfig;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.gui.screens.options.SkinCustomizationScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 选项 → 皮肤自定义：在原版那几个开关下面加一行「皮肤披风优先」（{@link SkinCapePriority}）。 */
@Mixin(SkinCustomizationScreen.class)
public abstract class SkinCustomizationScreenMixin extends OptionsSubScreen {
    private SkinCustomizationScreenMixin(Screen lastScreen, Options options, Component title) {
        super(lastScreen, options, title);
    }

    @Inject(method = "addOptions", at = @At("TAIL"))
    private void ibx_lib$addSkinCapePriorityButton(CallbackInfo ci) {
        this.list.addSmall(CycleButton.onOffBuilder(ClientConfig.get(ClientConfig.PREFER_SKIN_CAPE))
                .withTooltip(OptionInstance.cachedConstantTooltip(SkinCapePriority.TOOLTIP))
                .create(SkinCapePriority.BUTTON, (button, value) -> SkinCapePriority.set(value)), null);
    }
}
