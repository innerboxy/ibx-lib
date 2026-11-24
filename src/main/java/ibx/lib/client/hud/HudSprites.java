package ibx.lib.client.hud;

import ibx.lib.IbxLib;
import net.minecraft.resources.Identifier;

/**
 * HUD 用到的 GUI sprite，贴图在 {@code assets/ibx_lib/textures/gui/sprites/hud/}，尺寸见 {@link IbxHud} 里的常量。
 */
final class HudSprites {
    private HudSprites() {}

    // 条：底、光边、流光、蓝条宝石
    static final Identifier BAR_BACKGROUND = id("bar/background");
    static final Identifier BAR_MANA = id("bar/mana");
    static final Identifier BAR_CAST = id("bar/cast");
    static final Identifier BAR_CHANNEL = id("bar/channel");
    static final Identifier BAR_CHARGE = id("bar/charge");
    static final Identifier BAR_CHARGE_FULL = id("bar/charge_full");
    static final Identifier BAR_CHARGE_GLOW = id("bar/charge_glow");
    static final Identifier BAR_SHIMMER = id("bar/shimmer");
    static final Identifier BAR_GEM = id("bar/gem");
    static final Identifier BAR_RESULT_COMPLETE = id("bar/result_complete");
    static final Identifier BAR_RESULT_INTERRUPTED = id("bar/result_interrupted");
    static final Identifier BAR_RESULT_CANCELLED = id("bar/result_cancelled");
    static final Identifier BAR_RESULT_OUT_OF_MANA = id("bar/result_out_of_mana");

    // 生命条、饥饿条：2 倍精度贴图；生命条底板在左，饥饿条底板在右、槽分左右两块。
    // 填充图只画槽里那一段，按 u 偏移截取
    static final Identifier HEALTH_FRAME = id("bar/health_frame");
    static final Identifier FOOD_FRAME = id("bar/food_frame");
    static final Identifier HEALTH = id("bar/health");
    static final Identifier HEALTH_POISON = id("bar/health_poison");
    static final Identifier HEALTH_WITHER = id("bar/health_wither");
    static final Identifier HEALTH_FROZEN = id("bar/health_frozen");
    static final Identifier HEALTH_ABSORPTION = id("bar/health_absorption");
    static final Identifier HUNGER = id("bar/hunger");
    static final Identifier HUNGER_EFFECT = id("bar/hunger_effect");
    static final Identifier SATURATION = id("bar/saturation");
    // 坐骑条：同饥饿条底板在右，槽只有一段
    static final Identifier MOUNT_FRAME = id("bar/mount_frame");
    static final Identifier MOUNT = id("bar/mount");
    // 氧气圈：画在生命条框上，同尺寸；上下两边 + 右端几列，左端紧贴底板，按 u 从左截取
    static final Identifier HEALTH_AIR = id("bar/health_air");
    static final Identifier HEALTH_DROWN = id("bar/health_drown");

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(IbxLib.MODID, "hud/" + path);
    }
}
