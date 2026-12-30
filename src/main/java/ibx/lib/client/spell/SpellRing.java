package ibx.lib.client.spell;

import java.util.HashMap;
import java.util.Map;

/**
 * 法术绕着法阵排一圈的排法：每个图标多大、放哪、中间的法阵用多大的。按数量算一次就缓存，坐标以圆心为原点（GUI 像素）。
 *
 * <p>图标连边框不超出最外面的圆框、互相不压、不压到中间的法阵，在这个前提下用最大的倍率；同样大时先挑整齐的一圈，
 * 放不下才一个靠外一个靠里错开（最小的倍率还放不下就分三层错开）；再在剩下的地方里挑最大的法阵。第 i 个始终在第 i / 数量 圈的方向上，所以按方向就能选。</p>
 *
 * <p>数量太多、最小的倍率也放不下时，仍然不出圆框，边框之间会压到一点。</p>
 */
final class SpellRing {
    /** 倍率都是 0.25 的倍数，GUI 4 倍时一个贴图像素正好是整数个屏幕像素。 */
    private static final float[] SCALES = {1.5F, 1.25F, 1.0F, 0.75F, 0.5F};
    /** 中间法阵的几种半径，每种一张贴图 {@code circle_<半径>}。 */
    static final int[] CIRCLES = {43, 36, 29, 22};
    private static final int SMALLEST_CIRCLE = CIRCLES[CIRCLES.length - 1];
    /** 圆框里面能用的半径：到内侧那道线为止。 */
    private static final int LIMIT = 73;
    /** 图标连边框的一半（1 倍时）。 */
    private static final int FRAME_HALF = 12;

    private static final Map<Integer, SpellRing> CACHE = new HashMap<>();

    /** 图标连边框的倍率。 */
    final float scale;
    /** 中间法阵的半径，{@link #CIRCLES} 里的一个。 */
    final int circle;
    /** 每个图标的中心。 */
    final int[] x;
    final int[] y;
    /** 离圆框、离法阵最挤的那处还剩几像素，和互相之间最挤的那处；负数为压到了。 */
    private final double margin;
    private final double gap;

    static SpellRing of(int count) {
        return CACHE.computeIfAbsent(count, SpellRing::find);
    }

    private static SpellRing find(int count) {
        SpellRing crowded = null;
        for (float scale : SCALES) {
            int half = Math.round(FRAME_HALF * scale);
            int max = LIMIT - half;
            int min = SMALLEST_CIRCLE + half;
            SpellRing even = null;
            SpellRing staggered = null;
            for (int outer = max; outer >= min; outer--) {
                even = better(even, new SpellRing(count, scale, half, outer));
                for (int inner = outer - 1; inner >= min; inner--) {
                    staggered = better(staggered, new SpellRing(count, scale, half, outer, inner));
                }
            }
            if (even != null && even.fits()) {
                return even;
            }
            if (staggered != null && staggered.fits()) {
                return staggered;
            }
            crowded = staggered != null ? staggered : even;
        }
        SpellRing layered = threeLayers(count, SCALES[SCALES.length - 1]);
        return layered.fits() ? layered : crowded;
    }

    private static SpellRing threeLayers(int count, float scale) {
        int half = Math.round(FRAME_HALF * scale);
        int min = SMALLEST_CIRCLE + half;
        SpellRing best = null;
        for (int outer = LIMIT - half; outer >= min; outer--) {
            for (int second = outer - 1; second >= min; second--) {
                for (int third = outer - 1; third >= min; third--) {
                    if (second != third) {
                        best = better(best, new SpellRing(count, scale, half, outer, second, third));
                    }
                }
            }
        }
        return best;
    }

    private boolean fits() {
        return this.margin >= 0 && this.gap >= 0;
    }

    /** 先看出不出圆框、压不压法阵，再看互相压得多不多；都不压时法阵大的好，一样大时宽松的好。 */
    private static SpellRing better(SpellRing a, SpellRing b) {
        if (a == null) {
            return b;
        }
        if (a.fits() && b.fits()) {
            if (a.circle != b.circle) {
                return a.circle > b.circle ? a : b;
            }
            return Math.min(b.margin, b.gap) > Math.min(a.margin, a.gap) ? b : a;
        }
        if (a.margin >= 0 != b.margin >= 0) {
            return a.margin >= 0 ? a : b;
        }
        return b.gap > a.gap ? b : a;
    }

    /**
     * @param half      图标连边框的一半
     * @param distances 离圆心多远，挨个轮着用：一个数就是整齐一圈，两个数是一外一里
     */
    private SpellRing(int count, float scale, int half, int... distances) {
        this.scale = scale;
        this.x = new int[count];
        this.y = new int[count];
        double farthest = 0;
        double nearest = Double.MAX_VALUE;
        double gap = Double.MAX_VALUE;
        for (int i = 0; i < count; i++) {
            double angle = 2 * Math.PI * i / count;
            int distance = distances[i % distances.length];
            this.x[i] = (int) Math.round(distance * Math.sin(angle));
            this.y[i] = (int) Math.round(-distance * Math.cos(angle));
            int dx = Math.abs(this.x[i]);
            int dy = Math.abs(this.y[i]);
            // 边框四角各缺一格，最远的是缺口两边的点
            farthest = Math.max(farthest, Math.max(Math.hypot(dx + half, dy + half - scale), Math.hypot(dx + half - scale, dy + half)));
            nearest = Math.min(nearest, Math.hypot(Math.max(dx - half, 0), Math.max(dy - half, 0)));
            for (int j = 0; j < i; j++) {
                gap = Math.min(gap, Math.max(Math.abs(this.x[i] - this.x[j]), Math.abs(this.y[i] - this.y[j])) - 2 * half);
            }
        }
        int circle = SMALLEST_CIRCLE;
        for (int radius : CIRCLES) {
            if (radius + 1 <= nearest) {
                circle = radius;
                break;
            }
        }
        this.circle = circle;
        this.margin = Math.min(LIMIT - farthest, nearest - circle - 1);
        this.gap = gap;
    }
}
