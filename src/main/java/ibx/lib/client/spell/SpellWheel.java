package ibx.lib.client.spell;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import ibx.lib.IbxLib;
import ibx.lib.config.ClientConfig;
import ibx.lib.network.SelectSpellPayload;
import ibx.lib.registry.AttachmentRegistry;
import ibx.lib.registry.SoundRegistry;
import ibx.lib.spell.CastResult;
import ibx.lib.spell.PlayerSpells;
import ibx.lib.spell.SelectedSpell;
import ibx.lib.spell.Spell;
import ibx.lib.spell.SpellEntry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.jspecify.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * 法术轮盘：<b>按住</b>轮盘键（默认 R，可改）弹出，法术就是 {@link PlayerSpells#getSpells} 的结果；
 * <b>鼠标左键点</b>一个选中（发 {@link SelectSpellPayload}），松开轮盘键关上。只选不放，放法术是右键施法物品。
 * 选项 → 控制 → 法术操作设置 里设成「可以不点击」（默认）时，松开轮盘键也会选中鼠标指着的那个，左键点选照常有效。
 * 圆心附近一小块不算指着任何法术（框停在当前选中上），指着那里松开、点击都不改。
 *
 * <ul>
 *   <li>不开界面：放出鼠标指针、视角停住，WASD 照常走。打开期间鼠标按键和滚轮都被吃掉，不会误攻击、误切快捷栏；
 *       轮盘键自己绑在鼠标键上时放行。</li>
 *   <li>样子是一本翻开的法典，见 {@link WheelBook}；打开时鼠标放到法阵的圆心，往哪边推就选哪边。
 *       指着的法术画选中框；没指着任何法术时框在当前选中的上面。</li>
 *   <li>右页的说明太长时用滚轮翻页，换看别的法术回到第一页。</li>
 * </ul>
 */
public final class SpellWheel {
    private SpellWheel() {}

    public static final KeyMapping.Category CATEGORY =
            new KeyMapping.Category(Identifier.fromNamespaceAndPath(IbxLib.MODID, "spells"));
    public static final KeyMapping KEY = new KeyMapping("key." + IbxLib.MODID + ".spell_wheel",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY);

    private static final Identifier LAYER = Identifier.fromNamespaceAndPath(IbxLib.MODID, "spell_wheel");

    private static boolean open;
    private static List<SpellEntry> spells = List.of();
    /** 右页的说明翻到第几页（从 0 数）、一共几页，和它说的是哪个法术。 */
    private static int textPage;
    private static int textPages = 1;
    private static @Nullable Spell described;
    /** 上一帧鼠标指着第几个法术，-1 为没指着。点击、松开轮盘键选中时用它。 */
    private static int hovered = -1;

    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        event.register(KEY);
    }

    public static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(LAYER, SpellWheel::render);
    }

    // ---------------------------------------------------------------- 开关

    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (!open) {
            if (KEY.consumeClick() && mc.screen == null && player != null && !player.isSpectator()) {
                tryOpen(mc, player);
            }
            return;
        }
        while (KEY.consumeClick()) {
            // 按住期间的重复按下不算新的打开
        }
        if (player == null || player.isSpectator() || mc.screen != null) {
            close(mc, false);
            return;
        }
        if (!KEY.isDown()) {
            if (ClientConfig.get(ClientConfig.WHEEL_SELECT_ON_RELEASE)) {
                select(mc, false);
            }
            close(mc, true);
            return;
        }
        spells = PlayerSpells.getSpells(player);
        if (spells.isEmpty()) {
            close(mc, true);
            return;
        }
        // 切出窗口再切回来时原版会把鼠标抓回去
        if (mc.mouseHandler.isMouseGrabbed()) {
            freeMouse(mc);
        }
    }

    private static void tryOpen(Minecraft mc, Player player) {
        spells = PlayerSpells.getSpells(player);
        if (spells.isEmpty()) {
            player.sendOverlayMessage(Component.translatable(CastResult.NO_SPELL.messageKey()));
            return;
        }
        open = true;
        hovered = -1;
        described = null;
        freeMouse(mc);
    }

    /** 放出鼠标指针，放到法阵的圆心上（原版放在屏幕正中，书往上让开 HUD 后两处不重合）。 */
    private static void freeMouse(Minecraft mc) {
        mc.mouseHandler.releaseMouse();
        Window window = mc.getWindow();
        WheelBook book = new WheelBook(window.getGuiScaledWidth(), window.getGuiScaledHeight(), spells);
        InputConstants.grabOrReleaseMouse(window, GLFW.GLFW_CURSOR_NORMAL,
                book.centerX * window.getScreenWidth() / window.getGuiScaledWidth(),
                book.centerY * window.getScreenHeight() / window.getGuiScaledHeight());
    }

    /** @param grab 把鼠标抓回去（回到正常视角操作）；因为打开了别的界面而关时不抓，交给那个界面。 */
    private static void close(Minecraft mc, boolean grab) {
        open = false;
        hovered = -1;
        spells = List.of();
        if (grab && mc.screen == null) {
            mc.mouseHandler.grabMouse();
        }
        play(mc, SoundRegistry.SPELL_WHEEL_CLOSE);
    }

    // ---------------------------------------------------------------- 输入

    /**
     * 打开期间吃掉鼠标<b>按下</b>（左键点选），松开照常放行：打开前就按着的攻击 / 使用键要能松掉，
     * 否则关上轮盘后会一直攻击。轮盘键自己绑在鼠标键上时也放行。
     */
    public static void onMouseButton(InputEvent.MouseButton.Pre event) {
        if (!open || event.getAction() != GLFW.GLFW_PRESS) {
            return;
        }
        InputConstants.Key key = KEY.getKey();
        if (key.getType() == InputConstants.Type.MOUSE && key.getValue() == event.getButton()) {
            return;
        }
        event.setCanceled(true);
        if (event.getButton() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            select(Minecraft.getInstance(), true);
        }
    }

    /** 打开期间吃掉滚轮，拿来翻右页的说明：往下滚是下一页，翻到头就停。 */
    public static void onMouseScroll(InputEvent.MouseScrollingEvent event) {
        if (!open) {
            return;
        }
        event.setCanceled(true);
        int next = Mth.clamp(textPage - (int) Math.signum(event.getScrollDeltaY()), 0, textPages - 1);
        if (next != textPage) {
            textPage = next;
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
        }
    }

    /**
     * 选中鼠标指着的那个法术。
     *
     * @param click 左键点的：点了就响选中音效（点已经选着的也响）；松开轮盘键选中的只在真的换了法术时响
     */
    private static void select(Minecraft mc, boolean click) {
        Player player = mc.player;
        if (player == null || hovered < 0 || hovered >= spells.size()) {
            return;
        }
        Identifier id = spells.get(hovered).value().id();
        if (id == null) {
            return;
        }
        boolean changed = !id.equals(PlayerSpells.getSelectedId(player));
        if (changed) {
            // 本地先改，HUD 立刻换图标；服务端校验不过会把它的值重发回来
            player.setData(AttachmentRegistry.SELECTED_SPELL, new SelectedSpell(id));
            ClientPacketDistributor.sendToServer(new SelectSpellPayload(id));
        }
        if (click || changed) {
            play(mc, SoundRegistry.SPELL_WHEEL_SELECT);
        }
    }

    // ---------------------------------------------------------------- 绘制

    private static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        List<SpellEntry> spells = SpellWheel.spells;
        if (!open || player == null || spells.isEmpty()) {
            return;
        }
        WheelBook book = new WheelBook(graphics.guiWidth(), graphics.guiHeight(), spells);
        Window window = mc.getWindow();
        hovered = book.indexAt(mc.mouseHandler.getScaledXPos(window), mc.mouseHandler.getScaledYPos(window));
        SpellEntry selected = PlayerSpells.resolveSelected(player, spells);
        SpellEntry shown = hovered >= 0 ? spells.get(hovered) : selected;
        Spell spell = shown == null ? null : shown.value();
        if (spell != described) {
            described = spell;
            textPage = 0;
        }
        textPages = book.draw(graphics, mc.font, player, hovered >= 0 ? hovered : spells.indexOf(selected), spell, textPage);
        textPage = Math.min(textPage, textPages - 1);
    }

    private static void play(Minecraft mc, Holder<SoundEvent> sound) {
        mc.getSoundManager().play(SimpleSoundInstance.forUI(sound, 1.0F));
    }
}
