package ibx.lib.compat.dummmmmmy.client;

import ibx.lib.IbxLib;
import ibx.lib.compat.dummmmmmy.DummyEquipment;
import ibx.lib.compat.dummmmmmy.DummyEquipmentMenu;
import net.mehvahdjukaar.dummmmmmy.common.TargetDummyEntity;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/**
 * 试验假人装备界面的画面：底图直接用原版背包界面（材质包换了背包的样子这里跟着换），
 * 合成区盖成空白，标题（假人的名字）写在原来「合成」两个字的位置，假人预览放在原来画玩家的框里。
 * 材质包里有 {@link #OWN_LOCATION} 时整张换成它。
 *
 * <p>引用了假人模组的类，只在客户端、装了它时注册（先过 {@code DummmmmmyCompat.isLoaded()}）。</p>
 */
public class DummyEquipmentScreen extends AbstractContainerScreen<DummyEquipmentMenu> {
    private static final Identifier INVENTORY_LOCATION = Identifier.withDefaultNamespace("textures/gui/container/inventory.png");
    /** 专给这个界面画的底图，只由材质包提供，本体里没有。大小、格子位置同原版背包底图，另在 (76, 43) 多一个主手格。 */
    private static final Identifier OWN_LOCATION = Identifier.fromNamespaceAndPath(IbxLib.MODID, "textures/gui/container/dummy_equipment.png");
    /** 原版标题的字色 */
    private static final int LABEL_COLOR = 0xFF404040;
    /** 标题最宽到右边框前 */
    private static final int TITLE_MAX_WIDTH = 74;

    private boolean hasOwnBackground;
    private float xMouse;
    private float yMouse;

    public DummyEquipmentScreen(DummyEquipmentMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.titleLabelX = 97;
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener((RegisterMenuScreensEvent event) ->
                event.register(DummyEquipment.MENU.get(), DummyEquipmentScreen::new));
    }

    @Override
    protected void init() {
        super.init();
        this.hasOwnBackground = this.minecraft.getResourceManager().getResource(OWN_LOCATION).isPresent();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        this.xMouse = mouseX;
        this.yMouse = mouseY;
        super.extractRenderState(graphics, mouseX, mouseY, a);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);
        int xo = this.leftPos;
        int yo = this.topPos;
        if (this.hasOwnBackground) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, OWN_LOCATION, xo, yo, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
        } else {
            graphics.blit(RenderPipelines.GUI_TEXTURED, INVENTORY_LOCATION, xo, yo, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
            // 合成格、箭头、产物格：拿人物框和合成格之间的一个底色像素拉伸盖住
            graphics.blit(RenderPipelines.GUI_TEXTURED, INVENTORY_LOCATION, xo + 96, yo + 16, 88.0F, 20.0F, 77, 39, 1, 1, 256, 256);
            // 主手格：原版背包这里没有格子，把底图里的副手格复制到它正上方
            graphics.blit(RenderPipelines.GUI_TEXTURED, INVENTORY_LOCATION, xo + 76, yo + 43, 76.0F, 61.0F, 18, 18, 256, 256);
        }
        TargetDummyEntity dummy = this.menu.dummy();
        if (dummy != null) {
            // 假人比玩家高，缩一点，在框里和原版背包的人物一样大
            InventoryScreen.extractEntityInInventoryFollowsMouse(
                    graphics, xo + 26, yo + 8, xo + 75, yo + 78, 27, 0.0625F, this.xMouse, this.yMouse, dummy);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int xm, int ym) {
        FormattedCharSequence title = this.font.width(this.title) <= TITLE_MAX_WIDTH
                ? this.title.getVisualOrderText()
                : Language.getInstance().getVisualOrder(FormattedText.composite(
                        this.font.substrByWidth(this.title, TITLE_MAX_WIDTH - this.font.width(CommonComponents.ELLIPSIS)),
                        CommonComponents.ELLIPSIS));
        graphics.text(this.font, title, this.titleLabelX, this.titleLabelY, LABEL_COLOR, false);
    }
}
