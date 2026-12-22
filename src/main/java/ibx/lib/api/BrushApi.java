package ibx.lib.api;

import ibx.lib.registry.AttributeRegistry;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/**
 * 刷子刷扫节奏的读数入口：哪一 tick 算刷了一下、可疑方块的冷却和回退时间、动画进度。
 * 刷子物品、可疑方块、客户端动画都从这里取值，保证各处口径一致。服务端与客户端都可调用（属性已同步）。
 */
public final class BrushApi {
    private BrushApi() {}

    /** 原版两次刷扫之间的 tick，速度为 1 时就是它。 */
    public static final int BASE_STROKE_TICKS = 10;
    /** 原版停手后可疑方块开始回退的 tick。 */
    private static final int BASE_RESET_TICKS = 40;
    /** 取整前的余量：速度由几个小数加成拼出来时，免得差一点点就晚一 tick。 */
    private static final double EPSILON = 1.0E-4D;

    /** 刷扫速度（{@code brush_speed} 属性总值），有正的下限，可以直接当除数。 */
    public static double getBrushSpeed(LivingEntity user) {
        return user.getAttributeValue(AttributeRegistry.BRUSH_SPEED);
    }

    /** 两次刷扫的间隔 tick = 10 ÷ 刷扫速度，可以是小数。 */
    public static double getStrokeTicks(LivingEntity user) {
        return BASE_STROKE_TICKS / getBrushSpeed(user);
    }

    /**
     * 这一 tick 是不是正好刷了一下。第一下在半个间隔处，之后每个间隔一下，每 tick 最多一下；
     * 速度为 1 时和原版的 {@code 已用 tick % 10 == 5} 完全一致。
     *
     * @param elapsedTicks 已经刷了几 tick，从 1 数起
     */
    public static boolean isStrokeTick(LivingEntity user, int elapsedTicks) {
        double speed = getBrushSpeed(user);
        return countStrokes(elapsedTicks, speed) > countStrokes(elapsedTicks - 1, speed);
    }

    private static int countStrokes(int elapsedTicks, double speed) {
        return Mth.floor(elapsedTicks * speed / BASE_STROKE_TICKS + 0.5D + EPSILON);
    }

    /** 可疑方块被刷一下后的冷却 tick：间隔向下取整，最少 1，不会吞掉按节奏来的下一下。 */
    public static int getBlockCooldownTicks(LivingEntity user) {
        return Math.max(1, Mth.floor(getStrokeTicks(user) + EPSILON));
    }

    /** 停手多少 tick 后可疑方块开始回退：不短于原版；刷得慢时跟着放长，免得两下之间进度就退回去。 */
    public static int getBlockResetTicks(LivingEntity user) {
        return Math.max(BASE_RESET_TICKS, Mth.ceil(getStrokeTicks(user) * 1.5D) + 25);
    }
}
