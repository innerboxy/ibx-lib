package ibx.lib.client.spell;

import ibx.lib.IbxLib;
import ibx.lib.api.ManaApi;
import ibx.lib.client.UiPalette;
import ibx.lib.spell.CastResult;
import ibx.lib.spell.CastType;
import ibx.lib.spell.Spell;
import ibx.lib.spell.SpellCasting;
import ibx.lib.spell.SpellCooldowns;
import ibx.lib.spell.SpellEntry;
import ibx.lib.summon.SummonSpell;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 法术轮盘的样子：一本翻开的法典。法阵跨在两页中间，法术绕着它排一圈，第一个在正上方、顺时针；
 * 左页写正在看的那个法术的名字、耗蓝、冷却、读条，右页写描述和 {@link Spell#getTooltip}。
 *
 * <ul>
 *   <li>法术全排在一圈里、不分页，多了就缩小，都在最外面的圆框以内，排法见 {@link SpellRing}；</li>
 *   <li>右页文字排不下时分页，右下角写页码；</li>
 *   <li>整本书画在法阵圆心为原点的坐标里（GUI 像素）；窗口太窄放不下时整本缩小。</li>
 * </ul>
 *
 * <p>书、边框、翻页箭头都是贴图（{@code textures/gui/sprites/spell_book/}），材质包可以换。</p>
 */
final class WheelBook {
    private static final int PAGE_HEIGHT = 164;
    private static final int HALF_WIDTH = 183;          // 圆心到书的贴图最外边
    private static final int HUD_HEIGHT = 64;           // 书页下沿到屏幕底：给蓝条、吟唱条和它们下面的几行让位
    private static final int TOP_MARGIN = 8;

    private static final int REACH_MIN = 28;            // 指向判定：离圆心这么近不算指着；要大过书往上让开的距离，刚打开那一帧鼠标还在屏幕正中
    private static final int REACH_MAX = 86;

    private static final int COLUMN = 82;               // 左右两栏文字的宽
    private static final int LEFT = -164;               // 左栏的左边
    private static final int RIGHT = 82;                // 右栏的左边
    private static final int TEXT_HEIGHT = 146;         // 右页文字不超过这么高就一页放完，竖直居中
    private static final int TEXT_TOP = -71;            // 分页时从这里往下写，一页 PAGE_LINES 行，给页码留出右下角
    private static final int PAGE_LINES = 12;
    private static final int PAGE_NUMBER_X = 148;       // 页码的中线、上沿
    private static final int PAGE_NUMBER_Y = 58;
    private static final int LINE = 10;
    private static final int DETAIL_GAP = 4;            // 描述和数值行之间
    private static final int ROW = 13;
    private static final int ROW_INSET = 6;
    private static final float SMALL_TEXT = 0.75F;
    private static final float FADED = 0.3F;            // 翻到头那一边的箭头

    private static final String KEY = "gui." + IbxLib.MODID + ".spell_book.";
    private static final DecimalFormat SECONDS = new DecimalFormat("0.#");

    private static final Identifier BOOK = id("book");
    private static final Map<Integer, Identifier> CIRCLES = Arrays.stream(SpellRing.CIRCLES).boxed()
            .collect(Collectors.toUnmodifiableMap(radius -> radius, radius -> id("circle_" + radius)));
    private static final Identifier FRAME = id("frame");
    private static final Identifier FRAME_SELECTED = id("frame_selected");
    private static final Identifier ICON_FRAME = id("icon_frame");
    private static final Identifier DIVIDER = id("divider");
    private static final Identifier PAGE_UP = id("page_up");
    private static final Identifier PAGE_DOWN = id("page_down");

    /** 法阵圆心在屏幕上的位置，和整本书的缩放。 */
    final float centerX;
    final float centerY;
    final float scale;
    private final List<SpellEntry> spells;

    WheelBook(int guiWidth, int guiHeight, List<SpellEntry> spells) {
        this.spells = spells;
        this.scale = Math.min(1.0F, guiWidth / (2.0F * HALF_WIDTH));
        // 屏幕高就放正中，矮就往上让开底下的 HUD
        int top = Math.max(TOP_MARGIN, Math.min((guiHeight - PAGE_HEIGHT) / 2, guiHeight - HUD_HEIGHT - PAGE_HEIGHT));
        this.centerX = guiWidth / 2;
        this.centerY = top + PAGE_HEIGHT / 2;
    }

    /** 鼠标（屏幕 GUI 坐标）指着第几个法术；指着圆心附近或圈外面为 -1。按方向分，不用正好指在图标上。 */
    int indexAt(double mouseX, double mouseY) {
        double dx = (mouseX - this.centerX) / this.scale;
        double dy = (mouseY - this.centerY) / this.scale;
        double distance = Math.sqrt(dx * dx + dy * dy);
        int count = this.spells.size();
        if (count == 0 || distance < REACH_MIN || distance > REACH_MAX) {
            return -1;
        }
        double turn = Math.atan2(dx, -dy) / (2 * Math.PI) + 0.5 / count;
        return (int) ((turn - Math.floor(turn)) * count) % count;
    }

    /**
     * @param framed   画选中框的法术序号，-1 为不画
     * @param shown    两边写哪个法术，null 为不写
     * @param textPage 右页文字翻到第几页，从 0 数；超过就停在最后一页
     * @return 右页文字一共几页
     */
    int draw(GuiGraphicsExtractor graphics, Font font, Player player, int framed, @Nullable Spell shown, int textPage) {
        Matrix3x2fStack pose = graphics.pose();
        pose.pushMatrix();
        pose.translate(this.centerX, this.centerY);
        pose.scale(this.scale, this.scale);
        sprite(graphics, BOOK, -181, -89, 364, 188);
        SpellRing ring = SpellRing.of(this.spells.size());
        int circle = ring.circle + 1;                   // 贴图四边各多一像素
        sprite(graphics, CIRCLES.get(ring.circle), -circle, -circle, 2 * circle, 2 * circle);
        for (int i = 0; i < this.spells.size(); i++) {
            if (i != framed) {
                this.drawSpell(graphics, font, player, ring, i, false);
            }
        }
        // 选中的最后画，光晕盖在旁边的上面
        if (framed >= 0 && framed < this.spells.size()) {
            this.drawSpell(graphics, font, player, ring, framed, true);
        }
        int textPages = 1;
        if (shown != null) {
            drawLeftPage(graphics, font, player, shown);
            textPages = drawRightPage(graphics, font, player, shown, textPage);
        }
        pose.popMatrix();
        return textPages;
    }

    private void drawSpell(GuiGraphicsExtractor graphics, Font font, Player player, SpellRing ring, int index, boolean framed) {
        Spell spell = this.spells.get(index).value();
        Matrix3x2fStack pose = graphics.pose();
        pose.pushMatrix();
        pose.translate(ring.x[index], ring.y[index]);
        pose.scale(ring.scale, ring.scale);
        if (framed) {
            sprite(graphics, FRAME_SELECTED, -15, -15, 30, 30);
        } else {
            sprite(graphics, FRAME, -12, -12, 24, 24);
        }
        SpellIcons.draw(graphics, player, spell, -8, -8, ManaApi.canAfford(player, spell.manaCost()));
        int remaining = SpellCooldowns.getRemaining(player, spell);
        if (remaining > 0) {
            String seconds = String.valueOf(Mth.positiveCeilDiv(remaining, 20));
            outlined(graphics, font, seconds, -8 + (SpellIcons.SIZE + 1 - font.width(seconds)) / 2, -4);
        }
        pose.popMatrix();
    }

    // ---------------------------------------------------------------- 左页：图标、名字、耗蓝 / 冷却 / 读条、放不出来的原因

    private static void drawLeftPage(GuiGraphicsExtractor graphics, Font font, Player player, Spell spell) {
        sprite(graphics, ICON_FRAME, LEFT + 22, -69, 38, 38);
        graphics.blit(RenderPipelines.GUI_TEXTURED, SpellIcons.texture(spell), LEFT + 25, -66, 0, 0, 32, 32,
                SpellIcons.SIZE, SpellIcons.SIZE, SpellIcons.SIZE, SpellIcons.SIZE);
        drawTitle(graphics, font, spell.getName());
        sprite(graphics, DIVIDER, LEFT, -8, COLUMN, 7);

        int y = 5;
        float cost = ManaApi.getActualCost(player, spell.manaCost());
        if (cost > 0.0F) {
            String value = SECONDS.format(cost);
            row(graphics, font, y, "mana", spell.castType() == CastType.CHANNEL
                    ? Component.translatable(KEY + "per_use", value) : Component.literal(value), UiPalette.BOOK_MANA);
            y += ROW;
        }
        int cooldown = SpellCasting.getCooldownTicks(player, spell);
        if (cooldown > 0) {
            row(graphics, font, y, "cooldown", seconds("seconds", cooldown), UiPalette.BOOK_TEXT);
            y += ROW;
        }
        switch (spell.castType()) {
            case INSTANT -> row(graphics, font, y, "use", Component.translatable(KEY + "instant"), UiPalette.BOOK_TEXT);
            case CAST -> row(graphics, font, y, "cast", seconds("seconds", SpellCasting.getCastTicks(player, spell)), UiPalette.BOOK_TEXT);
            case CHARGE -> row(graphics, font, y, "charge", seconds("seconds", SpellCasting.getCastTicks(player, spell)), UiPalette.BOOK_TEXT);
            case CHANNEL -> row(graphics, font, y, "channel", seconds("every", spell.tickInterval()), UiPalette.BOOK_TEXT);
        }
        Component status = status(player, spell);
        if (status != null) {
            drawStatus(graphics, font, status, y + ROW + 2);
        }
    }

    /** 名字：放得下用两倍大的字，放不下用普通大小的粗体，再不行折成两行。 */
    private static void drawTitle(GuiGraphicsExtractor graphics, Font font, Component name) {
        int middle = LEFT + COLUMN / 2;
        int width = font.width(name);
        if (width * 2 <= COLUMN) {
            Matrix3x2fStack pose = graphics.pose();
            pose.pushMatrix();
            pose.translate(middle - width, -27);
            pose.scale(2.0F, 2.0F);
            graphics.text(font, name, 0, 0, UiPalette.BOOK_TITLE, false);
            pose.popMatrix();
            return;
        }
        List<FormattedCharSequence> lines = font.split(name.copy().withStyle(ChatFormatting.BOLD), COLUMN);
        int count = Math.min(2, lines.size());
        for (int i = 0; i < count; i++) {
            FormattedCharSequence line = lines.get(i);
            graphics.text(font, line, middle - font.width(line) / 2, -18 - count * LINE / 2 + i * LINE, UiPalette.BOOK_TITLE, false);
        }
    }

    private static Component seconds(String key, int ticks) {
        return Component.translatable(KEY + key, SECONDS.format(ticks / 20.0));
    }

    /** 一行「标签 …… 数值」；两样挤在一起时缩小字号。 */
    private static void row(GuiGraphicsExtractor graphics, Font font, int y, String label, Component value, int color) {
        Component name = Component.translatable(KEY + label);
        int width = COLUMN - 2 * ROW_INSET;
        float scale = font.width(name) + 4 + font.width(value) <= width ? 1.0F : SMALL_TEXT;
        Matrix3x2fStack pose = graphics.pose();
        pose.pushMatrix();
        pose.translate(LEFT + ROW_INSET, y);
        pose.scale(scale, scale);
        graphics.text(font, name, 0, 0, UiPalette.BOOK_MUTED, false);
        graphics.text(font, value, Math.round(width / scale) - font.width(value), 0, color, false);
        pose.popMatrix();
    }

    /** 红字，两行放不下时缩小字号。 */
    private static void drawStatus(GuiGraphicsExtractor graphics, Font font, Component status, int y) {
        List<FormattedCharSequence> lines = font.split(status, COLUMN);
        float scale = 1.0F;
        if (lines.size() > 2) {
            scale = SMALL_TEXT;
            lines = font.split(status, (int) (COLUMN / scale));
        }
        Matrix3x2fStack pose = graphics.pose();
        pose.pushMatrix();
        pose.translate(LEFT, y);
        pose.scale(scale, scale);
        for (int i = 0; i < lines.size(); i++) {
            graphics.text(font, onPaper(lines.get(i)), 0, i * LINE, UiPalette.BOOK_NEGATIVE, false);
        }
        pose.popMatrix();
    }

    /** 现在放不出来的原因：召唤物名额不够、冷却中、法力不足；放得出来为 null。 */
    private static @Nullable Component status(Player player, Spell spell) {
        if (spell instanceof SummonSpell summon && !summon.fits(player)) {
            return summon.overCapacityMessage(player);
        }
        int remaining = SpellCooldowns.getRemaining(player, spell);
        if (remaining > 0) {
            return Component.translatable(CastResult.ON_COOLDOWN.messageKey(), SECONDS.format(remaining / 20.0));
        }
        return ManaApi.canAfford(player, spell.manaCost()) ? null : Component.translatable(CastResult.NOT_ENOUGH_MANA.messageKey());
    }

    // ---------------------------------------------------------------- 右页：描述、数值行

    /** @return 一共几页 */
    private static int drawRightPage(GuiGraphicsExtractor graphics, Font font, Player player, Spell spell, int page) {
        List<TextLine> lines = new ArrayList<>();
        addLines(lines, font, spell.getDescription(), UiPalette.BOOK_TEXT);
        int body = lines.size();
        for (Component detail : spell.getTooltip(player)) {
            addLines(lines, font, detail, UiPalette.BOOK_VALUE);
        }
        if (spell instanceof SummonSpell summon) {
            addLines(lines, font, Component.translatable(KEY + "summon", summon.summonCount(), summon.summonCost()), UiPalette.BOOK_VALUE);
        }

        int height = lines.size() * LINE + (lines.size() > body ? DETAIL_GAP : 0);
        if (height <= TEXT_HEIGHT) {
            drawLines(graphics, font, lines, 0, lines.size(), body, -height / 2);
            return 1;
        }
        List<Integer> starts = pageStarts(lines);
        int pages = starts.size();
        int current = Mth.clamp(page, 0, pages - 1);
        int to = current + 1 < pages ? starts.get(current + 1) : lines.size();
        drawLines(graphics, font, lines, starts.get(current), to, body, TEXT_TOP);
        drawPageNumber(graphics, font, current, pages);
        return pages;
    }

    /** @param paragraph 这一行是一条说明的第一行时，那条一共几行；不是第一行为 0 */
    private record TextLine(FormattedCharSequence text, int color, int paragraph) {}

    private static void addLines(List<TextLine> lines, Font font, Component text, int color) {
        List<FormattedCharSequence> split = font.split(text, COLUMN);
        for (int i = 0; i < split.size(); i++) {
            lines.add(new TextLine(onPaper(split.get(i)), color, i == 0 ? split.size() : 0));
        }
    }

    /** 每页从第几行开始。一条说明这页剩下的地方放不完就整条挪到下一页；自己就比一页长的只好拆开。 */
    private static List<Integer> pageStarts(List<TextLine> lines) {
        List<Integer> starts = new ArrayList<>();
        int used = PAGE_LINES;
        for (int i = 0; i < lines.size(); i++) {
            int paragraph = lines.get(i).paragraph;
            if (used == PAGE_LINES || paragraph <= PAGE_LINES && used + paragraph > PAGE_LINES) {
                starts.add(i);
                used = 0;
            }
            used++;
        }
        return starts;
    }

    /** 从上往下写第 {@code from}（含）到 {@code to}（不含）行；描述（前 {@code body} 行）和后面的数值行之间隔一点。 */
    private static void drawLines(GuiGraphicsExtractor graphics, Font font, List<TextLine> lines, int from, int to, int body, int top) {
        int y = top;
        for (int i = from; i < to; i++) {
            if (i == body && i > from) {
                y += DETAIL_GAP;
            }
            graphics.text(font, lines.get(i).text, RIGHT, y, lines.get(i).color, false);
            y += LINE;
        }
    }

    /** 右下角的页码，上下各一个箭头表示滚轮还能往哪边翻；翻到头的那边变淡。 */
    private static void drawPageNumber(GuiGraphicsExtractor graphics, Font font, int page, int pages) {
        String number = (page + 1) + "/" + pages;
        graphics.text(font, number, PAGE_NUMBER_X - font.width(number) / 2, PAGE_NUMBER_Y, UiPalette.BOOK_MUTED, false);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, PAGE_UP, PAGE_NUMBER_X - 4, PAGE_NUMBER_Y - 6, 7, 4,
                ARGB.white(page > 0 ? 1.0F : FADED));
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, PAGE_DOWN, PAGE_NUMBER_X - 4, PAGE_NUMBER_Y + 9, 7, 4,
                ARGB.white(page < pages - 1 ? 1.0F : FADED));
    }

    /** 法术自己给文字上的颜色是配深色说明框的，换成纸上看得清的；没上色的不动。 */
    private static FormattedCharSequence onPaper(FormattedCharSequence text) {
        return sink -> text.accept((position, style, codePoint) -> {
            TextColor color = style.getColor();
            return sink.accept(position, color == null ? style : style.withColor(UiPalette.onPaper(color.getValue())), codePoint);
        });
    }

    // ---------------------------------------------------------------- 工具

    private static void outlined(GuiGraphicsExtractor graphics, Font font, String text, int x, int y) {
        graphics.text(font, text, x + 1, y, UiPalette.PANEL_DARK, false);
        graphics.text(font, text, x - 1, y, UiPalette.PANEL_DARK, false);
        graphics.text(font, text, x, y + 1, UiPalette.PANEL_DARK, false);
        graphics.text(font, text, x, y - 1, UiPalette.PANEL_DARK, false);
        graphics.text(font, text, x, y, 0xFFFFFFFF, false);
    }

    private static void sprite(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, width, height);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(IbxLib.MODID, "spell_book/" + path);
    }
}
