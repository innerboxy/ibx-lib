package ibx.lib.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 改容器界面标题的位置 {@code titleLabelX}、{@code titleLabelY}（protected），从界面左上角算起。 */
@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {
    @Accessor("titleLabelX")
    void ibx_lib$setTitleLabelX(int titleLabelX);

    @Accessor("titleLabelY")
    void ibx_lib$setTitleLabelY(int titleLabelY);
}
