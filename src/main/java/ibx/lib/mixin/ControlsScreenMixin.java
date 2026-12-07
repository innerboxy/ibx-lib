package ibx.lib.mixin;

import ibx.lib.client.spell.SpellControlsScreen;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.gui.screens.options.controls.ControlsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 选项 → 控制：在「鼠标设置… / 按键绑定…」下面加一行「法术操作设置…」，打开 {@link SpellControlsScreen}。 */
@Mixin(ControlsScreen.class)
public abstract class ControlsScreenMixin extends OptionsSubScreen {
    private ControlsScreenMixin(Screen lastScreen, Options options, Component title) {
        super(lastScreen, options, title);
    }

    @Inject(method = "addOptions", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/OptionsList;addSmall(Lnet/minecraft/client/gui/components/AbstractWidget;Lnet/minecraft/client/gui/components/AbstractWidget;)V",
            shift = At.Shift.AFTER))
    private void ibx_lib$addSpellControlsButton(CallbackInfo ci) {
        this.list.addSmall(Button.builder(SpellControlsScreen.BUTTON,
                button -> this.minecraft.setScreen(new SpellControlsScreen(this, this.options))).build(), null);
    }
}
