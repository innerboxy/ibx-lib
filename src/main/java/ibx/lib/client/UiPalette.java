package ibx.lib.client;

import ibx.lib.IbxLib;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

/**
 * 本模组界面的统一配色：胡桃木底、奶油色字、烛光琥珀强调。界面代码只引用这里的语义名，
 * 不直接写色值，换色只改这一处。值都是 ARGB。
 *
 * <p>说明框的木色底和琥珀边框是贴图（{@link #TOOLTIP_STYLE}，材质包可以换），这里的 {@code TOOLTIP_*} 只给自己画框的地方对色用。
 * HUD 的条框也是贴图，用同一套木色、琥珀选中框，不读这里。
 * 锻造台不依赖 lib，用自己的一套配色。</p>
 */
public final class UiPalette {
    private UiPalette() {}

    // ---------------------------------------------------------------- 文字

    /** 标题：法术名、面板标题。 */
    public static final int TITLE = 0xFFFFD58A;
    /** 正文。 */
    public static final int BODY = 0xFFEBD9B4;
    /** 次要字：描述、冷却这类说明。 */
    public static final int MUTED = 0xFFA88A68;
    /** 数值：伤害这类要一眼看到的数字。 */
    public static final int VALUE = 0xFFFFF4DC;
    /** 强调。 */
    public static final int ACCENT = 0xFFFFB347;
    /** 按键：说明框里的「[Shift]」这类按键名。 */
    public static final int KEY = 0xFFFFE38A;

    // ---------------------------------------------------------------- 语义色

    /** 法力（文字用，比蓝条 {@link #MANA_BAR} 亮，深色底上看得清）。 */
    public static final int MANA = 0xFF5E9BFF;
    /** 法力条、法术伤害数字的主色。 */
    public static final int MANA_BAR = 0xFF3A7CFF;
    public static final int HEALTH = 0xFFE0503C;
    /** 法术名、法术相关。 */
    public static final int SPELL = 0xFFA58CFF;
    public static final int HEAL = 0xFF8FDB5A;
    public static final int CRIT = 0xFFFF8A3D;
    /** 正面：够用、成功。 */
    public static final int POSITIVE = 0xFF9FD86B;
    /** 负面：不够、失败、冷却中。 */
    public static final int NEGATIVE = 0xFFFF6A4D;
    public static final int WARNING = 0xFFFFD24A;
    public static final int DISABLED = 0xFF7A6656;

    // ---------------------------------------------------------------- 面板、说明框

    /** 面板底（半透明）、亮边、暗边、描边。 */
    public static final int PANEL = 0xF02B1D14;
    public static final int PANEL_LIGHT = 0xFF4A3222;
    public static final int PANEL_DARK = 0xFF120B07;
    public static final int OUTLINE = 0xFF000000;
    /** 说明框底、边框上沿、下沿（同贴图）。 */
    public static final int TOOLTIP_BACKGROUND = 0xF0231710;
    public static final int TOOLTIP_BORDER_TOP = 0xFFFFB347;
    public static final int TOOLTIP_BORDER_BOTTOM = 0xFF8A5A20;
    /**
     * 说明框样式：贴图 {@code ibx_lib:tooltip/wood_background}、{@code tooltip/wood_frame}（九宫格，同原版）。
     * 自己画说明框时传给 {@code tooltip(...)} 的最后一个参数；物品可以用原版 {@code tooltip_style} 组件指向它。
     */
    public static final Identifier TOOLTIP_STYLE = Identifier.fromNamespaceAndPath(IbxLib.MODID, "wood");

    // ---------------------------------------------------------------- 选中格、指着的按钮

    /** 木框朝上 / 左的亮边。 */
    public static final int WHEEL_RIM_LIGHT = 0xFF9A6B42;
    /** 选中框：浅、深。 */
    public static final int WHEEL_SELECT_LIGHT = 0xFFFFE0A0;
    public static final int WHEEL_SELECT_DARK = 0xFFB86E1E;

    // ---------------------------------------------------------------- 法典（法术轮盘）：写在羊皮纸上的字，不带阴影

    public static final int BOOK_TITLE = 0xFF8A2A14;
    public static final int BOOK_TEXT = 0xFF4A2A14;
    /** 次要字：数值前面的标签。 */
    public static final int BOOK_MUTED = 0xFF80603A;
    /** 数值行。 */
    public static final int BOOK_VALUE = 0xFFA8400E;
    public static final int BOOK_MANA = 0xFF1F55D0;
    public static final int BOOK_POSITIVE = 0xFF3E7A22;
    public static final int BOOK_NEGATIVE = 0xFFB8281C;

    /** 配深色底的文字颜色换成写在羊皮纸上的：本类的语义色换成对应的 {@code BOOK_*}，别的颜色太亮就压暗。 */
    public static int onPaper(int color) {
        return switch (color | 0xFF000000) {
            case TITLE, ACCENT, KEY -> BOOK_TITLE;
            case BODY -> BOOK_TEXT;
            case MUTED, DISABLED -> BOOK_MUTED;
            case VALUE -> BOOK_VALUE;
            case MANA, MANA_BAR -> BOOK_MANA;
            case HEAL, POSITIVE -> BOOK_POSITIVE;
            case HEALTH, NEGATIVE -> BOOK_NEGATIVE;
            default -> darken(color);
        };
    }

    private static int darken(int color) {
        int red = ARGB.red(color);
        int green = ARGB.green(color);
        int blue = ARGB.blue(color);
        float brightness = 0.3F * red + 0.59F * green + 0.11F * blue;
        float factor = Math.min(1.0F, PAPER_BRIGHTNESS / Math.max(1.0F, brightness));
        return ARGB.color((int) (red * factor), (int) (green * factor), (int) (blue * factor));
    }

    /** 纸上的字最亮到多少（0~255）还看得清。 */
    private static final float PAPER_BRIGHTNESS = 90.0F;

    // ---------------------------------------------------------------- 背包旁的属性面板、属性面板设置界面（自己画的木框）
    /** 凹进去的列表底（比面板底深一档）。 */
    public static final int INSET = 0xFF1E140E;
    /** 列表隔行的浅一档。 */
    public static final int ROW_ALT = 0xFF271A12;
    /** 木框的亮边：凹槽的右 / 下沿、按钮的左 / 上沿、勾选框的边、分组标题后面的横线。 */
    public static final int EDGE = 0xFF6E4B30;
}
