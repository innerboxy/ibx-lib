package ibx.lib.client.spell;

import ibx.lib.client.target.TargetModeSync;
import ibx.lib.config.ClientConfig;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * 选项 → 控制 → 法术操作设置：本模组的施法开关。入口按钮在控制界面「鼠标设置… / 按键绑定…」下面一行
 * （{@code mixin.ControlsScreenMixin}）。
 * <ul>
 *   <li>吟唱法术、引导法术的「切换 / 按住」（{@link SpellCastInput}）；</li>
 *   <li>法术轮盘的「必须点击 / 可以不点击」（{@link SpellWheel}）；</li>
 *   <li>指向目标、地点目标的「开始时锁定 / 生效时选取」（{@link TargetModeSync}，改了马上告诉服务端）。</li>
 * </ul>
 * 值都存在客户端配置里，每次打开界面现读，改了立即写回文件。
 */
public class SpellControlsScreen extends OptionsSubScreen {
    private static final String KEY = "options.ibx_lib.";
    /** 控制界面里入口按钮上的字。 */
    public static final Component BUTTON = Component.translatable(KEY + "spell_controls");
    private static final Component TITLE = Component.translatable(KEY + "spell_controls.title");
    private static final Component TOGGLE = Component.translatable("options.key.toggle");
    private static final Component HOLD = Component.translatable("options.key.hold");
    private static final Component WHEEL_RELEASE = Component.translatable(KEY + "spell_wheel_select.release");
    private static final Component WHEEL_CLICK = Component.translatable(KEY + "spell_wheel_select.click");
    private static final Component TARGET_AT_START = Component.translatable(KEY + "target_mode.start");
    private static final Component TARGET_AT_EFFECT = Component.translatable(KEY + "target_mode.effect");

    public SpellControlsScreen(Screen lastScreen, Options options) {
        super(lastScreen, options, TITLE);
    }

    @Override
    protected void addOptions() {
        this.list.addSmall(
                option("toggle_cast_spell", ClientConfig.TOGGLE_CAST_SPELL, TOGGLE, HOLD),
                option("toggle_channel_spell", ClientConfig.TOGGLE_CHANNEL_SPELL, TOGGLE, HOLD));
        this.list.addSmall(option("spell_wheel_select", ClientConfig.WHEEL_SELECT_ON_RELEASE, WHEEL_RELEASE, WHEEL_CLICK));
        this.list.addSmall(
                option("target_mode_unit", ClientConfig.TARGET_UNIT_LOCK_AT_START, TARGET_AT_START, TARGET_AT_EFFECT, TargetModeSync::send),
                option("target_mode_point", ClientConfig.TARGET_POINT_LOCK_AT_START, TARGET_AT_START, TARGET_AT_EFFECT, TargetModeSync::send));
    }

    /** 两个取值的开关：{@code on} / {@code off} 是 true / false 时按钮上显示的字。 */
    private static OptionInstance<Boolean> option(String name, ModConfigSpec.BooleanValue value, Component on, Component off) {
        return option(name, value, on, off, () -> {
        });
    }

    /** 同上，改了之后再调 {@code onChange}（要告诉服务端的设置用）。 */
    private static OptionInstance<Boolean> option(String name, ModConfigSpec.BooleanValue value, Component on, Component off, Runnable onChange) {
        return new OptionInstance<>(KEY + name, OptionInstance.cachedConstantTooltip(Component.translatable(KEY + name + ".tooltip")),
                (caption, enabled) -> enabled ? on : off, OptionInstance.BOOLEAN_VALUES, ClientConfig.get(value), enabled -> {
                    if (ClientConfig.SPEC.isLoaded()) {
                        value.set(enabled);
                        value.save();
                        onChange.run();
                    }
                });
    }
}
